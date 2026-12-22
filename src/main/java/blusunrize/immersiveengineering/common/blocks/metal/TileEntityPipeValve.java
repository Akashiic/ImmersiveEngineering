package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.api.fluid.IFluidPipe;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;

/** Lets fluid through to the side it faces, unless it has a redstone signal */
public class TileEntityPipeValve extends TileEntityDevice implements IFluidHandler, IFluidPipe
{
	/** From the end to the middle: where the ring ends and how far it is from the sides */
	private static final double[][] RINGS = {{0, .125, .125}, {.125, .3125, .25}, {.3125, .6875, .1875}, {.6875, .875, .25}, {.875, 1, .125}};
	private boolean inUse = false;

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		for(double[] ring : RINGS)
		{
			double edge = ring[2], far = 1-edge;
			switch(getFacing()>>1)
			{
				case 0:
					boxes.add(box(edge, ring[0], edge, far, ring[1], far));
					break;
				case 1:
					boxes.add(box(edge, edge, ring[0], far, far, ring[1]));
					break;
				default:
					boxes.add(box(ring[0], edge, edge, ring[1], far, far));
			}
		}
	}
	/** Shows which neighbours can give a signal */
	@Override
	public String getLook(String canonId)
	{
		StringBuilder look = new StringBuilder(canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]);
		for(int side=0; side<6; side++)
			look.append(",").append(BlockIEShaped.SIDES[side]).append("=").append(side>>1!=getFacing()>>1 && isSignalSource(side));
		return look+"]";
	}
	private boolean isSignalSource(int side)
	{
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		TileEntity tile = getNeighbour(side);
		if(tile instanceof TileEntityDevice)
			return ((TileEntityDevice)tile).canConnectRedstone(side);
		return worldObj.getBlock(xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ).canProvidePower();
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return side>>1!=getFacing()>>1;
	}
	@Override
	public boolean canOutputPressurized(boolean consumePower)
	{
		return true;
	}
	private boolean isEnd(ForgeDirection side)
	{
		return side.ordinal()>>1==getFacing()>>1;
	}

	private boolean isOpen(ForgeDirection from, int side)
	{
		return !inUse && from.ordinal()==side && !isPowered();
	}
	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
	{
		TileEntity tile = resource!=null && isOpen(from, getFacing()^1)?getNeighbour(getFacing()): null;
		if(!(tile instanceof IFluidHandler) || !((IFluidHandler)tile).canFill(from, resource.getFluid()))
			return 0;
		inUse = true;
		int filled = ((IFluidHandler)tile).fill(from, resource, doFill);
		inUse = false;
		return filled;
	}
	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
	{
		TileEntity tile = resource!=null && isOpen(from, getFacing())?getNeighbour(getFacing()^1): null;
		if(!(tile instanceof IFluidHandler))
			return null;
		inUse = true;
		FluidStack drained = ((IFluidHandler)tile).drain(from, resource, doDrain);
		inUse = false;
		return drained;
	}
	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
	{
		TileEntity tile = isOpen(from, getFacing())?getNeighbour(getFacing()^1): null;
		if(!(tile instanceof IFluidHandler))
			return null;
		inUse = true;
		FluidStack drained = ((IFluidHandler)tile).drain(from, maxDrain, doDrain);
		inUse = false;
		return drained;
	}
	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid)
	{
		return from.ordinal()==(getFacing()^1);
	}
	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid)
	{
		return from.ordinal()==getFacing();
	}
	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from)
	{
		return isEnd(from)?new FluidTankInfo[]{new FluidTankInfo(null, 0)}: new FluidTankInfo[0];
	}
}
