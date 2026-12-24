package blusunrize.immersiveengineering.common.entities;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMetalBarrel;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWoodenBarrel;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;

public class EntityMinecartBarrel extends EntityIEMinecart<TileEntityWoodenBarrel> implements IFluidHandler
{
	public EntityMinecartBarrel(World world)
	{
		super(world);
	}
	@Override
	protected TileEntityWoodenBarrel createContents()
	{
		return new TileEntityWoodenBarrel();
	}
	@Override
	protected int getItemMeta()
	{
		return 2;
	}
	@Override
	public Block func_145817_o()
	{
		return IEContent.blockWoodenBarrel;
	}
	@Override
	protected void writeToItem(ItemStack stack)
	{
		if(getTank().getFluidAmount()>0)
			getContents().writeTank(ItemNBTHelper.getTag(stack), true);
	}
	@Override
	public void readFromItem(ItemStack stack)
	{
		if(stack.hasTagCompound())
			getContents().readTank(stack.getTagCompound());
	}
	@Override
	public boolean interactFirst(EntityPlayer player)
	{
		return super.interactFirst(player) || getContents().useContainer(player);
	}
	private FluidTank getTank()
	{
		return getContents().tank;
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
	{
		return getContents().isFluidValid(resource)?getTank().fill(resource, doFill): 0;
	}
	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
	{
		return resource==null || !resource.isFluidEqual(getTank().getFluid())?null: getTank().drain(resource.amount, doDrain);
	}
	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
	{
		return getTank().drain(maxDrain, doDrain);
	}
	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid)
	{
		return true;
	}
	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid)
	{
		return true;
	}
	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from)
	{
		return new FluidTankInfo[]{getTank().getInfo()};
	}

	/** Holds everything */
	public static class Metal extends EntityMinecartBarrel
	{
		public Metal(World world)
		{
			super(world);
		}
		@Override
		protected TileEntityWoodenBarrel createContents()
		{
			return new TileEntityMetalBarrel();
		}
		@Override
		protected int getItemMeta()
		{
			return 3;
		}
		@Override
		public Block func_145817_o()
		{
			return IEContent.blockMetalBarrel;
		}
	}
}
