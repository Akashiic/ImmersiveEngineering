package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWoodenBarrel;

/** Holds any fluid and stops giving it away when it has a redstone signal */
public class TileEntityMetalBarrel extends TileEntityWoodenBarrel
{
	@Override
	public void updateEntity()
	{
		if(!worldObj.isRemote && !isPowered())
			super.updateEntity();
	}
	@Override
	protected String getRefusal(FluidStack fluid)
	{
		return null;
	}
}
