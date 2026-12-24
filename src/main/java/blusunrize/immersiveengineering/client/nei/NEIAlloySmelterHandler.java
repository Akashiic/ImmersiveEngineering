package blusunrize.immersiveengineering.client.nei;

import blusunrize.immersiveengineering.api.crafting.AlloyRecipe;

public class NEIAlloySmelterHandler extends NEIMachineHandler<AlloyRecipe>
{
	public NEIAlloySmelterHandler()
	{
		super("block.immersiveengineering.alloy_smelter", "ieAlloySmelter", 106, 56);
	}
	@Override
	protected Iterable<AlloyRecipe> getRecipes()
	{
		return AlloyRecipe.recipeList;
	}
	@Override
	protected void addSlots(AlloyRecipe recipe, Layout layout)
	{
		layout.input(recipe.input0, 2, 2);
		layout.input(recipe.input1, 30, 2);
		layout.output(recipe.output, 84, 20);
	}
	@Override
	protected void drawPicture()
	{
		drawPicture("alloy_smelter", 36, 15);
	}
	@Override
	protected void draw(AlloyRecipe recipe)
	{
		bindGui("alloy_smelter");
		drawFlame(18, 21, 200);
		drawArrow(47, 20, 200);
	}
}
