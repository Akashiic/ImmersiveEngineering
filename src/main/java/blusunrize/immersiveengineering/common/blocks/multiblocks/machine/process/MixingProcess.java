package blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;

/** Turns the fluid of the tank into that of the recipe bit by bit */
public class MixingProcess extends ProcessInMachine<MixerRecipe>
{
	private final MultiFluidTank tank;

	public MixingProcess(MixerRecipe recipe, MultiFluidTank tank, int... inputSlots)
	{
		super(recipe, inputSlots);
		this.tank = tank;
	}
	public MixingProcess(Function<String, MixerRecipe> recipes, NBTTagCompound nbt, MultiFluidTank tank)
	{
		super(recipes, nbt);
		this.tank = tank;
	}

	@Override
	protected List<FluidStack> getFluidInputs()
	{
		return Collections.emptyList();
	}
	@Override
	protected List<FluidStack> getFluidOutputs()
	{
		return Collections.emptyList();
	}

	private FluidStack drain(int amount, boolean doDrain)
	{
		FluidStack input = recipe.fluidInput.copy();
		input.amount = amount;
		return tank.drain(input, doDrain);
	}
	@Override
	public boolean canProcess(ProcessContext<MixerRecipe> context)
	{
		//What comes in fits into the place of what goes out
		return recipe==null||context.getEnergy().extractEnergy(energyPerTick, true)==energyPerTick&&drain(1, false)!=null;
	}
	@Override
	public void doProcessTick(ProcessContext<MixerRecipe> context)
	{
		int tick = processTick;
		super.doProcessTick(context);
		if(recipe==null)
			return;
		int interval = Math.max(maxTicks/recipe.fluidAmount, 1);
		for(; tick<processTick; tick++)
			if(tick%interval==0)
			{
				int amount = recipe.fluidAmount/maxTicks;
				int leftover = recipe.fluidAmount%maxTicks;
				if(leftover>0)
				{
					double ticksBetweenExtra = maxTicks/(double)leftover;
					if(Math.floor(processTick/ticksBetweenExtra)!=Math.floor((processTick-1)/ticksBetweenExtra))
						amount++;
				}
				FluidStack drained = drain(amount, true);
				if(drained==null)
					continue;
				FluidStack output = recipe.fluidOutput.copy();
				output.amount = drained.amount;
				tank.fillRecipe(output, true);
			}
	}
}
