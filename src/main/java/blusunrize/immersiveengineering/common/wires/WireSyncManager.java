package blusunrize.immersiveengineering.common.wires;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IWireSyncManager;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.common.util.network.MessageWireSync;
import blusunrize.immersiveengineering.common.util.network.MessageWireSync.Operation;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraftforge.event.world.ChunkWatchEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Tells players about the wires with both ends in chunks that they have */
public class WireSyncManager implements IWireSyncManager
{
	private static final Map<UUID, Watched> WATCHED = new HashMap<UUID, Watched>();
	private static List<Runnable> tasks = new ArrayList<Runnable>();

	private final World world;

	public WireSyncManager(World world)
	{
		this.world = world;
	}

	@Override
	public void onConnectionAdded(Connection connection)
	{
		send(connection, Operation.ADD);
	}
	@Override
	public void onConnectionRemoved(Connection connection)
	{
		send(connection, Operation.REMOVE);
	}
	@Override
	public void onConnectionEndpointsChanged(Connection connection)
	{
		send(connection, Operation.UPDATE);
	}
	private void send(Connection connection, Operation operation)
	{
		if(connection.isInternal())
			return;
		MessageWireSync message = new MessageWireSync(connection, operation, world.provider.dimensionId);
		tasks.add(() -> {
			for(Object player : world.playerEntities)
				if(isWatching((EntityPlayer)player, connection.getEndA()) && isWatching((EntityPlayer)player, connection.getEndB()))
					ImmersiveEngineering.packetHandler.sendTo(message, (EntityPlayerMP)player);
		});
	}
	private boolean isWatching(EntityPlayer player, ConnectionPoint point)
	{
		Watched watched = WATCHED.get(player.getUniqueID());
		return watched!=null && watched.world==world && watched.chunks.contains(getChunk(point));
	}

	/** What a player has. A player is only in one world at a time */
	private static class Watched
	{
		final World world;
		final Set<ChunkCoordIntPair> chunks = new HashSet<ChunkCoordIntPair>();

		Watched(World world)
		{
			this.world = world;
		}
	}
	private static ChunkCoordIntPair getChunk(ConnectionPoint point)
	{
		return new ChunkCoordIntPair(point.getX()>>4, point.getZ()>>4);
	}
	private static void sendChunk(World world, ChunkCoordIntPair chunk, EntityPlayerMP player, Set<ChunkCoordIntPair> watched, Operation operation)
	{
		GlobalWireNetwork net = GlobalWireNetwork.getNetwork(world);
		for(ConnectionPoint point : net.getAllConnectorsIn(chunk.chunkXPos, chunk.chunkZPos))
		{
			LocalWireNetwork local = net.getLocalNet(point);
			for(Connection connection : local.getConnections(point))
			{
				if(connection.isInternal())
					continue;
				ChunkCoordIntPair other = getChunk(connection.getOtherEnd(point));
				if(other.equals(chunk)?connection.isPositiveEnd(point): watched.contains(other))
					ImmersiveEngineering.packetHandler.sendTo(new MessageWireSync(connection, operation, world.provider.dimensionId), player);
			}
		}
	}

	/** Is registered on both event buses */
	public static class Events
	{
		@SubscribeEvent
		public void onWatch(ChunkWatchEvent.Watch event)
		{
			EntityPlayerMP player = event.player;
			World world = player.worldObj;
			ChunkCoordIntPair chunk = event.chunk;
			tasks.add(() -> {
				Watched watched = WATCHED.get(player.getUniqueID());
				if(watched==null || watched.world!=world)
					WATCHED.put(player.getUniqueID(), watched = new Watched(world));
				if(watched.chunks.add(chunk))
					sendChunk(world, chunk, player, watched.chunks, Operation.ADD);
			});
		}
		@SubscribeEvent
		public void onUnWatch(ChunkWatchEvent.UnWatch event)
		{
			EntityPlayerMP player = event.player;
			World world = player.worldObj;
			ChunkCoordIntPair chunk = event.chunk;
			tasks.add(() -> {
				Watched watched = WATCHED.get(player.getUniqueID());
				if(watched!=null && watched.world==world && watched.chunks.remove(chunk))
					sendChunk(world, chunk, player, watched.chunks, Operation.REMOVE);
			});
		}
		@SubscribeEvent
		public void onLogout(PlayerLoggedOutEvent event)
		{
			UUID player = event.player.getUniqueID();
			tasks.add(() -> WATCHED.remove(player));
		}
		//The players get the blocks first
		@SubscribeEvent
		public void onServerTick(ServerTickEvent event)
		{
			if(event.phase!=Phase.START || tasks.isEmpty())
				return;
			List<Runnable> now = tasks;
			tasks = new ArrayList<Runnable>();
			for(Runnable task : now)
				task.run();
		}
	}
	public static void onServerStopped()
	{
		tasks.clear();
		WATCHED.clear();
	}
}
