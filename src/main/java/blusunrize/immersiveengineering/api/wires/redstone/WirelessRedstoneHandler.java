package blusunrize.immersiveengineering.api.wires.redstone;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.WeakHashMap;

/** Carries redstone signals between radio towers */
public class WirelessRedstoneHandler
{
	private static final Map<World, WirelessRedstoneHandler> HANDLERS = new WeakHashMap<World, WirelessRedstoneHandler>();

	/** @param world of the server */
	public static WirelessRedstoneHandler getHandler(World world)
	{
		WirelessRedstoneHandler handler = HANDLERS.get(world);
		if(handler==null)
			HANDLERS.put(world, handler = new WirelessRedstoneHandler());
		return handler;
	}

	private final Map<ChunkCoordinates, IWirelessRedstoneComponent> components = new HashMap<ChunkCoordinates, IWirelessRedstoneComponent>();

	public void register(ChunkCoordinates pos, IWirelessRedstoneComponent component)
	{
		components.put(pos, component);
	}
	public void unregister(ChunkCoordinates pos, IWirelessRedstoneComponent component)
	{
		if(components.get(pos)==component)
			components.remove(pos);
	}
	public boolean isRegistered(ChunkCoordinates pos, IWirelessRedstoneComponent component)
	{
		return components.get(pos)==component;
	}

	/** @return all others with the same frequency that hear this one, and that this one hears */
	private List<Entry<ChunkCoordinates, IWirelessRedstoneComponent>> getPartners(ChunkCoordinates from, IWirelessRedstoneComponent component)
	{
		List<Entry<ChunkCoordinates, IWirelessRedstoneComponent>> ret = new ArrayList<Entry<ChunkCoordinates, IWirelessRedstoneComponent>>();
		for(Entry<ChunkCoordinates, IWirelessRedstoneComponent> entry : components.entrySet())
		{
			IWirelessRedstoneComponent target = entry.getValue();
			if(target==component || target.getFrequency()!=component.getFrequency() || !target.isActive())
				continue;
			double distance = from.getDistanceSquaredToChunkCoordinates(entry.getKey())/256;
			if(distance<target.getChunkRangeSq() && distance<component.getChunkRangeSq())
				ret.add(entry);
		}
		return ret;
	}
	public byte[] fetchSignals(ChunkCoordinates from, IWirelessRedstoneComponent component)
	{
		byte[] ret = new byte[RedstoneNetworkHandler.CHANNELS];
		for(Entry<ChunkCoordinates, IWirelessRedstoneComponent> partner : getPartners(from, component))
			RedstoneNetworkHandler.addMax(partner.getValue().getBroadcastSignal(), ret);
		return ret;
	}
	public void notifyComponents(ChunkCoordinates from, IWirelessRedstoneComponent component)
	{
		for(Entry<ChunkCoordinates, IWirelessRedstoneComponent> partner : getPartners(from, component))
			partner.getValue().notifyOfUpdate(this);
	}
	public List<Vec3> getRelativeComponentsInRange(ChunkCoordinates from, IWirelessRedstoneComponent component)
	{
		List<Vec3> ret = new ArrayList<Vec3>();
		for(Entry<ChunkCoordinates, IWirelessRedstoneComponent> partner : getPartners(from, component))
			ret.add(Vec3.createVectorHelper(partner.getKey().posX-from.posX, partner.getKey().posY-from.posY, partner.getKey().posZ-from.posZ));
		return ret;
	}

	/** Only loaded ones are registered */
	public interface IWirelessRedstoneComponent
	{
		boolean isActive();
		int getChunkRangeSq();
		int getFrequency();
		byte[] getBroadcastSignal();
		void notifyOfUpdate(WirelessRedstoneHandler handler);
	}
}
