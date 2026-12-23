package blusunrize.immersiveengineering.client.manual;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.crafting.canon.CanonRecipes;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualRecipeRef;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.PositionedItemStack;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

/** What a blueprint makes from what */
public class ManualElementBlueprint extends ManualElementIECrafting
{
	private final ManualRecipeRef[] refs;

	public ManualElementBlueprint(ManualInstance manual, ManualRecipeRef... refs)
	{
		super(manual);
		this.refs = refs;
		recalculateCraftingRecipes();
	}

	@Override
	protected void findRecipes()
	{
		for(ManualRecipeRef ref : refs)
			for(BlueprintCraftingRecipe recipe : find(ref))
			{
				List<IngredientStack> inputs = recipe.getItemInputs();
				int rows = (inputs.size()+1)/2;
				int middle = rows*9;
				List<PositionedItemStack> stacks = new ArrayList<PositionedItemStack>();
				for(int i = 0; i<inputs.size(); i++)
					stacks.add(new PositionedItemStack(ManualUtils.getDisplayStacks(inputs.get(i).getSizedStackList()), 32+i%2*18, i/2*18));
				stacks.add(new PositionedItemStack(recipe.output, 86, middle-9));
				stacks.add(new PositionedItemStack(getBlueprint(recipe), 8, middle-9));
				addRecipe(stacks, 69, middle-5, rows*18);
				addProvidedItem(recipe.output);
			}
	}
	private static ItemStack getBlueprint(BlueprintCraftingRecipe recipe)
	{
		for(Entry<String, BlueprintCraftingRecipe> entry : BlueprintCraftingRecipe.recipeList.entries())
			if(entry.getValue()==recipe)
				return new ItemStack(IEContent.itemBlueprint, 1, BlueprintCraftingRecipe.blueprintCategories.indexOf(entry.getKey()));
		return null;
	}
	private static List<BlueprintCraftingRecipe> find(ManualRecipeRef ref)
	{
		if(ref.isRecipeName())
			return CanonRecipes.getRecipes(ref.getRecipeName(), BlueprintCraftingRecipe.class);
		List<BlueprintCraftingRecipe> found = new ArrayList<BlueprintCraftingRecipe>();
		if(ref.isResult())
			for(BlueprintCraftingRecipe recipe : BlueprintCraftingRecipe.recipeList.values())
				if(recipe.output!=null&&recipe.output.isItemEqual(ref.getResult())&&ItemStack.areItemStackTagsEqual(recipe.output, ref.getResult()))
					found.add(recipe);
		return found;
	}
}
