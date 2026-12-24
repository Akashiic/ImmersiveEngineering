package blusunrize.immersiveengineering.client.nei;

import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;

import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.energy.DieselHandler.FermenterRecipe;

public class NEIFermenterHandler extends NEIMachineHandler<FermenterRecipe>
{
	public NEIFermenterHandler()
	{
		super("block.immersiveengineering.fermenter", "ieFermenter", 126, 59);
	}
	@Override
	protected Iterable<FermenterRecipe> getRecipes()
	{
		return DieselHandler.fermenterList;
	}
	@Override
	protected void addSlots(FermenterRecipe recipe, Layout layout)
	{
		layout.input(recipe.getItemInputs().get(0), 2, 7);
		layout.output(recipe.output, 85, 41);
		if(recipe.fluid!=null)
			layout.outputTank(recipe.fluid, Math.max(250, recipe.fluid.amount), 106, 9, 16, 47);
	}
	@Override
	protected void drawPicture()
	{
		drawPicture("fermenter", 6, 12);
	}
	@Override
	protected void drawTankOverlay(int x, int y)
	{
		bindGui("fermenter");
		drawTexturedModalRect(x, y, 179, 33, 16, 47);
	}
}
