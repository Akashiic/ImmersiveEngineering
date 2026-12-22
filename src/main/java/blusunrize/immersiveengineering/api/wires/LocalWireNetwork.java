package blusunrize.immersiveengineering.api.wires;

import blusunrize.immersiveengineering.api.wires.localhandlers.ILocalHandlerProvider;
import blusunrize.immersiveengineering.api.wires.localhandlers.IWorldTickable;
import blusunrize.immersiveengineering.api.wires.localhandlers.LocalNetworkHandler;
import blusunrize.immersiveengineering.api.wires.proxy.IICProxyProvider;
import com.google.common.base.Preconditions;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.HashMultiset;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multiset;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

/** Everything that is connected with each other */
public class LocalWireNetwork implements IWorldTickable
{
	private final IICProxyProvider proxyProvider;
	private final Map<ConnectionPoint, Collection<Connection>> connections = new HashMap<ConnectionPoint, Collection<Connection>>();
	private final Map<ChunkCoordinates, IImmersiveConnectable> connectors = new HashMap<ChunkCoordinates, IImmersiveConnectable>();
	private final Map<ResourceLocation, LocalNetworkHandler> handlers = new LinkedHashMap<ResourceLocation, LocalNetworkHandler>();
	/** One user is either one ConnectionPoint in the net (NOT a block) or one connection */
	final Map<ResourceLocation, Multiset<ILocalHandlerProvider>> handlerUsers = new HashMap<ResourceLocation, Multiset<ILocalHandlerProvider>>();
	private List<Runnable> runNextTick = new ArrayList<Runnable>();
	private boolean isValid = true;
	private int version = 0;

	public LocalWireNetwork(GlobalWireNetwork globalNet)
	{
		this.proxyProvider = globalNet.getProxyProvider();
	}
	public LocalWireNetwork(NBTTagCompound subnet, GlobalWireNetwork globalNet)
	{
		this(globalNet);
		NBTTagList proxies = subnet.getTagList("proxies", 10);
		for(int i=0; i<proxies.tagCount(); i++)
		{
			IImmersiveConnectable proxy = proxyProvider.fromNBT(proxies.getCompoundTagAt(i).getCompoundTag("proxy"));
			NBTTagList points = proxies.getCompoundTagAt(i).getTagList("points", 10);
			for(int j=0; j<points.tagCount(); j++)
				addConnector(new ConnectionPoint(points.getCompoundTagAt(j)), proxy, globalNet);
		}
		NBTTagList wires = subnet.getTagList("wires", 10);
		for(int i=0; i<wires.tagCount(); i++)
		{
			Connection wire = new Connection(wires.getCompoundTagAt(i));
			if(connections.containsKey(wire.getEndA()) && connections.containsKey(wire.getEndB()))
				addConnection(wire, globalNet);
			else
				WireLogger.logger.error("Wire from {} to {}, but connector points are {}", wire.getEndA(), wire.getEndB(), connectors);
		}
	}

	public NBTTagCompound writeToNBT()
	{
		NBTTagList wires = new NBTTagList();
		Multimap<ChunkCoordinates, ConnectionPoint> pointsByBlock = HashMultimap.create();
		for(Entry<ConnectionPoint, Collection<Connection>> entry : connections.entrySet())
		{
			pointsByBlock.put(entry.getKey().position, entry.getKey());
			for(Connection connection : entry.getValue())
				if(connection.isPositiveEnd(entry.getKey()))
					wires.appendTag(connection.toNBT());
		}
		NBTTagList proxies = new NBTTagList();
		for(Entry<ChunkCoordinates, IImmersiveConnectable> entry : connectors.entrySet())
		{
			IImmersiveConnectable connector = entry.getValue();
			NBTTagCompound complete = new NBTTagCompound();
			complete.setTag("proxy", proxyProvider.toNBT(connector.isProxy()?connector: proxyProvider.createFor(connector)));
			NBTTagList points = new NBTTagList();
			for(ConnectionPoint point : pointsByBlock.get(entry.getKey()))
				points.appendTag(point.createTag());
			complete.setTag("points", points);
			proxies.appendTag(complete);
		}
		NBTTagCompound ret = new NBTTagCompound();
		ret.setTag("wires", wires);
		ret.setTag("proxies", proxies);
		return ret;
	}

	/** All blocks in the network. Do not modify the result! */
	public Collection<ChunkCoordinates> getConnectors()
	{
		return Collections.unmodifiableCollection(connectors.keySet());
	}
	public IImmersiveConnectable getConnector(ChunkCoordinates pos)
	{
		return connectors.get(pos);
	}
	public IImmersiveConnectable getConnector(ConnectionPoint point)
	{
		return connectors.get(point.position);
	}
	public Collection<ConnectionPoint> getConnectionPoints()
	{
		return connections.keySet();
	}
	/** All connections at the given point. Do not modify the result! */
	public Collection<Connection> getConnections(ConnectionPoint at)
	{
		Collection<Connection> ret = connections.get(at);
		return ret==null?Collections.<Connection>emptySet(): Collections.unmodifiableCollection(ret);
	}

	void addConnector(ConnectionPoint point, IImmersiveConnectable connector, GlobalWireNetwork globalNet)
	{
		++version;
		Preconditions.checkState(!connections.containsKey(point), "Adding connection point %s with connector %s, but it exists already", point, connector);
		connections.put(point, new ArrayList<Connection>());
		IImmersiveConnectable existing = connectors.get(point.position);
		if(existing==null)
			loadConnector(point.position, connector, true, globalNet);
		else
		{
			Preconditions.checkState(existing==connector, "The connector at %s is %s, but expected %s", point, existing, connector);
			addRequestedHandlers(connector, globalNet);
			for(LocalNetworkHandler handler : handlers.values())
				handler.onConnectorLoaded(point, connector);
		}
	}

	void loadConnector(ChunkCoordinates pos, IImmersiveConnectable connector, boolean adding, GlobalWireNetwork globalNet)
	{
		++version;
		IImmersiveConnectable existing = connectors.get(pos);
		if(adding)
			Preconditions.checkState(existing==null, "Adding connector %s at %s, but %s already exists there", connector, pos, existing);
		else if(existing!=null)
		{
			if(existing==connector)
				return;
			//A chunk can be loaded again before its old tiles hear that it was unloaded
			if(!existing.isProxy())
				unloadConnector(pos, existing);
		}
		connectors.put(pos, connector);
		for(ConnectionPoint point : connector.getConnectionPoints())
			if(connections.containsKey(point))
			{
				addRequestedHandlers(connector, globalNet);
				for(LocalNetworkHandler handler : handlers.values())
					handler.onConnectorLoaded(point, connector);
			}
	}

	/** @return whether that connector was the one in this network */
	boolean unloadConnector(ChunkCoordinates pos, IImmersiveConnectable toRemove)
	{
		++version;
		IImmersiveConnectable existing = connectors.get(pos);
		if(toRemove!=existing || existing==null || existing.isProxy())
		{
			WireLogger.info("Tried to unload {} at {}, skipping", toRemove, pos);
			return false;
		}
		connectors.put(pos, proxyProvider.createFor(existing));
		for(LocalNetworkHandler handler : handlers.values())
			handler.onConnectorUnloaded(pos, existing);
		for(ConnectionPoint point : existing.getConnectionPoints())
			if(connections.containsKey(point))
				removeHandlersFor(existing);
		return true;
	}

	LocalWireNetwork merge(LocalWireNetwork other, GlobalWireNetwork globalNet)
	{
		LocalWireNetwork result = new LocalWireNetwork(globalNet);
		for(LocalWireNetwork net : new LocalWireNetwork[]{this, other})
		{
			result.connectors.putAll(net.connectors);
			result.connections.putAll(net.connections);
			for(Entry<ResourceLocation, Multiset<ILocalHandlerProvider>> users : net.handlerUsers.entrySet())
				result.getUsers(users.getKey()).addAll(users.getValue());
			result.runNextTick.addAll(net.runNextTick);
		}
		result.handlers.putAll(other.handlers);
		for(Entry<ResourceLocation, LocalNetworkHandler> entry : handlers.entrySet())
		{
			LocalNetworkHandler theirs = result.handlers.get(entry.getKey());
			result.handlers.put(entry.getKey(), theirs==null?entry.getValue(): theirs.merge(entry.getValue()));
		}
		for(LocalNetworkHandler handler : result.handlers.values())
			handler.setLocalNet(result);
		return result;
	}

	void addConnection(Connection connection, GlobalWireNetwork globalNet)
	{
		++version;
		Collection<Connection> atA = connections.get(connection.getEndA());
		Collection<Connection> atB = connections.get(connection.getEndB());
		Preconditions.checkState(atA!=null && atB!=null, "An end of %s is missing", connection);
		for(Connection existing : atA)
			if(existing.getOtherEnd(connection.getEndA()).equals(connection.getEndB()))
			{
				WireLogger.logger.error("Tried to add a duplicate connection: {}", connection);
				return;
			}
		atA.add(connection);
		atB.add(connection);
		for(LocalNetworkHandler handler : handlers.values())
			handler.onConnectionAdded(connection);
		addRequestedHandlers(connection.type, globalNet);
	}

	void removeConnection(Connection connection)
	{
		++version;
		boolean removed = false;
		for(ConnectionPoint end : connection.getEnds())
		{
			Collection<Connection> atEnd = connections.get(end);
			if(atEnd!=null && atEnd.remove(connection))
				removed = true;
			else
				WireLogger.logger.error("Failed to remove {} from {}", connection, end);
		}
		for(ConnectionPoint end : connection.getEnds())
		{
			IImmersiveConnectable connector = connectors.get(end.position);
			if(connector!=null)
				connector.removeCable(connection, end);
		}
		for(LocalNetworkHandler handler : handlers.values())
			handler.onConnectionRemoved(connection);
		if(removed)
			removeHandlersFor(connection.type);
	}

	void removeConnector(ChunkCoordinates pos)
	{
		++version;
		IImmersiveConnectable connector = connectors.get(pos);
		if(connector==null)
			return;
		//Not only the points that the connector says it has, because a proxy can have none
		List<ConnectionPoint> points = new ArrayList<ConnectionPoint>();
		for(ConnectionPoint point : connections.keySet())
			if(point.position.equals(pos))
				points.add(point);
		for(ConnectionPoint point : points)
		{
			for(Connection connection : new ArrayList<Connection>(connections.get(point)))
			{
				Collection<Connection> atOther = connections.get(connection.getOtherEnd(point));
				if(atOther!=null)
					atOther.remove(connection);
				connections.get(point).remove(connection);
				removeHandlersFor(connection.type);
			}
			removeHandlersFor(connector);
			connections.remove(point);
		}
		connectors.remove(pos);
		for(LocalNetworkHandler handler : handlers.values())
			handler.onConnectorRemoved(pos, connector);
	}

	private void removeHandlersFor(ILocalHandlerProvider provider)
	{
		for(ResourceLocation id : provider.getRequestedHandlers())
		{
			Multiset<ILocalHandlerProvider> users = getUsers(id);
			if(!users.remove(provider))
				WireLogger.logger.error("{} does not use {}, only {} do", provider, id, users);
			if(users.isEmpty())
			{
				handlers.remove(id);
				handlerUsers.remove(id);
			}
		}
	}
	private void addRequestedHandlers(ILocalHandlerProvider provider, GlobalWireNetwork global)
	{
		for(ResourceLocation id : provider.getRequestedHandlers())
		{
			getUsers(id).add(provider);
			if(!handlers.containsKey(id))
				handlers.put(id, LocalNetworkHandler.createHandler(id, this, global));
		}
	}
	private Multiset<ILocalHandlerProvider> getUsers(ResourceLocation id)
	{
		Multiset<ILocalHandlerProvider> users = handlerUsers.get(id);
		if(users==null)
			handlerUsers.put(id, users = HashMultiset.create());
		return users;
	}

	/** @return the networks that take the place of this one, or nothing if it is still in one piece */
	Collection<LocalWireNetwork> split(GlobalWireNetwork globalNet)
	{
		++version;
		Set<ConnectionPoint> toVisit = new HashSet<ConnectionPoint>(getConnectionPoints());
		Collection<LocalWireNetwork> ret = new ArrayList<LocalWireNetwork>();
		while(!toVisit.isEmpty())
		{
			Collection<ConnectionPoint> component = getConnectedComponent(toVisit.iterator().next(), toVisit);
			if(toVisit.isEmpty() && ret.isEmpty())
				break;
			LocalWireNetwork newNet = new LocalWireNetwork(globalNet);
			for(ConnectionPoint point : component)
				newNet.addConnector(point, connectors.get(point.position), globalNet);
			for(ConnectionPoint point : component)
				for(Connection connection : getConnections(point))
					if(connection.isPositiveEnd(point))
						newNet.addConnection(connection, globalNet);
			ret.add(newNet);
		}
		return ret;
	}
	private Collection<ConnectionPoint> getConnectedComponent(ConnectionPoint start, Set<ConnectionPoint> unvisited)
	{
		Deque<ConnectionPoint> open = new ArrayDeque<ConnectionPoint>();
		List<ConnectionPoint> component = new ArrayList<ConnectionPoint>();
		open.push(start);
		unvisited.remove(start);
		while(!open.isEmpty())
		{
			ConnectionPoint current = open.pop();
			component.add(current);
			for(Connection connection : getConnections(current))
			{
				ConnectionPoint other = connection.getOtherEnd(current);
				if(unvisited.remove(other))
					open.push(other);
			}
		}
		return component;
	}

	@Override
	public void update(World world)
	{
		for(LocalNetworkHandler handler : new ArrayList<LocalNetworkHandler>(handlers.values()))
			if(handler instanceof IWorldTickable)
				((IWorldTickable)handler).update(world);
		List<Runnable> toRun = runNextTick;
		runNextTick = new ArrayList<Runnable>();
		for(Runnable task : toRun)
			task.run();
	}
	public void addAsFutureTask(Runnable task)
	{
		runNextTick.add(task);
	}

	/** @return the handler with that id, or null */
	public <T extends LocalNetworkHandler> T getHandler(ResourceLocation id, Class<T> type)
	{
		LocalNetworkHandler handler = handlers.get(id);
		return type.isInstance(handler)?type.cast(handler): null;
	}
	public Collection<LocalNetworkHandler> getAllHandlers()
	{
		return handlers.values();
	}

	void removePoint(ConnectionPoint point)
	{
		++version;
		for(Connection connection : new ArrayList<Connection>(getConnections(point)))
			removeConnection(connection);
		for(ConnectionPoint other : connections.keySet())
			if(!other.equals(point) && other.position.equals(point.position))
			{
				removeHandlersFor(connectors.get(point.position));
				connections.remove(point);
				return;
			}
		removeConnector(point.position);
	}

	public void setInvalid()
	{
		++version;
		isValid = false;
	}
	public boolean isValid()
	{
		return isValid;
	}
	public boolean isValid(ConnectionPoint point)
	{
		return isValid && connections.containsKey(point);
	}
	/** As long as this stays the same, so do the connections, and whether this network is valid */
	public int getVersion()
	{
		return version;
	}

	@Override
	public String toString()
	{
		return "Connectors: "+connectors+", connections: "+connections;
	}
}
