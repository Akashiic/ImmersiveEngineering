package blusunrize.lib.manual;

import blusunrize.lib.manual.gui.ManualButton;
import blusunrize.lib.manual.gui.ManualScreen;
import net.minecraft.item.ItemStack;

import java.util.List;

/** Something other than text on a page */
public abstract class SpecialManualElement
{
	/** @return how many pixels of the height of the page it takes */
	public abstract int getPixelsTaken();

	/** Here x and y are on the screen */
	public abstract void onOpened(ManualScreen gui, int x, int y, List<ManualButton> buttons);

	/** Here all positions are relative to the page */
	public abstract void render(ManualScreen gui, int x, int y, int mouseX, int mouseY);

	/** Here the positions are those in the window of the manual */
	public abstract void mouseDragged(int x, int y, int clickX, int clickY, int mouseX, int mouseY, int lastX, int lastY, int mouseButton);

	public abstract boolean listForSearch(String searchTag);

	public abstract void recalculateCraftingRecipes();

	/** @return the items that a tooltip elsewhere may point here for */
	public ItemStack[] getProvidedRecipes()
	{
		return new ItemStack[0];
	}

	/** @return the stack under the mouse or null */
	public ItemStack getHighlightedStack()
	{
		return null;
	}

	/** @return whether it is above the text and not below it */
	public boolean isAbove()
	{
		return true;
	}
}
