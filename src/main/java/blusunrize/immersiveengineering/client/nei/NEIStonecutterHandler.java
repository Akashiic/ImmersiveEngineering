package blusunrize.immersiveengineering.client.nei;

import net.minecraft.client.gui.Gui;

import codechicken.lib.gui.GuiDraw;

import blusunrize.immersiveengineering.api.crafting.StonecuttingRecipe;
import blusunrize.immersiveengineering.common.util.compat.EtFuturumWorkstations;

public class NEIStonecutterHandler extends NEIMachineHandler<StonecuttingRecipe>
{
	public NEIStonecutterHandler()
	{
		super("", "ieStonecutting", 82, 26);
	}
	@Override
	public String getRecipeName()
	{
		return EtFuturumWorkstations.getStonecutterName();
	}
	@Override
	protected Iterable<StonecuttingRecipe> getRecipes()
	{
		return StonecuttingRecipe.recipeList;
	}
	@Override
	protected void addSlots(StonecuttingRecipe recipe, Layout layout)
	{
		layout.frame(layout.input(recipe.input, 1, 5));
		layout.frame(layout.output(recipe.output, 61, 5));
	}
	@Override
	protected void drawPicture()
	{
		GuiDraw.changeTexture("textures/gui/container/crafting_table.png");
		Gui.func_146110_a(26, 5, 90, 35, 22, 15, 256, 256);
	}
}
