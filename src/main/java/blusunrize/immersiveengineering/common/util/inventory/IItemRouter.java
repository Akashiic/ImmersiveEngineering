package blusunrize.immersiveengineering.common.util.inventory;

import net.minecraft.item.ItemStack;

/** Has no items of its own but hands on what comes in at a side, and gets what is asked for from the inventories beside it */
public interface IItemRouter
{
	/** @return what could not go anywhere, or null */
	ItemStack routeItem(int side, ItemStack stack, boolean simulate);
	/** @return what the side can have, or null */
	ItemStack pullItem(int side, int amount, boolean simulate);
}
