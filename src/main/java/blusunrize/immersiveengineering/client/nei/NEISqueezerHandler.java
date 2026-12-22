package blusunrize.immersiveengineering.client.nei;

import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;

import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.energy.DieselHandler.SqueezerRecipe;

public class NEISqueezerHandler extends NEIMachineHandler<SqueezerRecipe>
{
	public NEISqueezerHandler()
	{
		super("block.immersiveengineering.squeezer", "ieSqueezer", 126, 59);
	}
	@Override
	protected Iterable<SqueezerRecipe> getRecipes()
	{
		return DieselHandler.squeezerList;
	}
	@Override
	protected void addSlots(SqueezerRecipe recipe, Layout layout)
	{
		layout.input(recipe.getItemInputs().get(0), 2, 23);
		layout.output(recipe.output, 85, 41);
		if(recipe.fluid!=null)
			layout.outputTank(recipe.fluid, Math.max(250, recipe.fluid.amount), 106, 9, 16, 47);
	}
	@Override
	protected void drawPicture()
	{
		drawPicture("squeezer", 6, 12);
	}
	@Override
	protected void drawTankOverlay(int x, int y)
	{
		bindGui("squeezer");
		drawTexturedModalRect(x, y, 179, 33, 16, 47);
	}
}
