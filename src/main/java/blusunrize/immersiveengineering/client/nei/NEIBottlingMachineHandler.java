package blusunrize.immersiveengineering.client.nei;

import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;

public class NEIBottlingMachineHandler extends NEIMachineHandler<BottlingMachineRecipe>
{
	public NEIBottlingMachineHandler()
	{
		super("block.immersiveengineering.bottling_machine", "ieBottlingMachine", 120, 56);
	}
	@Override
	protected Iterable<BottlingMachineRecipe> getRecipes()
	{
		return BottlingMachineRecipe.recipeList;
	}
	@Override
	protected void addSlots(BottlingMachineRecipe recipe, Layout layout)
	{
		int y = 29-Math.min(recipe.inputs.size(), 3)*9;
		for(int i=0; i<recipe.inputs.size(); i++)
			layout.frame(layout.input(recipe.inputs.get(i), 1, y+i*18));
		y = 29-Math.min(recipe.outputs.size(), 3)*9;
		for(int i=0; i<recipe.outputs.size(); i++)
			layout.frame(layout.output(recipe.outputs.get(i), 101, y+i*18));
		layout.inputTank(recipe.fluidInput, Math.max(1000, recipe.fluidInput.amount), 24, 2, 16, 52);
	}
	@Override
	protected void drawPicture()
	{
		ClientUtils.drawSlot(24, 2, 16, 52);
	}
	@Override
	protected void draw(BottlingMachineRecipe recipe)
	{
		drawMachine(IEMultiblocks.BOTTLING_MACHINE, 42, 0, 3);
	}
}
