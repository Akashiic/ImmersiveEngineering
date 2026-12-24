package blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;

/** The inputs move through the machine, where they can be seen, and come out at the end */
public class ProcessInWorld<R extends MultiblockRecipe> extends MachineProcess<R>
{
	public final List<ItemStack> inputItems = new ArrayList<ItemStack>();
	/** From when on it looks like the result, from 0 to 1 */
	private final float transformationPoint;

	public ProcessInWorld(R recipe, float transformationPoint, ItemStack... inputs)
	{
		super(recipe);
		this.transformationPoint = transformationPoint;
		Collections.addAll(inputItems, inputs);
	}
	public ProcessInWorld(R recipe, ItemStack input)
	{
		this(recipe, .5f, input);
	}
	public ProcessInWorld(Function<String, R> recipes, NBTTagCompound nbt)
	{
		super(recipes, nbt);
		this.transformationPoint = nbt.getFloat("transformationPoint");
		NBTTagList list = nbt.getTagList("inputs", 10);
		for(int i=0; i<list.tagCount(); i++)
		{
			ItemStack stack = ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i));
			if(stack!=null)
				inputItems.add(stack);
		}
	}

	@Override
	public void save(NBTTagCompound nbt)
	{
		super.save(nbt);
		nbt.setFloat("transformationPoint", transformationPoint);
		NBTTagList list = new NBTTagList();
		for(ItemStack stack : inputItems)
			list.appendTag(stack.writeToNBT(new NBTTagCompound()));
		nbt.setTag("inputs", list);
	}

	public List<ItemStack> getDisplayItems()
	{
		if(recipe!=null&&processTick/(float)maxTicks>transformationPoint&&!recipe.getItemOutputs().isEmpty())
			return recipe.getItemOutputs();
		return inputItems;
	}

	@Override
	protected void finish(ProcessContext<R> context)
	{
		super.finish(context);
		for(ItemStack input : inputItems)
			for(IngredientStack ingredient : recipe.getItemInputs())
				if(ingredient.matchesItemStackIgnoringSize(input))
				{
					//The next one of a stack
					if(input.stackSize>ingredient.inputSize)
					{
						input.stackSize -= ingredient.inputSize;
						processTick = 0;
						finished = false;
					}
					break;
				}
	}

	@Override
	protected boolean canOutputItem(ProcessContext<R> context, ItemStack output)
	{
		return true;
	}
	@Override
	protected boolean canOutputFluid(ProcessContext<R> context, FluidStack output)
	{
		return false;
	}
	@Override
	protected void outputItem(ProcessContext<R> context, ItemStack output)
	{
		context.outputItem(output);
	}
	@Override
	protected void outputFluid(ProcessContext<R> context, FluidStack output)
	{
		context.outputFluid(output);
	}
}
