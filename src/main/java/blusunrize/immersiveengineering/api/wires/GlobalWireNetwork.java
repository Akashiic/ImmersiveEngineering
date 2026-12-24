package blusunrize.immersiveengineering.api.wires;

import blusunrize.immersiveengineering.api.wires.proxy.IICProxyProvider;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** All wires of a world, on the server or on a client */
public class GlobalWireNetwork
{
	/** How the network of a server world is saved and loaded, and how the others hear about it */
	public interface Provider
	{
		GlobalWireNetwork getNetwork(World world);
	}
	public interface ConnectionConsumer
	{
		void accept(Connection connection);
	}

	/** Set by the mod */
	public static Provider provider;
	private static WeakReference<World> lastServerWorld = new WeakReference<World>(null);
	private static WeakReference<GlobalWireNetwork> lastServerNet = new WeakReference<GlobalWireNetwork>(null);
	private static WeakReference<World> lastClientWorld = new WeakReference<World>(null);
	private static GlobalWireNetwork lastClientNet = null;

	private final World world;
	private final Map<ConnectionPoint, LocalWireNetwork> localNetsByPos = new HashMap<ConnectionPoint, LocalWireNetwork>();
	private final Set<LocalWireNetwork> localNetSet = Collections.newSetFromMap(new IdentityHashMap<LocalWireNetwork, Boolean>());
	private final WireCollisionData collisionData;
	private final IICProxyProvider proxyProvider;
	private final IWireSyncManager syncManager;
	private final Runnable onChange;
	/** Tiles that appeared, but whose chunk was not complete yet */
	private Map<ChunkCoordinates, IImmersiveConnectable> queuedLoads = new LinkedHashMap<ChunkCoordinates, IImmersiveConnectable>();
	private boolean processingLoadQueue = false;

	/** To be called with server worlds on the server thread, and with client worlds on the client thread */
	public static GlobalWireNetwork getNetwork(World world)
	{
		if(world.isRemote)
		{
			if(world!=lastClientWorld.get() || lastClientNet==null)
			{
				lastClientNet = provider.getNetwork(world);
				lastClientWorld = new WeakReference<World>(world);
			}
			return lastClientNet;
		}
		GlobalWireNetwork net = world==lastServerWorld.get()?lastServerNet.get(): null;
		if(net==null)
		{
			net = provider.getNetwork(world);
			lastServerNet = new WeakReference<GlobalWireNetwork>(net);
			lastServerWorld = new WeakReference<World>(world);
		}
		return net;
	}
	public static void onWorldUnload(World world)
	{
		if(world==lastServerWorld.get())
		{
			lastServerNet.clear();
			lastServerWorld.clear();
		}
		if(world==lastClientWorld.get())
		{
			lastClientNet = null;
			lastClientWorld.clear();
		}
	}

	/** @param onChange called whenever the network has to be saved again */
	public GlobalWireNetwork(World world, IICProxyProvider proxyProvider, IWireSyncManager syncManager, Runnable onChange)
	{
		this.world = world;
		this.proxyProvider = proxyProvider;
		this.syncManager = syncManager;
		this.onChange = onChange;
		this.collisionData = new WireCollisionData(world!=null && world.isRemote);
	}

	public void readFromNBT(NBTTagCompound nbt)
	{
		for(LocalWireNetwork net : localNetSet)
			net.setInvalid();
		localNetSet.clear();
		localNetsByPos.clear();
		NBTTagList locals = nbt.getTagList("locals", 10);
		for(int i=0; i<locals.tagCount(); i++)
		{
			LocalWireNetwork net = new LocalWireNetwork(locals.getCompoundTagAt(i), this);
			for(ConnectionPoint point : net.getConnectionPoints())
				putLocalNet(point, net);
		}
	}
	public void writeToNBT(NBTTagCompound nbt)
	{
		NBTTagList locals = new NBTTagList();
		for(LocalWireNetwork net : localNetSet)
			locals.appendTag(net.writeToNBT());
		nbt.setTag("locals", locals);
	}

	// CONNECTIONS

	public void addConnection(Connection connection)
	{
		processQueuedLoads();
		LocalWireNetwork netA = getLocalNet(connection.getEndA());
		LocalWireNetwork netB = getLocalNet(connection.getEndB());
		LocalWireNetwork joined = netA;
		if(netA!=netB)
		{
			joined = netA.merge(netB, this);
			for(ConnectionPoint point : joined.getConnectionPoints())
				putLocalNet(point, joined);
		}
		joined.addConnection(connection, this);
		syncManager.onConnectionAdded(connection);
		collisionData.addConnection(connection);
		onChange.run();
	}
	public void removeAllConnectionsAt(IImmersiveConnectable connector, ConnectionConsumer handler)
	{
		for(ConnectionPoint point : connector.getConnectionPoints())
			removeAllConnectionsAt(point, handler);
	}
	/** @param handler called with each wire before it is removed */
	public void removeAllConnectionsAt(ConnectionPoint point, ConnectionConsumer handler)
	{
		processQueuedLoads();
		for(Connection connection : new ArrayList<Connection>(getLocalNet(point).getConnections(point)))
		{
			handler.accept(connection);
			removeConnection(connection);
		}
	}
	public void removeConnection(Connection connection)
	{
		processQueuedLoads();
		LocalWireNetwork oldNet = getNullableLocalNet(connection.getEndA());
		if(oldNet==null)
			return;
		//The very object that was added knows whether it is in the collision data
		for(Connection existing : oldNet.getConnections(connection.getEndA()))
			if(existing.equals(connection))
			{
				collisionData.removeConnection(existing);
				break;
			}
		oldNet.removeConnection(connection);
		splitNet(oldNet);
		syncManager.onConnectionRemoved(connection);
		onChange.run();
	}
	public void removeAndDropConnection(Connection connection, ChunkCoordinates dropAt)
	{
		removeConnection(connection);
		drop(connection, dropAt.posX+.5, dropAt.posY+.5, dropAt.posZ+.5);
	}
	public void drop(Connection connection, double x, double y, double z)
	{
		ItemStack coil = connection.isInternal()?null: connection.type.getWireCoil(connection);
		if(coil!=null && !world.isRemote && world.getGameRules().getGameRuleBooleanValue("doTileDrops"))
			world.spawnEntityInWorld(new EntityItem(world, x, y, z, coil));
	}
	private void splitNet(LocalWireNetwork oldNet)
	{
		for(LocalWireNetwork net : oldNet.split(this))
			for(ConnectionPoint point : net.getConnectionPoints())
				putLocalNet(point, net);
	}
	/** Has to be called when a connector moves the ends of its wires */
	public void updateCatenaryData(Connection connection)
	{
		processQueuedLoads();
		collisionData.removeConnection(connection);
		LocalWireNetwork local = getLocalNet(connection.getEndA());
		Vec3 offsetA = local.getConnector(connection.getEndA()).getConnectionOffset(connection.getEndA(), connection.getEndB(), connection.type);
		Vec3 offsetB = local.getConnector(connection.getEndB()).getConnectionOffset(connection.getEndB(), connection.getEndA(), connection.type);
		connection.resetCatenaryData(offsetA, offsetB);
		collisionData.addConnection(connection);
		syncManager.onConnectionEndpointsChanged(connection);
		onChange.run();
	}

	// NETWORKS

	public LocalWireNetwork getLocalNet(ConnectionPoint point)
	{
		processQueuedLoads();
		LocalWireNetwork net = localNetsByPos.get(point);
		if(net==null)
		{
			net = new LocalWireNetwork(this);
			net.addConnector(point, proxyProvider.create(point.position, Collections.<Connection>emptyList(), Collections.<ConnectionPoint>emptyList()), this);
			putLocalNet(point, net);
		}
		return net;
	}
	public LocalWireNetwork getNullableLocalNet(ConnectionPoint point)
	{
		processQueuedLoads();
		return localNetsByPos.get(point);
	}
	public IImmersiveConnectable getExistingConnector(ConnectionPoint point)
	{
		LocalWireNetwork local = getNullableLocalNet(point);
		return local==null?null: local.getConnector(point);
	}
	private void putLocalNet(ConnectionPoint point, LocalWireNetwork net)
	{
		LocalWireNetwork old = localNetsByPos.get(point);
		if(old!=null && net!=null && old!=net)
		{
			old.setInvalid();
			localNetSet.remove(old);
		}
		if(net!=null)
		{
			localNetsByPos.put(point, net);
			localNetSet.add(net);
		}
		else
			localNetsByPos.remove(point);
	}

	// CONNECTORS

	public void onConnectorLoad(IImmersiveConnectable connector)
	{
		queuedLoads.put(connector.getPosition(), connector);
	}
	static boolean isLoaded(World world, ChunkCoordinates pos)
	{
		return world.blockExists(pos.posX, pos.posY, pos.posZ);
	}
	private void processQueuedLoads()
	{
		if(queuedLoads.isEmpty() || processingLoadQueue)
			return;
		processingLoadQueue = true;
		try
		{
			Map<ChunkCoordinates, IImmersiveConnectable> toProcess = queuedLoads;
			queuedLoads = new LinkedHashMap<ChunkCoordinates, IImmersiveConnectable>();
			for(Map.Entry<ChunkCoordinates, IImmersiveConnectable> entry : toProcess.entrySet())
			{
				IImmersiveConnectable connector = entry.getValue();
				if(world!=null && !isLoaded(world, entry.getKey()))
				{
					if(!queuedLoads.containsKey(entry.getKey()))
						queuedLoads.put(entry.getKey(), connector);
				}
				//A tile can be gone again before its turn
				else if(!(connector instanceof TileEntity) || !((TileEntity)connector).isInvalid())
					loadConnector(connector);
			}
		} finally
		{
			processingLoadQueue = false;
		}
	}
	/** Puts a tile in the place of its proxy */
	public void loadConnector(IImmersiveConnectable connector)
	{
		boolean isNew = false;
		Set<LocalWireNetwork> loadedIn = new HashSet<LocalWireNetwork>();
		for(ConnectionPoint point : connector.getConnectionPoints())
		{
			LocalWireNetwork local = localNetsByPos.get(point);
			if(local==null)
			{
				isNew = true;
				local = getLocalNet(point);
			}
			if(loadedIn.add(local))
				local.loadConnector(point.position, connector, false, this);
		}
		if(world!=null && world.isRemote)
			return;
		if(isNew)
			for(Connection connection : connector.getInternalConnections())
				addConnection(connection);
		for(ConnectionPoint point : connector.getConnectionPoints())
		{
			LocalWireNetwork local = localNetsByPos.get(point);
			for(Connection connection : local.getConnections(point))
			{
				IImmersiveConnectable other = local.getConnector(connection.getOtherEnd(point));
				if(!other.isProxy())
					collisionData.addConnection(connection);
			}
		}
	}
	public void onConnectorUnload(IImmersiveConnectable connector)
	{
		if(queuedLoads.get(connector.getPosition())==connector)
			queuedLoads.remove(connector.getPosition());
		processQueuedLoads();
		Map<LocalWireNetwork, Boolean> handled = new HashMap<LocalWireNetwork, Boolean>();
		for(ConnectionPoint point : connector.getConnectionPoints())
		{
			LocalWireNetwork local = localNetsByPos.get(point);
			if(local==null)
				continue;
			Boolean unloaded = handled.get(local);
			if(unloaded==null)
				handled.put(local, unloaded = local.unloadConnector(connector.getPosition(), connector));
			if(unloaded)
				for(Connection connection : local.getConnections(point))
					collisionData.removeConnection(connection);
		}
	}
	public void removeConnector(IImmersiveConnectable connector)
	{
		if(queuedLoads.get(connector.getPosition())==connector)
			queuedLoads.remove(connector.getPosition());
		processQueuedLoads();
		Set<LocalWireNetwork> nets = new HashSet<LocalWireNetwork>();
		for(ConnectionPoint point : connector.getConnectionPoints())
		{
			LocalWireNetwork local = localNetsByPos.get(point);
			if(local==null)
				continue;
			//A new tile can have taken this place already
			IImmersiveConnectable existing = local.getConnector(point);
			if(existing!=connector && !existing.isProxy() && !connector.isProxy())
				continue;
			putLocalNet(point, null);
			nets.add(local);
		}
		for(LocalWireNetwork net : nets)
		{
			net.removeConnector(connector.getPosition());
			if(net.getConnectionPoints().isEmpty())
			{
				net.setInvalid();
				localNetSet.remove(net);
			}
			else
				splitNet(net);
		}
		onChange.run();
	}

	// TICKS

	public void update()
	{
		processQueuedLoads();
		if(world.isRemote)
			return;
		//Wires can burn and change the set
		for(LocalWireNetwork net : localNetSet.toArray(new LocalWireNetwork[0]))
			if(net.isValid())
				net.update(world);
	}

	/** Removes everything that has no connector in the world; loads all chunks with connectors */
	public void sanitize()
	{
		List<ConnectionPoint> missing = new ArrayList<ConnectionPoint>();
		for(ConnectionPoint point : new ArrayList<ConnectionPoint>(localNetsByPos.keySet()))
		{
			TileEntity tile = world.getTileEntity(point.getX(), point.getY(), point.getZ());
			if(!(tile instanceof IImmersiveConnectable) || !((IImmersiveConnectable)tile).getConnectionPoints().contains(point))
				missing.add(point);
		}
		processQueuedLoads();
		for(ConnectionPoint point : missing)
		{
			LocalWireNetwork local = localNetsByPos.get(point);
			for(Connection connection : new ArrayList<Connection>(local.getConnections(point)))
				removeConnection(connection);
			local = localNetsByPos.get(point);
			localNetsByPos.remove(point);
			local.removePoint(point);
			if(local.getConnectionPoints().isEmpty())
				localNetSet.remove(local);
		}
		if(!missing.isEmpty())
		{
			WireLogger.logger.info("Removed {} connection points without a connector", missing.size());
			onChange.run();
		}
	}

	public WireCollisionData getCollisionData()
	{
		return collisionData;
	}
	public IICProxyProvider getProxyProvider()
	{
		return proxyProvider;
	}
	public Collection<LocalWireNetwork> getAllNetworks()
	{
		return Collections.unmodifiableSet(localNetSet);
	}
	public Collection<ConnectionPoint> getAllConnectorsIn(int chunkX, int chunkZ)
	{
		Collection<ConnectionPoint> ret = new ArrayList<ConnectionPoint>();
		for(ConnectionPoint point : localNetsByPos.keySet())
			if(point.getX()>>4==chunkX && point.getZ()>>4==chunkZ)
				ret.add(point);
		return ret;
	}
}
