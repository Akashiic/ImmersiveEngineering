package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** The saw first takes the bark off, which can give an intermediate product, and then cuts what is left if there is a blade */
public class SawmillRecipe extends MultiblockRecipe
{
	public static final ArrayList<SawmillRecipe> recipeList = new ArrayList<SawmillRecipe>();

	public final IngredientStack input;
	/** What is left without the bark; null if the input stays as it is */
	public final ItemStack stripped;
	public final List<ItemStack> secondaryStripping;
	public final ItemStack output;
	public final List<ItemStack> secondaryOutputs;
	private final int energy;

	public SawmillRecipe(ItemStack output, ItemStack stripped, Object input, int energy, List<ItemStack> secondaryStripping, List<ItemStack> secondaryOutputs)
	{
		this.output = output;
		this.stripped = stripped;
		this.input = IngredientStack.from(input);
		this.energy = energy;
		this.secondaryStripping = Collections.unmodifiableList(new ArrayList<ItemStack>(secondaryStripping));
		this.secondaryOutputs = Collections.unmodifiableList(new ArrayList<ItemStack>(secondaryOutputs));
	}

	@Override
	public int getTotalProcessTime()
	{
		return 80;
	}
	@Override
	public int getTotalProcessEnergy()
	{
		return energy;
	}
	@Override
	public List<IngredientStack> getItemInputs()
	{
		return Collections.singletonList(input);
	}
	@Override
	public List<ItemStack> getItemOutputs()
	{
		return Collections.singletonList(output);
	}

	public static SawmillRecipe addRecipe(ItemStack output, ItemStack stripped, Object input, int energy, List<ItemStack> secondaryStripping, List<ItemStack> secondaryOutputs)
	{
		SawmillRecipe recipe = new SawmillRecipe(output, stripped, input, energy, secondaryStripping, secondaryOutputs);
		recipeList.add(recipe);
		return recipe;
	}
	public static SawmillRecipe findRecipe(ItemStack input)
	{
		if(input!=null)
			for(SawmillRecipe recipe : recipeList)
				if(recipe.input.matchesItemStackIgnoringSize(input))
					return recipe;
		return null;
	}
	/** @return the recipes that gave this */
	public static List<SawmillRecipe> removeRecipes(ItemStack output)
	{
		List<SawmillRecipe> removed = new ArrayList<SawmillRecipe>();
		for(SawmillRecipe recipe : recipeList)
			if(OreDictionary.itemMatches(recipe.output, output, true))
				removed.add(recipe);
		recipeList.removeAll(removed);
		return removed;
	}
}
