package blusunrize.lib.manual;

import blusunrize.lib.manual.gui.ManualButton;
import blusunrize.lib.manual.gui.ManualScreen;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public abstract class SpecialManualElements extends SpecialManualElement
{
	protected final ManualInstance manual;
	protected final List<ItemStack> providedItems = new ArrayList<ItemStack>();
	protected ItemStack highlighted;

	public SpecialManualElements(ManualInstance manual)
	{
		this.manual = manual;
	}

	@Override
	public void onOpened(ManualScreen gui, int x, int y, List<ManualButton> pageButtons)
	{
		highlighted = null;
	}

	@Override
	public void mouseDragged(int x, int y, int clickX, int clickY, int mouseX, int mouseY, int lastX, int lastY, int mouseButton)
	{
	}

	@Override
	public boolean listForSearch(String searchTag)
	{
		return false;
	}

	@Override
	public void recalculateCraftingRecipes()
	{
	}

	/** Draws the stack and highlights it if the mouse is over it */
	protected void renderStack(PositionedItemStack stack, int x, int y, int mouseX, int mouseY)
	{
		ItemStack shown = stack.getStackAtCurrentTime();
		if(shown==null)
			return;
		x += stack.x;
		y += stack.y;
		ManualUtils.renderItemStack(shown, x, y, true, stack.amount);
		if(mouseX>=x&&mouseX<x+16&&mouseY>=y&&mouseY<y+16)
			highlighted = shown;
	}
	protected void renderHighlightedTooltip(ManualScreen gui)
	{
		if(highlighted!=null)
			gui.showTooltip(highlighted);
	}

	public void addProvidedItem(ItemStack stack)
	{
		if(stack!=null)
			providedItems.add(stack);
	}

	@Override
	public ItemStack[] getProvidedRecipes()
	{
		return providedItems.toArray(new ItemStack[0]);
	}
	@Override
	public ItemStack getHighlightedStack()
	{
		return highlighted;
	}
}
