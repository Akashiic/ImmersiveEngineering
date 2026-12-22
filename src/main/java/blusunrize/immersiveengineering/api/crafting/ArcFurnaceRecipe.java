package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.api.ApiUtils;

public class ArcFurnaceRecipe extends MultiblockRecipe
{
	public static final String RECYCLING = "Recycling";

	public final Object input;
	public final String oreInputString;
	public final ItemStack output;
	public final ItemStack slag;
	public final Object[] additives;
	public final int time;
	public final int energyPerTick;
	public final List<ItemStack> secondaryOutputs = new ArrayList<ItemStack>();
	/** How likely each of the secondary outputs is, from 0 to 1 */
	public final List<Float> secondaryChances = new ArrayList<Float>();

	/** null for most recipes */
	public String specialRecipeType;

	public ArcFurnaceRecipe(ItemStack output, Object input, ItemStack slag, int time, int energyPerTick, Object... additives)
	{
		this.output = output;
		this.input = input==null?null: ApiUtils.convertToValidRecipeInput(input);
		this.oreInputString = input instanceof String?(String)input: null;
		this.slag = slag;
		this.time = time;
		this.energyPerTick = energyPerTick;
		this.additives = new Object[additives==null?0: additives.length];
		for(int i=0; i<this.additives.length; i++)
			this.additives[i] = ApiUtils.convertToValidRecipeInput(additives[i]);
	}
	public ArcFurnaceRecipe addSecondaryOutput(ItemStack stack, float chance)
	{
		secondaryOutputs.add(stack);
		secondaryChances.add(chance);
		return this;
	}
	public ArcFurnaceRecipe setSpecialRecipeType(String type)
	{
		this.specialRecipeType = type;
		return this;
	}

	@Override
	public int getTotalProcessTime()
	{
		return time;
	}
	@Override
	public int getTotalProcessEnergy()
	{
		return time*energyPerTick;
	}
	private static IngredientStack toIngredient(Object input)
	{
		return IngredientStack.from(input).copyWithSize(ApiUtils.getInputSize(input));
	}
	@Override
	public List<IngredientStack> getItemInputs()
	{
		List<IngredientStack> inputs = new ArrayList<IngredientStack>();
		inputs.add(toIngredient(input));
		inputs.addAll(getAdditives());
		return inputs;
	}
	public List<IngredientStack> getAdditives()
	{
		List<IngredientStack> list = new ArrayList<IngredientStack>();
		for(Object additive : additives)
			if(additive!=null)
				list.add(toIngredient(additive));
		return list;
	}
	/** What comes out if nothing is known about the input, without the secondary outputs */
	@Override
	public List<ItemStack> getItemOutputs()
	{
		return stacks(output);
	}

	/** @param seed the same one always gives the same secondary outputs */
	public List<ItemStack> generateActualOutput(ItemStack input, ItemStack[] additives, long seed)
	{
		Random random = new Random(seed);
		List<ItemStack> outputs = new ArrayList<ItemStack>();
		for(ItemStack stack : getItemOutputs())
			outputs.add(stack.copy());
		for(int i=0; i<secondaryOutputs.size(); i++)
		{
			if(secondaryChances.get(i)<random.nextFloat())
				continue;
			ItemStack secondary = secondaryOutputs.get(i).copy();
			for(ItemStack other : outputs)
				if(secondary!=null&&other.isItemEqual(secondary)&&ItemStack.areItemStackTagsEqual(other, secondary))
				{
					other.stackSize += secondary.stackSize;
					secondary = null;
				}
			if(secondary!=null)
				outputs.add(secondary);
		}
		return outputs;
	}

	public boolean matches(ItemStack input, ItemStack[] additives)
	{
		return isValidInput(input)&&getConsumedAdditives(additives, false)!=null;
	}
	/**
	 * @param consume whether to take them away from the stacks, which may be left with a size of 0
	 * @return how much is taken from each stack, or null if there is not enough
	 */
	public int[] getConsumedAdditives(ItemStack[] additives, boolean consume)
	{
		int[] consumed = new int[additives.length];
		for(Object additive : this.additives)
		{
			if(additive==null)
				continue;
			int missing = ApiUtils.getInputSize(additive);
			for(int i=0; i<additives.length&&missing>0; i++)
				if(additives[i]!=null&&additives[i].stackSize>consumed[i]&&ApiUtils.stackMatchesObject(additives[i], additive))
				{
					int taken = Math.min(missing, additives[i].stackSize-consumed[i]);
					consumed[i] += taken;
					missing -= taken;
				}
			if(missing>0)
				return null;
		}
		if(consume)
			for(int i=0; i<consumed.length; i++)
				if(additives[i]!=null)
					additives[i].stackSize -= consumed[i];
		return consumed;
	}
	public boolean isValidInput(ItemStack stack)
	{
		return stack!=null&&stack.stackSize>=ApiUtils.getInputSize(input)&&ApiUtils.stackMatchesObject(stack, input);
	}
	public boolean isValidAdditive(ItemStack stack)
	{
		for(Object additive : additives)
			if(additive!=null&&stack.stackSize>=ApiUtils.getInputSize(additive)&&ApiUtils.stackMatchesObject(stack, additive))
				return true;
		return false;
	}

	public static ArrayList<ArcFurnaceRecipe> recipeList = new ArrayList<ArcFurnaceRecipe>();
	public static ArcFurnaceRecipe addRecipe(ItemStack output, Object input, ItemStack slag, int time, int energyPerTick, Object... additives)
	{
		ArcFurnaceRecipe recipe = new ArcFurnaceRecipe(output, input, slag, time, energyPerTick, additives);
		if(recipe.input!=null)
			recipeList.add(recipe);
		return recipe;
	}
	public static ArcFurnaceRecipe findRecipe(ItemStack input, ItemStack[] additives)
	{
		for(ArcFurnaceRecipe recipe : recipeList)
			if(recipe!=null&&recipe.matches(input, additives))
				return recipe;
		return null;
	}
	public static List<ArcFurnaceRecipe> removeRecipes(ItemStack stack)
	{
		List<ArcFurnaceRecipe> list = new ArrayList<ArcFurnaceRecipe>();
		Iterator<ArcFurnaceRecipe> it = recipeList.iterator();
		while(it.hasNext())
		{
			ArcFurnaceRecipe recipe = it.next();
			if(OreDictionary.itemMatches(recipe.output, stack, true))
			{
				list.add(recipe);
				it.remove();
			}
		}
		return list;
	}

	public static boolean isValidRecipeInput(ItemStack stack)
	{
		for(ArcFurnaceRecipe recipe : recipeList)
			if(recipe!=null&&recipe.isValidInput(stack))
				return true;
		return false;
	}
	public static boolean isValidRecipeAdditive(ItemStack stack)
	{
		for(ArcFurnaceRecipe recipe : recipeList)
			if(recipe!=null&&recipe.isValidAdditive(stack))
				return true;
		return false;
	}

	public static final List<Object> recyclingAllowed = new ArrayList<Object>();
	/** Lets the arc furnace take an item, or all of an entry of the ore dictionary, apart. Tools and armor are allowed anyway. */
	public static void allowItemForRecycling(Object stack)
	{
		recyclingAllowed.add(ApiUtils.convertToValidRecipeInput(stack));
	}
	public static final List<Object> invalidRecyclingOutput = new ArrayList<Object>();
	/** Keeps an item from coming out of recycling, like ingots that should not be reclaimed */
	public static void makeItemInvalidRecyclingOutput(Object stack)
	{
		invalidRecyclingOutput.add(ApiUtils.convertToValidRecipeInput(stack));
	}
}
