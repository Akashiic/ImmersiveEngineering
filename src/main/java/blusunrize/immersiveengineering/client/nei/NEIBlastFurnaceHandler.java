package blusunrize.immersiveengineering.client.nei;

import blusunrize.immersiveengineering.api.crafting.BlastFurnaceRecipe;
import blusunrize.immersiveengineering.client.ClientUtils;

public class NEIBlastFurnaceHandler extends NEIMachineHandler<BlastFurnaceRecipe>
{
	public NEIBlastFurnaceHandler()
	{
		super("gui.immersiveengineering.blastFurnace", "ieBlastFurnace", 100, 64);
	}
	@Override
	protected Iterable<BlastFurnaceRecipe> getRecipes()
	{
		return BlastFurnaceRecipe.recipeList;
	}
	@Override
	protected void addSlots(BlastFurnaceRecipe recipe, Layout layout)
	{
		layout.input(recipe.input, 10, 8);
		layout.output(recipe.output, 70, 8);
		layout.output(recipe.slag, 70, 44);
	}
	@Override
	protected void drawPicture()
	{
		drawPicture("blast_furnace", 42, 9);
	}
	@Override
	protected void draw(BlastFurnaceRecipe recipe)
	{
		bindGui("blast_furnace");
		drawFlame(12, 27, 300);
		drawArrow(33, 26, 300);
		String time = getSeconds(recipe.time);
		drawText(time, 68-ClientUtils.font().getStringWidth(time), 48);
	}
}
