package blusunrize.immersiveengineering.api.wires.localhandlers;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/** What the wires of one network do */
public abstract class LocalNetworkHandler
{
	private static final Map<ResourceLocation, Constructor> TYPES = new HashMap<ResourceLocation, Constructor>();

	public interface Constructor
	{
		LocalNetworkHandler create(LocalWireNetwork local, GlobalWireNetwork global);
	}

	public static void register(ResourceLocation id, Constructor constructor)
	{
		TYPES.put(id, constructor);
	}
	public static LocalNetworkHandler createHandler(ResourceLocation id, LocalWireNetwork local, GlobalWireNetwork global)
	{
		return TYPES.get(id).create(local, global);
	}

	protected LocalWireNetwork localNet;
	protected final GlobalWireNetwork globalNet;

	protected LocalNetworkHandler(LocalWireNetwork net, GlobalWireNetwork global)
	{
		this.localNet = net;
		this.globalNet = global;
	}

	public void setLocalNet(LocalWireNetwork net)
	{
		this.localNet = net;
	}

	public abstract LocalNetworkHandler merge(LocalNetworkHandler other);
	public abstract void onConnectorLoaded(ConnectionPoint point, IImmersiveConnectable connector);
	public abstract void onConnectorUnloaded(ChunkCoordinates pos, IImmersiveConnectable connector);
	public abstract void onConnectorRemoved(ChunkCoordinates pos, IImmersiveConnectable connector);
	public abstract void onConnectionAdded(Connection connection);
	public abstract void onConnectionRemoved(Connection connection);
}
