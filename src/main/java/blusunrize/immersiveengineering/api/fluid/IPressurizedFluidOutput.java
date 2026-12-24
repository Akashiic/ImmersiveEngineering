package blusunrize.immersiveengineering.api.fluid;

import net.minecraftforge.fluids.FluidStack;

/** Something that sets how much pipes may push into it at once, whether or not there is pressure */
public interface IPressurizedFluidOutput
{
	int getMaxAcceptedFluidAmount(FluidStack resource);
}
