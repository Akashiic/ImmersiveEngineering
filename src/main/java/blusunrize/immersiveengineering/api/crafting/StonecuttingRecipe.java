package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

import blusunrize.immersiveengineering.api.ApiUtils;

/** What a stonecutter makes of a single item. The game has no such recipes; the stonecutter itself is from another mod */
public class StonecuttingRecipe
{
	public static final List<StonecuttingRecipe> recipeList = new ArrayList<StonecuttingRecipe>();

	public final Object input;
	public final ItemStack output;

	private StonecuttingRecipe(Object input, ItemStack output)
	{
		this.input = input;
		this.output = output;
	}

	/** @param input an item, or the name of an entry of the ore dictionary */
	public static void addRecipe(ItemStack output, Object input)
	{
		recipeList.add(new StonecuttingRecipe(ApiUtils.convertToValidRecipeInput(input), output));
	}
	public static List<StonecuttingRecipe> findRecipes(ItemStack input)
	{
		List<StonecuttingRecipe> recipes = new ArrayList<StonecuttingRecipe>();
		if(input!=null)
			for(StonecuttingRecipe recipe : recipeList)
				if(ApiUtils.stackMatchesObject(input, recipe.input))
					recipes.add(recipe);
		return recipes;
	}
}
