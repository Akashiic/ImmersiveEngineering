package blusunrize.immersiveengineering.common.util.compat.computercraft;

import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityConnectorBundled;
import blusunrize.immersiveengineering.common.util.compat.IECompatModule;
import blusunrize.immersiveengineering.common.util.compat.computers.ComputerDevice;
import blusunrize.immersiveengineering.common.util.compat.computers.ComputerDevices;
import dan200.computercraft.api.ComputerCraftAPI;
import net.minecraft.tileentity.TileEntity;

public class ComputercraftHelper extends IECompatModule
{
	private static final int CHANNELS = 16;

	@Override
	public void preInit()
	{
	}
	@Override
	public void init()
	{
		ComputerCraftAPI.registerPeripheralProvider((world, x, y, z, side) -> {
			TileEntity tile = world.getTileEntity(x, y, z);
			ComputerDevice<?> device = tile==null?null: ComputerDevices.get(tile);
			return device==null?null: new IEPeripheral(device, tile);
		});
		ComputerCraftAPI.registerBundledRedstoneProvider((world, x, y, z, side) -> {
			TileEntity tile = world.getTileEntity(x, y, z);
			if(!(tile instanceof TileEntityConnectorBundled))
				return -1;
			int bits = 0;
			for(int channel = 0; channel < CHANNELS; channel++)
				if(((TileEntityConnectorBundled)tile).getValue(channel) > 0)
					bits |= 1<<channel;
			return bits;
		});
		TileEntityConnectorBundled.EXTRA_SOURCES.add((world, x, y, z, side) -> {
			int output = ComputerCraftAPI.getBundledRedstoneOutput(world, x, y, z, side);
			if(output==0||output==-1)
				return null;
			byte[] values = new byte[CHANNELS];
			for(int channel = 0; channel < CHANNELS; channel++)
				values[channel] = (byte)(15*(output>>channel&1));
			return values;
		});
	}
	@Override
	public void postInit()
	{
	}
}
