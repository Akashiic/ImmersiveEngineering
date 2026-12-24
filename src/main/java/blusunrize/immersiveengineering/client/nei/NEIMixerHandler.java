package blusunrize.immersiveengineering.client.nei;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.StatCollector;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.IEContent;

public class NEIMixerHandler extends NEIMachineHandler<MixerRecipe>
{
	/** Potions have so many recipes that they get pages of their own */
	private final boolean potions;

	private NEIMixerHandler(boolean potions)
	{
		super("block.immersiveengineering.mixer", potions?"ieMixerPotions": "ieMixer", 155, 60);
		this.potions = potions;
	}
	public NEIMixerHandler()
	{
		this(false);
	}
	public static class Potions extends NEIMixerHandler
	{
		public Potions()
		{
			super(true);
		}
		@Override
		public String getRecipeName()
		{
			return super.getRecipeName()+StatCollector.translateToLocal("desc.immersiveengineering.jei.category.potions");
		}
	}

	@Override
	protected Iterable<MixerRecipe> getRecipes()
	{
		List<MixerRecipe> recipes = new ArrayList<MixerRecipe>();
		for(MixerRecipe recipe : MixerRecipe.recipeList)
			if(recipe!=null&&(recipe.fluidOutput.getFluid()==IEContent.fluidPotion)==potions)
				recipes.add(recipe);
		return recipes;
	}
	@Override
	protected void addSlots(MixerRecipe recipe, Layout layout)
	{
		int capacity = Math.max(2000, Math.max(recipe.fluidInput.amount, recipe.fluidOutput.amount));
		layout.inputTank(recipe.fluidInput, capacity, 48, 3, 58, 47);
		layout.outputTank(recipe.fluidOutput, capacity, 139, 3, 16, 47);
		for(int i=0; i<recipe.itemInputs.length; i++)
			layout.frame(layout.input(recipe.itemInputs[i], 1+i%2*18, 1+i/2*18));
	}
	@Override
	protected void drawPicture()
	{
		bindGui("mixer");
		drawTexturedModalRect(40, 0, 68, 8, 74, 60);
		drawTexturedModalRect(117, 19, 178, 17, 18, 13);
		ClientUtils.drawSlot(139, 18, 16, 47);
	}
	@Override
	protected void drawTankOverlay(int x, int y)
	{
		if(x<100)
			return;
		bindGui("mixer");
		drawTexturedModalRect(x-2, y-2, 177, 31, 20, 51);
	}
}
