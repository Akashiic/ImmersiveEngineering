package blusunrize.lib.manual;

import blusunrize.lib.manual.gui.GuiButtonManualNavigation;
import blusunrize.lib.manual.gui.ManualButton;
import blusunrize.lib.manual.gui.ManualScreen;
import net.minecraft.client.gui.Gui;
import net.minecraft.item.crafting.IRecipe;

import java.util.ArrayList;
import java.util.List;

/** Rows with crafting recipes. Several recipes in one row have arrows */
public class ManualElementCrafting extends SpecialManualElements
{
	private final Row[] rows;

	public ManualElementCrafting(ManualInstance manual, ManualRecipeRef[][] recipeRows)
	{
		super(manual);
		rows = new Row[recipeRows.length];
		for(int i = 0; i<rows.length; i++)
			rows[i] = new Row(recipeRows[i]);
		recalculateCraftingRecipes();
	}

	@Override
	public void recalculateCraftingRecipes()
	{
		providedItems.clear();
		for(Row row : rows)
		{
			row.layouts.clear();
			row.height = 0;
			row.shown = 0;
			for(ManualRecipeRef recipe : row.recipes)
				if(recipe.isLayout())
					row.add(recipe.getLayout());
				else
					for(IRecipe r : manual.getCraftingRecipes(recipe))
					{
						PositionedItemStack[] layout = getLayout(r);
						if(layout!=null)
						{
							row.add(layout);
							addProvidedItem(r.getRecipeOutput());
						}
					}
			row.centre();
		}
	}

	private PositionedItemStack[] getLayout(IRecipe recipe)
	{
		RecipeGrid grid = RecipeGrid.of(recipe);
		if(grid==null)
			return null;
		int xBase = (120-(grid.width+2)*18)/2;
		PositionedItemStack[] ret = new PositionedItemStack[grid.inputs.size()+1];
		for(int i = 0; i<grid.inputs.size(); i++)
			ret[i] = new PositionedItemStack(grid.inputs.get(i), xBase+i%grid.width*18, i/grid.width*18);
		ret[ret.length-1] = new PositionedItemStack(recipe.getRecipeOutput(), xBase+grid.width*18+18, grid.height*9-8);
		return ret;
	}

	@Override
	public void onOpened(ManualScreen gui, int x, int y, List<ManualButton> pageButtons)
	{
		for(Row row : rows)
		{
			if(row.layouts.size()>1)
			{
				pageButtons.add(new GuiButtonManualNavigation(gui, x-2, y+row.height/2-5, 8, 10, 0, () -> row.turn(-1)));
				pageButtons.add(new GuiButtonManualNavigation(gui, x+122-16, y+row.height/2-5, 8, 10, 1, () -> row.turn(1)));
			}
			y += row.getPixelsTaken();
		}
		super.onOpened(gui, x, y-2, pageButtons);
	}

	@Override
	public void render(ManualScreen gui, int x, int y, int mouseX, int mouseY)
	{
		highlighted = null;
		for(Row row : rows)
			if(!row.layouts.isEmpty())
			{
				PositionedItemStack[] layout = row.layouts.get(row.shown);
				int maxX = 0;
				for(PositionedItemStack stack : layout)
				{
					maxX = Math.max(maxX, stack.x);
					Gui.drawRect(x+stack.x, y+stack.y, x+stack.x+16, y+stack.y+16, 0x33666666);
				}
				ManualUtils.drawTexturedRect(manual.texture, x+maxX-17, y+row.height/2-5, 16, 10, 0, 16/256f, 226/256f, 236/256f);
				for(PositionedItemStack stack : layout)
					renderStack(stack, x, y, mouseX, mouseY);
				y += row.getPixelsTaken();
			}
		renderHighlightedTooltip(gui);
	}

	@Override
	public boolean listForSearch(String searchTag)
	{
		for(Row row : rows)
			for(ManualRecipeRef recipe : row.recipes)
				if(recipe.isResult()&&ManualUtils.listStack(searchTag, recipe.getResult()))
					return true;
		return false;
	}

	@Override
	public int getPixelsTaken()
	{
		int height = 0;
		for(Row row : rows)
			height += row.getPixelsTaken();
		return height;
	}

	private static class Row
	{
		final ManualRecipeRef[] recipes;
		final List<PositionedItemStack[]> layouts = new ArrayList<PositionedItemStack[]>();
		int height;
		int shown;

		Row(ManualRecipeRef[] recipes)
		{
			this.recipes = recipes;
		}

		void add(PositionedItemStack[] layout)
		{
			if(layout.length==0)
				return;
			layouts.add(layout);
			height = Math.max(height, getHeight(layout));
		}
		void centre()
		{
			for(PositionedItemStack[] layout : layouts)
			{
				int offset = (height-getHeight(layout))/2;
				for(int i = 0; i<layout.length; i++)
					layout[i] = layout[i].movedDown(offset);
			}
		}
		private static int getHeight(PositionedItemStack[] layout)
		{
			int height = 0;
			for(PositionedItemStack stack : layout)
				height = Math.max(height, stack.y+18);
			return height;
		}

		void turn(int direction)
		{
			shown = (shown+direction+layouts.size())%layouts.size();
		}
		int getPixelsTaken()
		{
			return layouts.isEmpty()?0: height+8;
		}
	}
}
