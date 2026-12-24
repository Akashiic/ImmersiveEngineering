package blusunrize.immersiveengineering.common.wires;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.wires.redstone.RedstoneNetworkHandler;

/** Knows all radio towers of a world */
public class WirelessRedstoneHandler
{
	private static final Map<World, WirelessRedstoneHandler> HANDLERS = new WeakHashMap<World, WirelessRedstoneHandler>();

	private final World world;
	private final Map<ChunkCoordinates, Component> components = new HashMap<ChunkCoordinates, Component>();

	public static WirelessRedstoneHandler getHandler(World world)
	{
		WirelessRedstoneHandler handler = HANDLERS.get(world);
		if(handler==null)
			HANDLERS.put(world, handler = new WirelessRedstoneHandler(world));
		return handler;
	}
	public static void onWorldUnload(World world)
	{
		HANDLERS.remove(world);
	}
	private WirelessRedstoneHandler(World world)
	{
		this.world = world;
	}

	public void register(ChunkCoordinates pos, Component component)
	{
		components.put(pos, component);
	}
	public void unregister(ChunkCoordinates pos, Component component)
	{
		if(components.get(pos)==component)
			components.remove(pos);
	}
	public boolean isRegistered(ChunkCoordinates pos, Component component)
	{
		return components.get(pos)==component;
	}

	/** Those with the same frequency that hear each other */
	private List<Map.Entry<ChunkCoordinates, Component>> getReachable(ChunkCoordinates from, Component component)
	{
		List<Map.Entry<ChunkCoordinates, Component>> reachable = new ArrayList<Map.Entry<ChunkCoordinates, Component>>();
		for(Map.Entry<ChunkCoordinates, Component> entry : components.entrySet())
		{
			Component other = entry.getValue();
			if(other.getFrequency()!=component.getFrequency() || !other.isActive() || from.equals(entry.getKey()))
				continue;
			double chunks = from.getDistanceSquaredToChunkCoordinates(entry.getKey())/256;
			if(chunks<square(other.getChunkRange()) && chunks<square(component.getChunkRange()))
				reachable.add(entry);
		}
		return reachable;
	}
	private static double square(double number)
	{
		return number*number;
	}
	private boolean isLoaded(ChunkCoordinates pos)
	{
		return world.blockExists(pos.posX, pos.posY, pos.posZ);
	}
	public byte[] fetchSignals(ChunkCoordinates from, Component component)
	{
		byte[] signals = new byte[RedstoneNetworkHandler.CHANNELS];
		for(Map.Entry<ChunkCoordinates, Component> other : getReachable(from, component))
			if(isLoaded(other.getKey()))
				RedstoneNetworkHandler.addMax(other.getValue().getBroadcastSignal(), signals);
		return signals;
	}
	public void notifyComponents(ChunkCoordinates from, Component component)
	{
		for(Map.Entry<ChunkCoordinates, Component> other : getReachable(from, component))
			if(isLoaded(other.getKey()))
				other.getValue().onSignalChange();
	}
	public List<Vec3> getRelativePositions(ChunkCoordinates from, Component component)
	{
		List<Vec3> positions = new ArrayList<Vec3>();
		for(Map.Entry<ChunkCoordinates, Component> other : getReachable(from, component))
			positions.add(Vec3.createVectorHelper(other.getKey().posX-from.posX, other.getKey().posY-from.posY, other.getKey().posZ-from.posZ));
		return positions;
	}

	public interface Component
	{
		boolean isActive();
		int getChunkRange();
		int getFrequency();
		/** What it sends for each colour */
		byte[] getBroadcastSignal();
		/** Called when another one sends something else */
		void onSignalChange();
	}
}
