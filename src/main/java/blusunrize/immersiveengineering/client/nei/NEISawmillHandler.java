package blusunrize.immersiveengineering.client.nei;

import net.minecraft.client.gui.Gui;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.crafting.SawmillRecipe;

public class NEISawmillHandler extends NEIMachineHandler<SawmillRecipe>
{
	private static final int TEXTURE_SIZE = 128;

	public NEISawmillHandler()
	{
		super("block.immersiveengineering.sawmill", "ieSawmill", 128, 64);
	}
	@Override
	protected Iterable<SawmillRecipe> getRecipes()
	{
		return SawmillRecipe.recipeList;
	}
	@Override
	protected void addSlots(SawmillRecipe recipe, Layout layout)
	{
		layout.input(recipe.input, 3, 7);
		layout.output(recipe.output, 95, 7);
		if(recipe.stripped!=null)
			layout.output(recipe.stripped, 47, 7);
		int i = 0;
		for(ItemStack stack : recipe.secondaryStripping)
			layout.output(stack, 47+i%2*18, 29+i++/2*18);
		i = 0;
		for(ItemStack stack : recipe.secondaryOutputs)
			layout.frame(layout.output(stack, 91+i%2*18, 29+i++/2*18));
	}
	private static void drawElement(int x, int y, int u, int v, int width, int height)
	{
		Gui.func_146110_a(x, y, u, v, width, height, TEXTURE_SIZE, TEXTURE_SIZE);
	}
	@Override
	protected void draw(SawmillRecipe recipe)
	{
		bindGui("jei_elements");
		int width = 66*(cycleticks%80)/80;
		if(recipe.stripped==null)
		{
			drawElement(36, 7, 0, 26, 29, 16);
			drawElement(22, 6, 29, 42, width, 17);
		}
		else
			drawElement(22, 6, 29, 26, width, 16);
	}
	@Override
	protected void drawPicture()
	{
		bindGui("jei_elements");
		drawElement(2, 2, 0, 0, 114, 26);
	}
}
