package blusunrize.immersiveengineering.common.util.compat.opencomputers;

import blusunrize.immersiveengineering.common.util.compat.computers.ComputerDevice;
import blusunrize.immersiveengineering.common.util.compat.computers.ComputerDevices;
import li.cil.oc.api.Network;
import li.cil.oc.api.driver.Block;
import li.cil.oc.api.driver.NamedBlock;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.ManagedPeripheral;
import li.cil.oc.api.network.Node;
import li.cil.oc.api.network.Visibility;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Offers our blocks to adapters */
public class IEDriver implements Block
{
	private static final double TICKS_PER_SECOND = 20;

	@Override
	public boolean worksWith(World world, int x, int y, int z)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile!=null&&ComputerDevices.get(tile)!=null;
	}
	@Override
	public li.cil.oc.api.network.ManagedEnvironment createEnvironment(World world, int x, int y, int z)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		ComputerDevice<?> device = tile==null?null: ComputerDevices.get(tile);
		return device==null?null: new Environment(device, tile);
	}

	private static class Environment extends li.cil.oc.api.prefab.ManagedEnvironment implements NamedBlock, ManagedPeripheral
	{
		private final ComputerDevice<?> device;
		private final TileEntity tile;

		private Environment(ComputerDevice<?> device, TileEntity tile)
		{
			this.device = device;
			this.tile = tile;
			setNode(Network.newNode(this, Visibility.Network).withComponent(preferredName(), Visibility.Network).create());
		}

		@Override
		public String preferredName()
		{
			return "ie_"+device.name;
		}
		@Override
		public int priority()
		{
			return 1000;
		}
		@Override
		public void onConnect(Node node)
		{
			if(node==node())
				device.setAttached(tile, true);
		}
		@Override
		public void onDisconnect(Node node)
		{
			if(node==node())
				device.setAttached(tile, false);
		}

		@Override
		public String[] methods()
		{
			return device.getMethodNames();
		}
		@Override
		public Object[] invoke(String method, Context context, Arguments arguments)
		{
			Object result = device.call(tile, method, arguments.toArray());
			if(device.getEvent(method)==null)
				return new Object[]{result};
			context.pause(((Number)result).intValue()/TICKS_PER_SECOND);
			return new Object[0];
		}
	}
}
