package blusunrize.immersiveengineering.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Collection;
import java.util.Collections;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IWireSyncManager;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.EnergyConnector;
import blusunrize.immersiveengineering.api.wires.proxy.DefaultProxyProvider;
import blusunrize.immersiveengineering.api.wires.proxy.IICProxy;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.wires.IEWireTypes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;

/** How wires join connectors into networks, and what becomes of the energy on the way */
public class WireNetworkTest
{
	private static final IWireSyncManager NO_SYNC = new IWireSyncManager()
	{
		@Override
		public void onConnectionAdded(Connection connection)
		{
		}
		@Override
		public void onConnectionRemoved(Connection connection)
		{
		}
		@Override
		public void onConnectionEndpointsChanged(Connection connection)
		{
		}
	};

	private static class Connector extends IICProxy implements EnergyConnector
	{
		final ConnectionPoint point;
		int available = 0;
		int requested = 0;
		int received = 0;
		int taken = 0;
		double passed = 0;

		Connector(ChunkCoordinates pos)
		{
			super(null, pos, Collections.<Connection>emptyList(), Collections.singleton(new ConnectionPoint(pos, 0)));
			point = new ConnectionPoint(pos, 0);
		}
		@Override
		public boolean isProxy()
		{
			return false;
		}
		@Override
		public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
		{
			return Vec3.createVectorHelper(.5, .5, .5);
		}
		@Override
		public Collection<ResourceLocation> getRequestedHandlers()
		{
			return Collections.singleton(EnergyTransferHandler.ID);
		}
		@Override
		public boolean isSource(ConnectionPoint point)
		{
			return available>0;
		}
		@Override
		public boolean isSink(ConnectionPoint point)
		{
			return requested>0;
		}
		@Override
		public int getAvailableEnergy()
		{
			return available;
		}
		@Override
		public int getRequestedEnergy()
		{
			return requested;
		}
		@Override
		public void insertEnergy(int amount)
		{
			received += amount;
		}
		@Override
		public void extractEnergy(int amount)
		{
			taken += amount;
		}
		@Override
		public void onEnergyPassedThrough(double amount)
		{
			passed += amount;
		}
	}

	private GlobalWireNetwork net;
	private Connector[] row;

	@BeforeClass
	public static void wires()
	{
		Config.setDoubleArray("cableLossRatio", new double[]{.0125, .003, .0008});
		Config.setIntArray("cableLength", new int[]{16, 16, 32, 32, 32, 32, 16, 16});
		Config.setIntArray("cableTransferRate", new int[]{2048, 8192, 32768});
		if(WireType.COPPER==null)
			IEWireTypes.register();
	}
	@Before
	public void connectors()
	{
		net = new GlobalWireNetwork(null, new DefaultProxyProvider(null), NO_SYNC, () -> {
		});
		row = new Connector[4];
		for(int i=0; i<row.length; i++)
			net.onConnectorLoad(row[i] = new Connector(new ChunkCoordinates(16*i, 64, 0)));
	}
	private Connection connect(int from, int to, WireType type)
	{
		Connection connection = new Connection(type, row[from].point, row[to].point, net);
		net.addConnection(connection);
		return connection;
	}
	private LocalWireNetwork netOf(int i)
	{
		return net.getLocalNet(row[i].point);
	}
	private EnergyTransferHandler energyOf(int i)
	{
		return netOf(i).getHandler(EnergyTransferHandler.ID, EnergyTransferHandler.class);
	}

	@Test
	public void wiresJoinAndSplitNetworks()
	{
		assertNotSame(netOf(0), netOf(1));
		connect(0, 1, WireType.COPPER);
		Connection middle = connect(1, 2, WireType.COPPER);
		connect(2, 3, WireType.COPPER);
		assertSame(netOf(0), netOf(3));
		assertEquals(4, netOf(0).getConnectionPoints().size());
		net.removeConnection(middle);
		assertSame(netOf(0), netOf(1));
		assertSame(netOf(2), netOf(3));
		assertNotSame(netOf(1), netOf(2));
		assertEquals(1, netOf(1).getConnections(row[1].point).size());
	}

	@Test
	public void aCircleSurvivesACut()
	{
		connect(0, 1, WireType.COPPER);
		connect(1, 2, WireType.COPPER);
		Connection cut = connect(0, 2, WireType.STEEL);
		net.removeConnection(cut);
		assertSame(netOf(0), netOf(2));
	}

	@Test
	public void networksCanBeSaved()
	{
		connect(0, 1, WireType.COPPER);
		connect(1, 2, WireType.STEEL);
		NBTTagCompound nbt = new NBTTagCompound();
		net.writeToNBT(nbt);
		GlobalWireNetwork loaded = new GlobalWireNetwork(null, new DefaultProxyProvider(null), NO_SYNC, () -> {
		});
		loaded.readFromNBT(nbt);
		assertSame(loaded.getLocalNet(row[0].point), loaded.getLocalNet(row[2].point));
		assertNotSame(loaded.getLocalNet(row[0].point), loaded.getLocalNet(row[3].point));
		Collection<Connection> middle = loaded.getLocalNet(row[1].point).getConnections(row[1].point);
		assertEquals(2, middle.size());
		assertTrue(middle.contains(connect(1, 0, WireType.COPPER)));
	}

	@Test
	public void lossCompoundsOverTheLength()
	{
		connect(0, 1, WireType.COPPER);
		connect(1, 2, WireType.COPPER);
		connect(2, 3, WireType.STEEL);
		EnergyTransferHandler energy = energyOf(0);
		assertEquals(.0125, energy.getPath(row[0].point, row[1].point).loss, 1e-6);
		assertEquals(1-Math.pow(1-.0125, 2), energy.getPath(row[0].point, row[2].point).loss, 1e-6);
		assertEquals(.0004, energy.getPath(row[3].point, row[2].point).loss, 1e-6);
	}

	@Test
	public void theShortestPathIsTheOneWithTheLeastLoss()
	{
		connect(0, 1, WireType.COPPER);
		connect(0, 2, WireType.STEEL);
		connect(2, 1, WireType.STEEL);
		assertEquals(2, energyOf(0).getPath(row[0].point, row[1].point).conns.length);
	}

	@Test
	public void energyIsShared()
	{
		row[0].available = 1000;
		row[1].requested = 1000;
		row[2].requested = 1000;
		connect(0, 1, WireType.ELECTRUM);
		connect(1, 2, WireType.ELECTRUM);
		energyOf(0).update(null);
		assertEquals(1000, row[0].taken);
		//The far one asks for more to make up for its loss, and gets as much as the other
		assertEquals(row[1].received, row[2].received, 2);
		assertEquals(1000*(1-.0045), row[1].received+row[2].received, 2);
		//What goes on to the third one, as it arrives at the second
		assertEquals(row[2].received/(1-.003), row[1].passed, 2);
	}

	@Test
	public void theRequestedAmountArrives()
	{
		row[0].available = 1000;
		row[2].requested = 200;
		connect(0, 1, WireType.COPPER);
		connect(1, 2, WireType.COPPER);
		energyOf(0).update(null);
		assertEquals(200, row[2].received);
		assertEquals(Math.ceil(200/Math.pow(1-.0125, 2)), row[0].taken, 0);
	}

	@Test
	public void overloadedWiresBurn()
	{
		row[0].available = 4000;
		row[1].requested = 3000;
		connect(0, 1, WireType.COPPER);
		energyOf(0).update(null);
		assertEquals(3000, row[1].received);
		assertNotSame(netOf(0), netOf(1));
		assertNull(energyOf(0)==null?null: energyOf(0).getPath(row[0].point, row[1].point));
	}

	@Test
	public void wiresHang()
	{
		Connection connection = connect(0, 1, WireType.COPPER);
		assertEquals(.5, connection.getPoint(0, row[0].point).yCoord, 1e-6);
		assertEquals(.5, connection.getPoint(1, row[0].point).yCoord, 1e-6);
		assertEquals(16.5, connection.getPoint(1, row[0].point).xCoord, 1e-6);
		double middle = connection.getPoint(.5, row[0].point).yCoord;
		assertTrue(middle<0 && middle>-1);
		assertEquals(middle, connection.getPoint(.5, row[1].point).yCoord, 1e-6);
	}
}
