package blusunrize.immersiveengineering.client.nei;

import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;

import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.energy.DieselHandler.RefineryRecipe;

public class NEIRefineryHandler extends NEIMachineHandler<RefineryRecipe>
{
	public NEIRefineryHandler()
	{
		super("block.immersiveengineering.refinery", "ieRefinery", 125, 62);
	}
	@Override
	protected Iterable<RefineryRecipe> getRecipes()
	{
		return DieselHandler.refineryList;
	}
	@Override
	protected void addSlots(RefineryRecipe recipe, Layout layout)
	{
		layout.inputTank(recipe.input0, 50, 7, 10, 16, 47);
		layout.inputTank(recipe.input1, 50, 34, 10, 16, 47);
		layout.input(recipe.catalyst, 67, 16);
		layout.outputTank(recipe.output, 50, 103, 10, 16, 47);
	}
	@Override
	protected void drawPicture()
	{
		drawPicture("refinery", 6, 10);
	}
	@Override
	protected void drawTankOverlay(int x, int y)
	{
		bindGui("refinery");
		drawTexturedModalRect(x, y, 179, 33, 16, 47);
	}
}
