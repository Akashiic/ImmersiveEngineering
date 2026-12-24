package blusunrize.lib.manual;

import net.minecraft.item.ItemStack;

import java.util.Collections;
import java.util.List;

/** An item on a page, or several that take turns */
public final class PositionedItemStack
{
	public final List<ItemStack> displayList;
	public final int x;
	public final int y;
	/** Shown in place of the stack size unless it is null */
	public final String amount;

	public PositionedItemStack(List<ItemStack> displayList, int x, int y, String amount)
	{
		this.displayList = displayList;
		this.x = x;
		this.y = y;
		this.amount = amount;
	}
	public PositionedItemStack(List<ItemStack> displayList, int x, int y)
	{
		this(displayList, x, y, null);
	}
	public PositionedItemStack(ItemStack stack, int x, int y)
	{
		this(stack, x, y, null);
	}
	public PositionedItemStack(ItemStack stack, int x, int y, String amount)
	{
		this(stack==null?Collections.<ItemStack>emptyList(): Collections.singletonList(stack), x, y, amount);
	}

	PositionedItemStack movedDown(int offset)
	{
		return new PositionedItemStack(displayList, x, y+offset, amount);
	}

	/** @return null if there is none */
	public ItemStack getStackAtCurrentTime()
	{
		if(displayList.isEmpty())
			return null;
		return displayList.get((int)(System.currentTimeMillis()/1000%displayList.size()));
	}
}
