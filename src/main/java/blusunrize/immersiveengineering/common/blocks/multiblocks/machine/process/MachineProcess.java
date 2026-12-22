package blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process;

import java.util.List;
import java.util.function.Function;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;

/** A recipe on its way through a machine */
public abstract class MachineProcess<R extends MultiblockRecipe>
{
	private final String recipeId;
	/** null if it is gone since the machine was saved */
	public final R recipe;
	public final int maxTicks;
	public final int energyPerTick;
	public int processTick;
	boolean finished;
	private int extraTicks = -1;

	protected MachineProcess(R recipe)
	{
		this(recipe, recipe.getId());
	}
	protected MachineProcess(Function<String, R> recipes, NBTTagCompound nbt)
	{
		this(recipes.apply(nbt.getString("recipe")), nbt.getString("recipe"));
		this.processTick = nbt.getInteger("processTick");
	}
	private MachineProcess(R recipe, String id)
	{
		this.recipe = recipe;
		this.recipeId = id;
		this.maxTicks = recipe==null?20: recipe.getTotalProcessTime();
		this.energyPerTick = recipe==null?0: recipe.getTotalProcessEnergy()/maxTicks;
	}

	public void save(NBTTagCompound nbt)
	{
		nbt.setString("recipe", recipeId);
		nbt.setInteger("processTick", processTick);
	}
	public String getRecipeId()
	{
		return recipeId;
	}

	/** What comes out this time */
	protected List<ItemStack> getItemOutputs(ProcessContext<R> context)
	{
		return recipe.getActualItemOutputs();
	}
	/** What comes out at the end */
	protected List<FluidStack> getFluidOutputs()
	{
		return recipe.getFluidOutputs();
	}

	public boolean canProcess(ProcessContext<R> context)
	{
		if(recipe==null)
			return true;
		if(context.getEnergy().extractEnergy(energyPerTick, true)!=energyPerTick)
			return false;
		for(ItemStack output : getItemOutputs(context))
			if(!canOutputItem(context, output))
				return false;
		for(FluidStack output : getFluidOutputs())
			if(!canOutputFluid(context, output))
				return false;
		return context.additionalCanProcessCheck(this);
	}

	public void doProcessTick(ProcessContext<R> context)
	{
		if(recipe==null)
		{
			finished = true;
			return;
		}
		context.getEnergy().extractEnergy(energyPerTick, false);
		processTick++;

		//With a good supply it gets faster and faster
		if(extraTicks<0)
			extraTicks = recipe.getMultipleProcessTicks();
		int averageInsertion = context.getEnergy().getAverageInsertion();
		int averageExtraction = context.getEnergy().getAverageExtraction();
		if(averageInsertion<averageExtraction)
			extraTicks = Math.max(0, extraTicks-1);
		else if(averageInsertion>averageExtraction)
			extraTicks = Math.min(recipe.getMultipleProcessTicks(), extraTicks+1);
		int possible = Math.min(extraTicks, maxTicks-processTick);
		if(energyPerTick>0)
			possible = Math.min(possible, Math.min(averageInsertion, context.getEnergy().getEnergyStored())/energyPerTick);
		if(possible>0)
		{
			context.getEnergy().extractEnergy(energyPerTick*possible, false);
			processTick += possible;
		}

		if(processTick>=maxTicks)
			finish(context);
	}

	protected void finish(ProcessContext<R> context)
	{
		for(ItemStack output : getItemOutputs(context))
			outputItem(context, output);
		for(FluidStack output : getFluidOutputs())
			outputFluid(context, output);
		context.onProcessFinish(this);
		finished = true;
	}

	protected abstract boolean canOutputItem(ProcessContext<R> context, ItemStack output);
	protected abstract boolean canOutputFluid(ProcessContext<R> context, FluidStack output);
	protected abstract void outputItem(ProcessContext<R> context, ItemStack output);
	protected abstract void outputFluid(ProcessContext<R> context, FluidStack output);
}
