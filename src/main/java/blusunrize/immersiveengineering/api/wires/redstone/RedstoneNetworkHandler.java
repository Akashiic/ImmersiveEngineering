package blusunrize.immersiveengineering.api.wires.redstone;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.localhandlers.IWorldTickable;
import blusunrize.immersiveengineering.api.wires.localhandlers.LocalNetworkHandler;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

/** The 16 channels of a redstone wire */
public class RedstoneNetworkHandler extends LocalNetworkHandler implements IWorldTickable
{
	public static final ResourceLocation ID = new ResourceLocation("immersiveengineering", "redstone");
	public static final int CHANNELS = 16;

	private byte[] totalValues = new byte[CHANNELS];
	private final Map<ConnectionPoint, byte[]> emittedValues = new HashMap<ConnectionPoint, byte[]>();
	private boolean updateNextTick = false;

	public RedstoneNetworkHandler(LocalWireNetwork local, GlobalWireNetwork global)
	{
		super(local, global);
	}

	@Override
	public void update(World world)
	{
		if(updateNextTick)
		{
			updateNextTick = false;
			updateValues();
		}
	}
	/** To be called when a connector sends something new */
	public void updateValues()
	{
		totalValues = new byte[CHANNELS];
		emittedValues.clear();
		for(ConnectionPoint point : localNet.getConnectionPoints())
			if(localNet.getConnector(point) instanceof IRedstoneConnector)
			{
				byte[] emitted = new byte[CHANNELS];
				((IRedstoneConnector)localNet.getConnector(point)).updateInput(emitted, point);
				emittedValues.put(point, emitted);
				addMax(emitted, totalValues);
			}
		notifyConnectors();
	}
	private void notifyConnectors()
	{
		for(ConnectionPoint point : new ArrayList<ConnectionPoint>(localNet.getConnectionPoints()))
			if(localNet.getConnector(point) instanceof IRedstoneConnector)
				((IRedstoneConnector)localNet.getConnector(point)).onChange(point, this);
	}

	@Override
	public LocalNetworkHandler merge(LocalNetworkHandler other)
	{
		RedstoneNetworkHandler ret = new RedstoneNetworkHandler(localNet, globalNet);
		if(other instanceof RedstoneNetworkHandler)
			for(RedstoneNetworkHandler part : new RedstoneNetworkHandler[]{this, (RedstoneNetworkHandler)other})
			{
				addMax(part.totalValues, ret.totalValues);
				ret.emittedValues.putAll(part.emittedValues);
			}
		ret.updateNextTick = true;
		return ret;
	}
	@Override
	public void onConnectorLoaded(ConnectionPoint point, IImmersiveConnectable connector)
	{
		updateNextTick = true;
	}
	@Override
	public void onConnectorUnloaded(ChunkCoordinates pos, IImmersiveConnectable connector)
	{
		updateNextTick = true;
	}
	@Override
	public void onConnectorRemoved(ChunkCoordinates pos, IImmersiveConnectable connector)
	{
		updateNextTick = true;
	}
	@Override
	public void onConnectionAdded(Connection connection)
	{
	}
	@Override
	public void onConnectionRemoved(Connection connection)
	{
	}

	public byte getValue(int channel)
	{
		return totalValues[channel];
	}
	/** @return the strongest signals of all other points */
	public byte[] getValuesExcluding(ConnectionPoint excluded)
	{
		byte[] ret = new byte[CHANNELS];
		for(Entry<ConnectionPoint, byte[]> entry : emittedValues.entrySet())
			if(!entry.getKey().equals(excluded))
				addMax(entry.getValue(), ret);
		return ret;
	}
	/** Raises every channel to at least what is in the other array */
	public static void addMax(byte[] from, byte[] to)
	{
		for(int i=0; i<CHANNELS; i++)
			to[i] = (byte)Math.max(from[i], to[i]);
	}
}
