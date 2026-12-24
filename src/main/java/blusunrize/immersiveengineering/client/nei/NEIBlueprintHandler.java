package blusunrize.immersiveengineering.client.nei;

import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.item.ItemStack;

public class NEIBlueprintHandler extends NEIMachineHandler<Entry<String, BlueprintCraftingRecipe>>
{
	public NEIBlueprintHandler()
	{
		super("block.immersiveengineering.workbench", "ieBlueprintCrafting", 176, 54);
	}
	@Override
	protected Iterable<Entry<String, BlueprintCraftingRecipe>> getRecipes()
	{
		List<Entry<String, BlueprintCraftingRecipe>> recipes = new ArrayList<Entry<String, BlueprintCraftingRecipe>>();
		for(String category : BlueprintCraftingRecipe.blueprintCategories)
			for(BlueprintCraftingRecipe recipe : BlueprintCraftingRecipe.recipeList.get(category))
				recipes.add(new SimpleEntry<String, BlueprintCraftingRecipe>(category, recipe));
		return recipes;
	}
	@Override
	protected void addSlots(Entry<String, BlueprintCraftingRecipe> entry, Layout layout)
	{
		BlueprintCraftingRecipe recipe = entry.getValue();
		int category = BlueprintCraftingRecipe.blueprintCategories.indexOf(entry.getKey());
		layout.frame(layout.input(new ItemStack(IEContent.itemBlueprint, 1, category), 25, 6));
		int y = recipe.getItemInputs().size()<=4?13: 1;
		int i = 0;
		for(Object input : recipe.getItemInputs())
			layout.frame(layout.input(input, 81+i%2*18, y+i++/2*18));
		layout.frame(layout.output(recipe.output, 141, 15));
	}
	@Override
	protected void drawPicture()
	{
		drawPicture("workbench", 0, 11);
	}
}
