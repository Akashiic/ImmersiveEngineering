package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

/** Items that make plants in the garden cloche grow faster */
public class ClocheFertilizer
{
	public static final List<ClocheFertilizer> recipeList = new ArrayList<ClocheFertilizer>();

	public final IngredientStack input;
	public final float growthModifier;

	public ClocheFertilizer(Object input, float growthModifier)
	{
		this.input = IngredientStack.from(input);
		this.growthModifier = growthModifier;
	}
	public static void addRecipe(Object input, float growthModifier)
	{
		recipeList.add(new ClocheFertilizer(input, growthModifier));
	}
	/** @return 0 if it is no fertilizer */
	public static float getGrowthModifier(ItemStack stack)
	{
		if(stack!=null)
			for(ClocheFertilizer fertilizer : recipeList)
				if(fertilizer.input.matchesItemStackIgnoringSize(stack))
					return fertilizer.growthModifier;
		return 0;
	}
	public static boolean isValid(ItemStack stack)
	{
		return getGrowthModifier(stack)>0;
	}
}
