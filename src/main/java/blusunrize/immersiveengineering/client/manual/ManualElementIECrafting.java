package blusunrize.immersiveengineering.client.manual;

import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.PositionedItemStack;
import blusunrize.lib.manual.SpecialManualElements;
import blusunrize.lib.manual.gui.GuiButtonManualNavigation;
import blusunrize.lib.manual.gui.ManualButton;
import blusunrize.lib.manual.gui.ManualScreen;
import net.minecraft.client.gui.Gui;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Recipes of machines, one at a time */
public abstract class ManualElementIECrafting extends SpecialManualElements
{
	private final List<PositionedItemStack[]> recipes = new ArrayList<PositionedItemStack[]>();
	/** The x and y of the arrow in each of them */
	private final List<int[]> arrows = new ArrayList<int[]>();
	private int recipePage;
	private int height;

	protected ManualElementIECrafting(ManualInstance manual)
	{
		super(manual);
	}

	@Override
	public final void recalculateCraftingRecipes()
	{
		recipes.clear();
		arrows.clear();
		providedItems.clear();
		recipePage = 0;
		height = 0;
		findRecipes();
	}
	/** Adds all recipes with {@link #addRecipe} */
	protected abstract void findRecipes();

	protected void addRecipe(List<PositionedItemStack> stacks, int arrowX, int arrowY, int height)
	{
		recipes.add(stacks.toArray(new PositionedItemStack[0]));
		arrows.add(new int[]{arrowX, arrowY});
		this.height = Math.max(this.height, height);
	}

	@Override
	public void onOpened(ManualScreen gui, int x, int y, List<ManualButton> pageButtons)
	{
		if(recipes.size()>1)
		{
			pageButtons.add(new GuiButtonManualNavigation(gui, x-2, y+height/2-3, 8, 10, 0, () -> recipePage = (recipePage+recipes.size()-1)%recipes.size()));
			pageButtons.add(new GuiButtonManualNavigation(gui, x+122-16, y+height/2-3, 8, 10, 1, () -> recipePage = (recipePage+1)%recipes.size()));
		}
		super.onOpened(gui, x, y+height+2, pageButtons);
	}

	@Override
	public void render(ManualScreen gui, int x, int y, int mouseX, int mouseY)
	{
		highlighted = null;
		if(recipePage<recipes.size())
		{
			for(PositionedItemStack stack : recipes.get(recipePage))
			{
				Gui.drawRect(x+stack.x, y+stack.y, x+stack.x+16, y+stack.y+16, 0x33666666);
				renderStack(stack, x, y, mouseX, mouseY);
			}
			int[] arrow = arrows.get(recipePage);
			ManualUtils.drawTexturedRect(manual.texture, x+arrow[0], y+arrow[1], 16, 10, 0/256f, 16/256f, 226/256f, 236/256f);
		}
		renderHighlightedTooltip(gui);
	}

	@Override
	public boolean listForSearch(String searchTag)
	{
		for(PositionedItemStack[] recipe : recipes)
			for(PositionedItemStack shown : recipe)
				for(ItemStack stack : shown.displayList)
					if(ManualUtils.listStack(searchTag, stack))
						return true;
		return false;
	}

	@Override
	public int getPixelsTaken()
	{
		int maxY = 0;
		for(PositionedItemStack[] recipe : recipes)
			for(PositionedItemStack stack : recipe)
				maxY = Math.max(maxY, stack.y);
		return maxY+18;
	}
}
