package blusunrize.immersiveengineering.client.nei;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.api.crafting.ClocheFertilizer;
import blusunrize.immersiveengineering.api.crafting.ClocheRecipe;
import blusunrize.immersiveengineering.api.crafting.StackWithChance;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;

public class NEIClocheHandler extends NEIMachineHandler<ClocheRecipe>
{
	public NEIClocheHandler()
	{
		super("block.immersiveengineering.cloche", "ieCloche", 166, 77);
	}
	@Override
	protected Iterable<ClocheRecipe> getRecipes()
	{
		List<ClocheRecipe> shown = new ArrayList<ClocheRecipe>();
		for(ClocheRecipe recipe : ClocheRecipe.recipeList)
			shown.addAll(recipe.getShownRecipes());
		return shown;
	}
	@Override
	protected void addSlots(ClocheRecipe recipe, Layout layout)
	{
		layout.input(recipe.seed, 57, 34);
		layout.input(recipe.soil, 57, 54);
		int i = 0;
		for(StackWithChance output : recipe.outputs)
			layout.output(output.stack, 111+i%2*18, 34+i++/2*18);
		layout.inputTank(new FluidStack(recipe.fluid, 4000), 4000, 3, 8, 16, 47);
		List<ItemStack> fertilizers = new ArrayList<ItemStack>();
		for(ClocheFertilizer fertilizer : ClocheFertilizer.recipeList)
			fertilizers.addAll(fertilizer.input.getSizedStackList());
		layout.input(fertilizers, 3, 59);
	}
	@Override
	protected void drawPicture()
	{
		drawPicture("cloche", 5, 0);
	}
	@Override
	protected void draw(ClocheRecipe recipe)
	{
		bindGui("cloche");
		drawTexturedModalRect(96, 35, 181, 1, 13*(cycleticks%200)/200, 13);
		int i = 0;
		for(StackWithChance output : recipe.outputs)
		{
			if(output.chance<1)
				drawText(formatChance(output.chance), 111+i%2*18, 24+i/2*46);
			i++;
		}
	}
	@Override
	public int recipiesPerPage()
	{
		return 1;
	}

	public static class Fertilizer extends NEIMachineHandler<ClocheFertilizer>
	{
		public Fertilizer()
		{
			super("desc.immersiveengineering.jei.category.fertilizer", "ieClocheFertilizer", 150, 50);
		}
		@Override
		protected Iterable<ClocheFertilizer> getRecipes()
		{
			return ClocheFertilizer.recipeList;
		}
		@Override
		protected void addSlots(ClocheFertilizer recipe, Layout layout)
		{
			layout.frame(layout.input(recipe.input, 33, 13));
		}
		@Override
		protected void draw(ClocheFertilizer recipe)
		{
			drawText(net.minecraft.util.StatCollector.translateToLocalFormatted("desc.immersiveengineering.jei.cloche_modifier", formatNumber(recipe.growthModifier)), 53, 17);
		}
	}
}
