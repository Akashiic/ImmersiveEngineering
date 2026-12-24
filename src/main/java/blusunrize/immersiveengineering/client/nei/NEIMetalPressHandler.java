package blusunrize.immersiveengineering.client.nei;

import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;

public class NEIMetalPressHandler extends NEIMachineHandler<MetalPressRecipe>
{
	public NEIMetalPressHandler()
	{
		super("block.immersiveengineering.metal_press", "ieMetalPress", 100, 50);
	}
	@Override
	protected Iterable<MetalPressRecipe> getRecipes()
	{
		return MetalPressRecipe.recipeList.values();
	}
	@Override
	protected void addSlots(MetalPressRecipe recipe, Layout layout)
	{
		layout.frame(layout.input(recipe.getItemInputs().get(0), 1, 13));
		layout.frame(layout.input(recipe.mold.oreID!=-1?OreDictionary.getOres(OreDictionary.getOreName(recipe.mold.oreID)): recipe.mold.stack, 57, 1));
		layout.frame(layout.output(recipe.output, 83, 13));
	}
	@Override
	protected void draw(MetalPressRecipe recipe)
	{
		drawMachine(IEMultiblocks.METAL_PRESS, 15, 0, 3);
	}
}
