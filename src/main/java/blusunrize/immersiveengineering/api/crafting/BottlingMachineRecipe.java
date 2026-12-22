package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.api.ApiUtils;

/**
 * @author BluSunrize - 27.10.2015
 * <br>
 * The recipe for the bottling machine
 */
public class BottlingMachineRecipe extends MultiblockRecipe
{
	/** The first of the inputs */
	public final Object input;
	public final List<IngredientStack> inputs;
	public final FluidStack fluidInput;
	/** The first of the outputs */
	public final ItemStack output;
	public final List<ItemStack> outputs;

	public BottlingMachineRecipe(ItemStack output, Object input, FluidStack fluidInput)
	{
		this(Collections.singletonList(output), Collections.singletonList(input), fluidInput);
	}
	public BottlingMachineRecipe(List<ItemStack> outputs, List<?> inputs, FluidStack fluidInput)
	{
		this.outputs = Collections.unmodifiableList(new ArrayList<ItemStack>(outputs));
		this.output = outputs.isEmpty()?null: outputs.get(0);
		this.input = inputs.isEmpty()?null: ApiUtils.convertToValidRecipeInput(inputs.get(0));
		List<IngredientStack> ingredients = new ArrayList<IngredientStack>();
		for(Object o : inputs)
		{
			Object valid = ApiUtils.convertToValidRecipeInput(o);
			if(valid!=null)
				ingredients.add(IngredientStack.from(valid));
		}
		this.inputs = Collections.unmodifiableList(ingredients);
		this.fluidInput = fluidInput;
	}

	@Override
	public int getTotalProcessTime()
	{
		return 60;
	}
	@Override
	public int getTotalProcessEnergy()
	{
		return 480;
	}
	@Override
	public List<IngredientStack> getItemInputs()
	{
		return inputs;
	}
	@Override
	public List<ItemStack> getItemOutputs()
	{
		return outputs;
	}
	@Override
	public List<FluidStack> getFluidInputs()
	{
		return fluidInput==null?Collections.<FluidStack>emptyList(): Collections.singletonList(fluidInput);
	}

	public boolean matches(FluidStack fluid, ItemStack... stacks)
	{
		if(fluid==null||fluidInput==null||!fluid.containsFluid(fluidInput))
			return false;
		int[] available = new int[stacks.length];
		for(int i=0; i<stacks.length; i++)
			available[i] = stacks[i]==null?0: stacks[i].stackSize;
		for(IngredientStack ingredient : inputs)
		{
			int need = ingredient.inputSize;
			for(int i=0; i<stacks.length&&need>0; i++)
				if(available[i]>0&&ingredient.matchesItemStackIgnoringSize(stacks[i]))
				{
					int taken = Math.min(need, available[i]);
					need -= taken;
					available[i] -= taken;
				}
			if(need>0)
				return false;
		}
		return true;
	}
	/** What the recipe takes of the given stacks */
	public ItemStack[] getTakenStacks(ItemStack... stacks)
	{
		ItemStack[] taken = new ItemStack[inputs.size()];
		for(int i=0; i<taken.length; i++)
			for(ItemStack stack : stacks)
				if(taken[i]==null&&inputs.get(i).matchesItemStackIgnoringSize(stack))
				{
					taken[i] = stack.copy();
					taken[i].stackSize = inputs.get(i).inputSize;
				}
		return taken;
	}

	public static ArrayList<BottlingMachineRecipe> recipeList = new ArrayList<BottlingMachineRecipe>();
	public static void addRecipe(ItemStack output, Object input, FluidStack fluidInput)
	{
		addRecipe(Collections.singletonList(output), Collections.singletonList(input), fluidInput);
	}
	public static void addRecipe(List<ItemStack> outputs, List<?> inputs, FluidStack fluidInput)
	{
		BottlingMachineRecipe recipe = new BottlingMachineRecipe(outputs, inputs, fluidInput);
		if(recipe.input!=null&&recipe.inputs.size()==inputs.size())
			recipeList.add(recipe);
	}
	public static BottlingMachineRecipe findRecipe(ItemStack input, FluidStack fluid)
	{
		return input==null?null: findRecipe(fluid, input);
	}
	public static BottlingMachineRecipe findRecipe(FluidStack fluid, ItemStack... stacks)
	{
		if(fluid!=null)
			for(BottlingMachineRecipe recipe : recipeList)
				if(recipe.matches(fluid, stacks))
					return recipe;
		return null;
	}
	public static List<BottlingMachineRecipe> removeRecipes(ItemStack stack)
	{
		List<BottlingMachineRecipe> list = new ArrayList<BottlingMachineRecipe>();
		Iterator<BottlingMachineRecipe> it = recipeList.iterator();
		while(it.hasNext())
		{
			BottlingMachineRecipe ir = it.next();
			if(OreDictionary.itemMatches(ir.output, stack, true))
			{
				list.add(ir);
				it.remove();
			}
		}
		return list;
	}
}
