package blusunrize.immersiveengineering.api.wires.localhandlers;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.PriorityQueue;

/** Takes energy from the sources of a network to its sinks, and burns wires that carry too much */
public class EnergyTransferHandler extends LocalNetworkHandler implements IWorldTickable
{
	public static final ResourceLocation ID = new ResourceLocation("immersiveengineering", "energy_transfer");

	private final Map<ConnectionPoint, Map<ConnectionPoint, Path>> energyPaths = new HashMap<ConnectionPoint, Map<ConnectionPoint, Path>>();
	private Map<Connection, Double> transferredNextTick = new HashMap<Connection, Double>();
	private Map<Connection, Double> transferredLastTick = new HashMap<Connection, Double>();
	private final Map<ConnectionPoint, EnergyConnector> sources = new HashMap<ConnectionPoint, EnergyConnector>();
	private final Map<ConnectionPoint, EnergyConnector> sinks = new HashMap<ConnectionPoint, EnergyConnector>();
	private final List<SourcePaths> transferPaths = new ArrayList<SourcePaths>();
	/** For the wires at transformers: the most they can carry, and what is left of it in this tick */
	private final Map<Connection, double[]> limits = new HashMap<Connection, double[]>();
	private boolean initialized = false;

	public EnergyTransferHandler(LocalWireNetwork net, GlobalWireNetwork global)
	{
		super(net, global);
	}

	@Override
	public LocalNetworkHandler merge(LocalNetworkHandler other)
	{
		reset();
		return this;
	}
	@Override
	public void onConnectorLoaded(ConnectionPoint point, IImmersiveConnectable connector)
	{
		reset();
	}
	@Override
	public void onConnectorUnloaded(ChunkCoordinates pos, IImmersiveConnectable connector)
	{
		reset();
	}
	@Override
	public void onConnectorRemoved(ChunkCoordinates pos, IImmersiveConnectable connector)
	{
		reset();
	}
	@Override
	public void onConnectionAdded(Connection connection)
	{
		reset();
	}
	@Override
	public void onConnectionRemoved(Connection connection)
	{
		reset();
	}
	/** Has to be called when a connector becomes a source or a sink, or stops to be one */
	public void reset()
	{
		energyPaths.clear();
		transferredNextTick.clear();
		transferredLastTick.clear();
		sinks.clear();
		sources.clear();
		transferPaths.clear();
		limits.clear();
		initialized = false;
	}

	@Override
	public void update(World world)
	{
		transferPower();
		transferredLastTick = transferredNextTick;
		transferredNextTick = new HashMap<Connection, Double>();
		burnOverloaded(world);
	}

	/** Counts energy that a wire carries outside of the usual transfer */
	public void addTransferred(Connection connection, double amount)
	{
		Double before = transferredNextTick.get(connection);
		transferredNextTick.put(connection, before==null?amount: before+amount);
	}
	/** @return the amount of energy transferred by each connection in the last tick. Must not be modified. */
	public Map<Connection, Double> getTransferredLastTick()
	{
		return Collections.unmodifiableMap(transferredLastTick);
	}
	public Map<ConnectionPoint, EnergyConnector> getSources()
	{
		updateSourcesAndSinks();
		return sources;
	}

	/** @return the path with the least loss, or null if there is no path with loss &lt; 1 */
	public Path getPath(ConnectionPoint source, ConnectionPoint sink)
	{
		return getPathsFromSource(source).get(sink);
	}
	public Map<ConnectionPoint, Path> getPathsFromSource(ConnectionPoint source)
	{
		Map<ConnectionPoint, Path> paths = energyPaths.get(source);
		if(paths==null)
			energyPaths.put(source, paths = findPaths(source));
		return Collections.unmodifiableMap(paths);
	}
	/** Dijkstra's algorithm */
	private Map<ConnectionPoint, Path> findPaths(ConnectionPoint source)
	{
		Map<ConnectionPoint, Path> done = new HashMap<ConnectionPoint, Path>();
		Map<ConnectionPoint, Path> shortestKnown = new HashMap<ConnectionPoint, Path>();
		PriorityQueue<Path> queue = new PriorityQueue<Path>(16, (a, b) -> Double.compare(a.loss, b.loss));
		Path start = new Path(new Connection[0], source, source, 0);
		shortestKnown.put(source, start);
		queue.add(start);
		while(!queue.isEmpty())
		{
			Path shortest = queue.poll();
			//Paths that were beaten later are still in the queue
			if(done.containsKey(shortest.end))
				continue;
			done.put(shortest.end, shortest);
			//Loss of 1 means no energy will be transferred, so the paths are irrelevant
			if(shortest.loss>=1)
				break;
			for(Connection next : localNet.getConnections(shortest.end))
			{
				Path alternative = shortest.append(next);
				Path known = shortestKnown.get(alternative.end);
				if(known==null || alternative.loss<known.loss)
				{
					shortestKnown.put(alternative.end, alternative);
					queue.add(alternative);
				}
			}
		}
		return done;
	}

	private void updateSourcesAndSinks()
	{
		if(initialized)
			return;
		initialized = true;
		for(ConnectionPoint point : localNet.getConnectionPoints())
			if(localNet.getConnector(point) instanceof EnergyConnector)
			{
				EnergyConnector connector = (EnergyConnector)localNet.getConnector(point);
				if(connector.isSink(point))
					sinks.put(point, connector);
				if(connector.isSource(point))
					sources.put(point, connector);
				if(connector instanceof LimitingEnergyConnector)
				{
					double limit = ((LimitingEnergyConnector)connector).getPowerLimit();
					for(Connection connection : localNet.getConnections(point))
						limits.put(connection, new double[]{limit, limit});
				}
			}
		for(Entry<ConnectionPoint, EnergyConnector> source : sources.entrySet())
		{
			Map<ConnectionPoint, Path> paths = getPathsFromSource(source.getKey());
			List<SinkPath> sinkPaths = new ArrayList<SinkPath>();
			for(Entry<ConnectionPoint, EnergyConnector> sink : sinks.entrySet())
				if(paths.containsKey(sink.getKey()))
					sinkPaths.add(new SinkPath(sink.getValue(), paths.get(sink.getKey())));
			transferPaths.add(new SourcePaths(source.getKey(), source.getValue(), sinkPaths));
		}
	}

	private void transferPower()
	{
		updateSourcesAndSinks();
		for(double[] limit : limits.values())
			limit[1] = limit[0];
		//The connectors can change the network while they are at it
		for(SourcePaths source : new ArrayList<SourcePaths>(transferPaths))
		{
			int available = source.connector.getAvailableEnergy();
			if(available<=0)
				continue;
			//How much every sink could take from this source
			double sum = 0;
			List<SinkPath> receivers = new ArrayList<SinkPath>();
			List<Double> amounts = new ArrayList<Double>();
			for(SinkPath sink : source.sinks)
			{
				int requested = sink.connector.getRequestedEnergy();
				if(requested<=0)
					continue;
				//The lowest limit of all transformers on the way
				double limit = Double.MAX_VALUE;
				double[] limiting = null;
				for(Connection connection : sink.path.conns)
				{
					double[] here = limits.get(connection);
					if(here!=null && here[1]<limit)
					{
						limiting = here;
						limit = here[1];
					}
				}
				requested = (int)Math.min(requested, limit*(1-sink.path.loss));
				if(requested<=0)
					continue;
				double required = Math.min(requested/(1-sink.path.loss), available);
				if(limiting!=null)
					limiting[1] = limit-Math.min(required, Math.max(available-sum, 0));
				receivers.add(sink);
				amounts.add(required);
				sum += required;
			}
			if(sum==0)
				continue;
			//Everyone gets the same share of what they want
			double factor = Math.min(1, available/sum);
			for(int i=0; i<receivers.size(); i++)
			{
				Path path = receivers.get(i).path;
				double atPoint = factor*amounts.get(i);
				ConnectionPoint current = source.point;
				for(Connection connection : path.conns)
				{
					current = connection.getOtherEnd(current);
					atPoint *= 1-getBasicLoss(connection);
					addTransferred(connection, atPoint);
					if(!current.equals(path.end) && localNet.getConnector(current) instanceof EnergyConnector)
						((EnergyConnector)localNet.getConnector(current)).onEnergyPassedThrough(atPoint);
				}
				receivers.get(i).connector.insertEnergy((int)(atPoint+.01));
			}
			source.connector.extractEnergy(factor<1?available: MathHelper.ceiling_double_int(sum));
		}
	}

	private void burnOverloaded(World world)
	{
		//Burning a wire resets the map
		List<Entry<Connection, Double>> burning = new ArrayList<Entry<Connection, Double>>();
		for(Entry<Connection, Double> entry : transferredLastTick.entrySet())
			if(entry.getKey().type instanceof IEnergyWire && ((IEnergyWire)entry.getKey().type).shouldBurn(entry.getKey(), entry.getValue()))
				burning.add(entry);
		for(Entry<Connection, Double> entry : burning)
			((IEnergyWire)entry.getKey().type).burn(entry.getKey(), entry.getValue(), globalNet, world);
	}
	private static double getBasicLoss(Connection connection)
	{
		if(connection.isInternal())
			return 0;
		return connection.type instanceof IEnergyWire?((IEnergyWire)connection.type).getBasicLossRate(connection): Double.POSITIVE_INFINITY;
	}

	public static class Path
	{
		public final Connection[] conns;
		public final ConnectionPoint start;
		public final ConnectionPoint end;
		public final double loss;

		private Path(Connection[] conns, ConnectionPoint start, ConnectionPoint end, double loss)
		{
			this.conns = conns;
			this.start = start;
			this.end = end;
			this.loss = loss;
		}

		public Path append(Connection next)
		{
			Connection[] path = Arrays.copyOf(conns, conns.length+1);
			path[conns.length] = next;
			return new Path(path, start, next.getOtherEnd(end), loss+(1-loss)*getBasicLoss(next));
		}
	}

	public interface IEnergyWire
	{
		int getTransferRate();
		/** @return the part of the energy that is lost, from 0 to 1 */
		double getBasicLossRate(Connection connection);
		default boolean shouldBurn(Connection connection, double power)
		{
			return power>getTransferRate();
		}
		default void burn(Connection connection, double power, GlobalWireNetwork net, World world)
		{
			net.removeConnection(connection);
			if(!(world instanceof WorldServer))
				return;
			ConnectionPoint end = connection.getEndA();
			for(int i=1; i<16; i++)
			{
				Vec3 pos = connection.getPoint(i/16d, end);
				((WorldServer)world).func_147487_a("flame", end.getX()+pos.xCoord, end.getY()+pos.yCoord, end.getZ()+pos.zCoord, 0, 0, 0, 0, 1);
			}
		}
	}

	public interface EnergyConnector extends IImmersiveConnectable
	{
		boolean isSource(ConnectionPoint point);
		boolean isSink(ConnectionPoint point);
		default int getAvailableEnergy()
		{
			return 0;
		}
		default int getRequestedEnergy()
		{
			return 0;
		}
		default void insertEnergy(int amount)
		{
		}
		default void extractEnergy(int amount)
		{
		}
		default void onEnergyPassedThrough(double amount)
		{
		}
	}
	/** A connector through which only so much energy can go in a tick */
	public interface LimitingEnergyConnector extends EnergyConnector
	{
		double getPowerLimit();
	}

	private static class SinkPath
	{
		final EnergyConnector connector;
		final Path path;

		SinkPath(EnergyConnector connector, Path path)
		{
			this.connector = connector;
			this.path = path;
		}
	}
	private static class SourcePaths
	{
		final ConnectionPoint point;
		final EnergyConnector connector;
		final List<SinkPath> sinks;

		SourcePaths(ConnectionPoint point, EnergyConnector connector, List<SinkPath> sinks)
		{
			this.point = point;
			this.connector = connector;
			this.sinks = sinks;
		}
	}
}
