package blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process;

import java.util.function.Function;

import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;

/** Everything that goes in here gets into the queue at once */
public class DirectIntake<R extends MultiblockRecipe> extends ItemPort.Intake
{
	private final MachineProcessor<R, ProcessInWorld<R>> processor;
	private final Function<ItemStack, R> recipes;
	private final boolean stacking;

	/** @param stacking whether a whole stack can be one process */
	public DirectIntake(MachineProcessor<R, ProcessInWorld<R>> processor, Function<ItemStack, R> recipes, boolean stacking)
	{
		this.processor = processor;
		this.recipes = recipes;
		this.stacking = stacking;
	}

	@Override
	public ItemStack insertInto(ItemStack stack, boolean simulate)
	{
		R recipe = recipes.apply(stack);
		if(recipe==null)
			return stack;
		ItemStack taken = stack.copy();
		if(!stacking)
			taken.stackSize = recipe.getItemInputs().get(0).inputSize;
		if(taken.stackSize>stack.stackSize||!processor.add(new ProcessInWorld<R>(recipe, taken), simulate, stacking))
			return stack;
		if(taken.stackSize==stack.stackSize)
			return null;
		ItemStack rest = stack.copy();
		rest.stackSize -= taken.stackSize;
		return rest;
	}
}
