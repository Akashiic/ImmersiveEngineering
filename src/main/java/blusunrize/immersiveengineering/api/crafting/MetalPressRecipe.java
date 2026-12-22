package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.google.common.collect.ArrayListMultimap;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.ComparableItemStack;

/**
 * @author BluSunrize - 07.01.2016
 *
 * The recipe for the metal press
 */
public class MetalPressRecipe extends MultiblockRecipe
{
	public final Object input;
	public final ComparableItemStack mold;
	public final ItemStack output;
	public final int energy;
	public int inputSize;

	public MetalPressRecipe(ItemStack output, Object input, ItemStack mould, int energy)
	{
		this.output = output;
		this.input = ApiUtils.convertToValidRecipeInput(input);
		this.mold = ApiUtils.createComparableItemStack(mould);
		this.energy = energy;
		inputSize = ApiUtils.getInputSize(this.input);
	}
	public MetalPressRecipe setInputSize(int size)
	{
		this.inputSize = size;
		if(this.input instanceof ItemStack)
			((ItemStack)this.input).stackSize = size;
		return this;
	}

	@Override
	public int getTotalProcessTime()
	{
		return 60;
	}
	@Override
	public int getTotalProcessEnergy()
	{
		return energy;
	}
	@Override
	public List<IngredientStack> getItemInputs()
	{
		return Collections.singletonList(IngredientStack.from(input).copyWithSize(inputSize));
	}
	@Override
	public List<ItemStack> getItemOutputs()
	{
		return stacks(output);
	}
	/** Finds out what to do with the input when it depends on it, like when it gets packed */
	public MetalPressRecipe getActualRecipe(ItemStack input)
	{
		return this;
	}
	public boolean matches(ItemStack input)
	{
		return ApiUtils.stackMatchesObject(input, this.input);
	}


	public static ArrayListMultimap<ComparableItemStack, MetalPressRecipe> recipeList = ArrayListMultimap.create();
	/** Recipes that calculate their results; not shown anywhere */
	public static final Map<ComparableItemStack, MetalPressRecipe> specialRecipes = new HashMap<ComparableItemStack, MetalPressRecipe>();
	public static MetalPressRecipe addRecipe(ItemStack output, Object input, ItemStack mold, int energy)
	{
		MetalPressRecipe r = new MetalPressRecipe(output, input, mold, energy);
		recipeList.put(r.mold, r);
		return r;
	}
	public static MetalPressRecipe findRecipe(ItemStack mould, ItemStack input, boolean checkStackSize)
	{
		if(mould==null || input==null)
			return null;
		ComparableItemStack comp = ApiUtils.createComparableItemStack(mould);
		for(MetalPressRecipe recipe : recipeList.get(comp))
			if(recipe.matches(input) && (!checkStackSize||input.stackSize>=recipe.inputSize))
				return recipe;
		MetalPressRecipe special = specialRecipes.get(comp);
		MetalPressRecipe actual = special==null?null: special.getActualRecipe(input);
		return actual!=null&&(!checkStackSize||input.stackSize>=actual.inputSize)?actual: null;
	}
	public static List<MetalPressRecipe> removeRecipes(ItemStack output)
	{
		List<MetalPressRecipe> list = new ArrayList<MetalPressRecipe>();
		Iterator<MetalPressRecipe> it = recipeList.values().iterator();
		while(it.hasNext())
		{
			MetalPressRecipe ir = it.next();
			if(OreDictionary.itemMatches(ir.output, output, true))
			{
				list.add(ir);
				it.remove();
			}
		}
		return list;
	}

	public static boolean isValidMold(ItemStack itemStack)
	{
		if(itemStack==null)
			return false;
		ComparableItemStack comp = ApiUtils.createComparableItemStack(itemStack);
		return recipeList.containsKey(comp)||specialRecipes.containsKey(comp);
	}
}
