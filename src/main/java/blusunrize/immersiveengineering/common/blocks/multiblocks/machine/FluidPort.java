package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidTank;

/** A place where fluids can go into the tanks of a machine or come out of them */
public class FluidPort
{
	private final IFluidTank[] tanks;
	private final boolean allowFill;
	private final boolean allowDrain;

	public FluidPort(boolean allowFill, boolean allowDrain, IFluidTank... tanks)
	{
		this.tanks = tanks;
		this.allowFill = allowFill;
		this.allowDrain = allowDrain;
	}
	public static FluidPort input(IFluidTank... tanks)
	{
		return new FluidPort(true, false, tanks);
	}
	public static FluidPort output(IFluidTank... tanks)
	{
		return new FluidPort(false, true, tanks);
	}

	/** Whether a fluid may go in, however full the tanks are */
	protected boolean accepts(Fluid fluid)
	{
		return true;
	}
	protected void changed()
	{
	}

	public boolean canFill(Fluid fluid)
	{
		return allowFill&&accepts(fluid);
	}
	public boolean canDrain()
	{
		return allowDrain;
	}
	public int fill(FluidStack fluid, boolean doFill)
	{
		if(fluid==null||!canFill(fluid.getFluid()))
			return 0;
		//First to where the fluid already is
		for(int pass=0; pass<2; pass++)
			for(IFluidTank tank : tanks)
				if((tank.getFluid()!=null&&tank.getFluid().isFluidEqual(fluid))==(pass==0))
				{
					int filled = tank.fill(fluid, doFill);
					if(filled>0)
					{
						if(doFill)
							changed();
						return filled;
					}
				}
		return 0;
	}
	public FluidStack drain(FluidStack fluid, boolean doDrain)
	{
		if(allowDrain&&fluid!=null)
			for(IFluidTank tank : tanks)
				if(fluid.isFluidEqual(tank.getFluid()))
					return drain(tank, fluid.amount, doDrain);
		return null;
	}
	public FluidStack drain(int amount, boolean doDrain)
	{
		if(allowDrain)
			for(IFluidTank tank : tanks)
				if(tank.getFluidAmount()>0)
					return drain(tank, amount, doDrain);
		return null;
	}
	private FluidStack drain(IFluidTank tank, int amount, boolean doDrain)
	{
		FluidStack drained = tank.drain(amount, doDrain);
		if(doDrain&&drained!=null)
			changed();
		return drained;
	}
	public FluidTankInfo[] getInfo()
	{
		FluidTankInfo[] info = new FluidTankInfo[tanks.length];
		for(int i=0; i<info.length; i++)
			info[i] = tanks[i].getInfo();
		return info;
	}
}
