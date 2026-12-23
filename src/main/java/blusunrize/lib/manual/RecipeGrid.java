package blusunrize.lib.manual;

import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The inputs of a crafting recipe, row by row */
public class RecipeGrid
{
	public final int width;
	public final int height;
	/** The stacks that fit in each place */
	public final List<List<ItemStack>> inputs = new ArrayList<List<ItemStack>>();

	private RecipeGrid(int width, int height, List<?> inputs)
	{
		this.width = width;
		this.height = height;
		for(Object input : inputs)
			this.inputs.add(ManualUtils.getDisplayStacks(input));
	}

	/** @return null for recipes that do not tell their inputs */
	public static RecipeGrid of(IRecipe recipe)
	{
		if(recipe instanceof ShapedRecipes)
		{
			ShapedRecipes shaped = (ShapedRecipes)recipe;
			return new RecipeGrid(shaped.recipeWidth, shaped.recipeHeight, Arrays.asList(shaped.recipeItems));
		}
		if(recipe instanceof ShapedOreRecipe)
		{
			ShapedOreRecipe shaped = (ShapedOreRecipe)recipe;
			int width = ReflectionHelper.<Integer, ShapedOreRecipe>getPrivateValue(ShapedOreRecipe.class, shaped, "width");
			int height = ReflectionHelper.<Integer, ShapedOreRecipe>getPrivateValue(ShapedOreRecipe.class, shaped, "height");
			return new RecipeGrid(width, height, Arrays.asList(shaped.getInput()));
		}
		if(recipe instanceof ShapelessRecipes)
			return shapeless(((ShapelessRecipes)recipe).recipeItems);
		if(recipe instanceof ShapelessOreRecipe)
			return shapeless(((ShapelessOreRecipe)recipe).getInput());
		return null;
	}
	private static RecipeGrid shapeless(List<?> inputs)
	{
		return new RecipeGrid(Math.max(1, Math.min(inputs.size(), 3)), (inputs.size()-1)/3+1, inputs);
	}
}
