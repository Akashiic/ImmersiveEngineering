package blusunrize.immersiveengineering.client.nei;

import net.minecraftforge.fluids.FluidStack;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.crafting.CokeOvenRecipe;
import blusunrize.immersiveengineering.common.IEContent;

public class NEICokeOvenHandler extends NEIMachineHandler<CokeOvenRecipe>
{
	public NEICokeOvenHandler()
	{
		super("block.immersiveengineering.coke_oven", "ieCokeOven", 123, 55);
	}
	@Override
	protected Iterable<CokeOvenRecipe> getRecipes()
	{
		return CokeOvenRecipe.recipeList;
	}
	@Override
	protected void addSlots(CokeOvenRecipe recipe, Layout layout)
	{
		layout.input(recipe.input, 4, 19);
		layout.output(recipe.output, 59, 19);
		layout.batch(ApiUtils.getInputSize(recipe.input));
		if(recipe.creosoteOutput>0)
			layout.outputTank(new FluidStack(IEContent.fluidCreosote, recipe.creosoteOutput), 12000, 103, 4, 16, 47);
	}
	@Override
	protected void drawPicture()
	{
		drawPicture("coke_oven", 26, 16);
	}
	@Override
	protected void drawTankOverlay(int x, int y)
	{
		bindGui("coke_oven");
		drawTexturedModalRect(x, y, 178, 33, 16, 47);
	}
	@Override
	protected void draw(CokeOvenRecipe recipe)
	{
		bindGui("coke_oven");
		drawFlame(31, 20, 500);
	}
}
