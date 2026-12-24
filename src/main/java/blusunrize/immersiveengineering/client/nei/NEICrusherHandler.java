package blusunrize.immersiveengineering.client.nei;

import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.api.crafting.CrusherRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;

public class NEICrusherHandler extends NEIMachineHandler<CrusherRecipe>
{
	public NEICrusherHandler()
	{
		super("block.immersiveengineering.crusher", "ieCrusher", 140, 54);
	}
	@Override
	protected Iterable<CrusherRecipe> getRecipes()
	{
		return CrusherRecipe.recipeList;
	}
	private static List<Integer> getSecondary(CrusherRecipe recipe)
	{
		List<Integer> valid = new ArrayList<Integer>();
		if(recipe.secondaryOutput!=null)
			for(int i=0; i<recipe.secondaryOutput.length; i++)
				if(recipe.secondaryOutput[i]!=null&&recipe.secondaryChance[i]>0)
					valid.add(i);
		return valid;
	}
	private static int getTop(int secondary)
	{
		return secondary==0?18: secondary<2?9: 0;
	}
	@Override
	protected void addSlots(CrusherRecipe recipe, Layout layout)
	{
		List<Integer> secondary = getSecondary(recipe);
		int y = 1+getTop(secondary.size());
		layout.frame(layout.input(recipe.input, 2, 20));
		layout.frame(layout.output(recipe.output, 78, y));
		for(int i=0; i<secondary.size(); i++)
			layout.frame(layout.output(recipe.secondaryOutput[secondary.get(i)], 78+i/2*44, y+18+i%2*18));
	}
	@Override
	protected void draw(CrusherRecipe recipe)
	{
		List<Integer> secondary = getSecondary(recipe);
		for(int i=0; i<secondary.size(); i++)
			drawText(formatChance(recipe.secondaryChance[secondary.get(i)]), 98+i/2*44, getTop(secondary.size())+24+i%2*18);
		drawMachine(IEMultiblocks.CRUSHER, 24, 0, 3);
	}
}
