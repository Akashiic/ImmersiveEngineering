package blusunrize.immersiveengineering.client.nei;

import java.util.ArrayList;
import java.util.List;

import codechicken.lib.gui.GuiDraw;
import net.minecraft.client.gui.Gui;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.util.Lib;

public class NEIArcFurnaceHandler extends NEIMachineHandler<ArcFurnaceRecipe>
{
	private final boolean recycling;

	public NEIArcFurnaceHandler()
	{
		this("ieArcFurnace", false);
	}
	private NEIArcFurnaceHandler(String identifier, boolean recycling)
	{
		super("block.immersiveengineering.arc_furnace", identifier, 148, 54);
		this.recycling = recycling;
	}
	/** What is made from old tools and armor */
	public static class Recycling extends NEIArcFurnaceHandler
	{
		public Recycling()
		{
			super("ieArcRecycling", true);
		}
		@Override
		public String getRecipeName()
		{
			return super.getRecipeName()+StatCollector.translateToLocal("desc.immersiveengineering.jei.category.recycling");
		}
	}

	@Override
	protected Iterable<ArcFurnaceRecipe> getRecipes()
	{
		List<ArcFurnaceRecipe> recipes = new ArrayList<ArcFurnaceRecipe>();
		for(ArcFurnaceRecipe recipe : ArcFurnaceRecipe.recipeList)
			if(ArcFurnaceRecipe.RECYCLING.equals(recipe.specialRecipeType)==recycling)
				recipes.add(recipe);
		return recipes;
	}
	private static int getX(ArcFurnaceRecipe recipe)
	{
		return (148-86-(recipe.getItemOutputs().size()>1?18: 0)-(recipe.secondaryOutputs.isEmpty()?0: 40))/2;
	}
	private static int getSecondaryX(ArcFurnaceRecipe recipe)
	{
		return getX(recipe)+(recipe.getItemOutputs().size()>1?106: 88);
	}
	@Override
	protected void addSlots(ArcFurnaceRecipe recipe, Layout layout)
	{
		int x = getX(recipe);
		layout.input(recipe.input, x+9, 1);
		List<IngredientStack> additives = recipe.getAdditives();
		for(int i=0; i<additives.size(); i++)
			layout.input(additives.get(i), x+1+i%2*18, 19+i/2*18);
		List<ItemStack> outputs = recipe.getItemOutputs();
		for(int i=0; i<outputs.size(); i++)
			layout.frame(layout.output(outputs.get(i), x+69+i%2*18, 1+i/2*18));
		for(int i=0; i<recipe.secondaryOutputs.size(); i++)
			layout.frame(layout.output(recipe.secondaryOutputs.get(i), getSecondaryX(recipe)+1, 1+i*18));
		if(recipe.slag!=null)
			layout.output(recipe.slag, x+69, 37);
	}
	@Override
	protected void draw(ArcFurnaceRecipe recipe)
	{
		int x = getX(recipe);
		ClientUtils.drawSlot(x+9, 1, 16, 16);
		for(int i=0; i<4; i++)
			ClientUtils.drawSlot(x+1+i%2*18, 19+i/2*18, 16, 16);
		ClientUtils.drawSlot(x+69, 37, 16, 16);
		for(int i=0; i<recipe.secondaryOutputs.size(); i++)
			drawText(formatChance(recipe.secondaryChances.get(i)), getSecondaryX(recipe)+20, 6+i*18);
		GL11.glEnable(GL11.GL_BLEND);
		GuiDraw.changeTexture("immersiveengineering:textures/gui/jei_elements.png");
		Gui.func_146110_a(x+40, 10, 19, 4, 24, 18, 128, 128);
	}
	@Override
	protected void addTooltip(ArcFurnaceRecipe recipe, int mouseX, int mouseY, List<String> tooltip)
	{
		int x = getX(recipe);
		if(mouseX<x+40||mouseX>x+64||mouseY<8||mouseY>26)
			return;
		tooltip.add(StatCollector.translateToLocalFormatted("desc.immersiveengineering.info.ift", formatNumber(recipe.getTotalProcessEnergy()/(double)recipe.getTotalProcessTime())));
		tooltip.add(getSeconds(recipe.getTotalProcessTime()));
	}
}
