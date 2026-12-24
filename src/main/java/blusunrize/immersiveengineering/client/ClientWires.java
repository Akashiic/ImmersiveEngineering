package blusunrize.immersiveengineering.client;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.util.network.MessageWireSync;
import blusunrize.immersiveengineering.common.util.network.MessageWireSync.Operation;

/** Knows the wires that the server told about, and why the last ones could not be placed */
public class ClientWires
{
	private static final int FAILED_TICKS = 200;
	private static final int WAITING_TICKS = 200;

	/** Messages arrive in the network thread, sometimes before the world that they are about */
	private static final Queue<Received> RECEIVED = new ConcurrentLinkedQueue<Received>();
	public static final Map<Connection, Failed> FAILED = new HashMap<Connection, Failed>();

	private static class Received
	{
		final MessageWireSync message;
		int ticksLeft = WAITING_TICKS;

		Received(MessageWireSync message)
		{
			this.message = message;
		}
	}
	public static class Failed
	{
		public final Collection<ChunkCoordinates> blocking;
		public int time = 0;

		Failed(Collection<ChunkCoordinates> blocking)
		{
			this.blocking = blocking;
		}
	}

	public static void receive(MessageWireSync message)
	{
		RECEIVED.add(new Received(message));
	}
	public static void showFailed(Connection connection, Collection<ChunkCoordinates> blocking)
	{
		FAILED.put(connection, new Failed(blocking));
	}

	@SubscribeEvent
	public void onClientTick(ClientTickEvent event)
	{
		if(event.phase!=Phase.END)
			return;
		World world = ClientUtils.mc().theWorld;
		if(world==null)
		{
			FAILED.clear();
			return;
		}
		Iterator<Received> it = RECEIVED.iterator();
		while(it.hasNext())
		{
			Received received = it.next();
			if(received.message.dimension==world.provider.dimensionId)
				apply(world, received.message);
			else if(received.ticksLeft-->0)
				continue;
			it.remove();
		}
		GlobalWireNetwork.getNetwork(world).update();
		Iterator<Failed> failed = FAILED.values().iterator();
		while(failed.hasNext())
			if(++failed.next().time>=FAILED_TICKS)
				failed.remove();
	}
	private static void apply(World world, MessageWireSync message)
	{
		GlobalWireNetwork net = GlobalWireNetwork.getNetwork(world);
		Connection connection = message.connection;
		LocalWireNetwork local = net.getNullableLocalNet(connection.getEndA());
		boolean exists = local!=null && local.getConnections(connection.getEndA()).contains(connection);
		if(message.operation!=Operation.ADD && exists)
		{
			net.removeConnection(connection);
			exists = false;
			if(message.operation==Operation.REMOVE)
			{
				removeProxy(net, connection.getEndA());
				removeProxy(net, connection.getEndB());
			}
		}
		if(message.operation!=Operation.REMOVE && !exists)
			net.addConnection(connection);
		for(ConnectionPoint end : connection.getEnds())
			world.markBlockForUpdate(end.getX(), end.getY(), end.getZ());
	}
	/** Connectors in other chunks are only known through their wires */
	private static void removeProxy(GlobalWireNetwork net, ConnectionPoint end)
	{
		LocalWireNetwork local = net.getNullableLocalNet(end);
		IImmersiveConnectable connector = local==null?null: local.getConnector(end);
		if(connector!=null && connector.isProxy() && !WireUtils.hasAnyConnections(net, connector))
			net.removeConnector(connector);
	}
}
