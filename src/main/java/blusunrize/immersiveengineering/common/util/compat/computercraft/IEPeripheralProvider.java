package blusunrize.immersiveengineering.common.util.compat.computercraft;

import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityFloodlight;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityEnergyMeter;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.IPeripheralProvider;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCapacitorCreative;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCapacitorHV;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCapacitorLV;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCapacitorMV;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCrusher;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySampleDrill;

public class IEPeripheralProvider implements IPeripheralProvider
{

	@Override
	public IPeripheral getPeripheral(World world, int x, int y, int z, int side)
	{
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof TileEntityIEBase)
		{
			if (te instanceof TileEntityEnergyMeter&&((TileEntityEnergyMeter)te).dummy==0)
			{
				return new PeripheralEnergyMeter(world, x, y, z);
			}
			if (te instanceof TileEntityCrusher)
			{
				TileEntityCrusher crush = (TileEntityCrusher) te;
				if (crush.getCell().is(0, 1, 2)&&crush.facing==side)
					return new PeripheralCrusher(world, x-crush.offset[0], y-crush.offset[1], z-crush.offset[2]);
				else
					return null;
			}
			if (te instanceof TileEntitySampleDrill)
			{
				if (((TileEntitySampleDrill) te).pos==0)
					return new PeripheralCoreDrill(world, x, y, z);
				else
					return null;
			}
			if (te instanceof TileEntityFloodlight)
				return new PeripheralFloodlight(world, x, y, z);
			if (te instanceof TileEntityCapacitorLV)
			{

				String type = "";
				if (te instanceof TileEntityCapacitorCreative)
					type = "creative";
				else if (te instanceof TileEntityCapacitorHV)
					type = "hv";
				else if (te instanceof TileEntityCapacitorMV)
					type = "mv";
				else if (te instanceof TileEntityCapacitorLV)
					type = "lv";
				return new PeripheralCapacitor(world, x, y, z, type);
			}
		}
		return null;
	}

}
