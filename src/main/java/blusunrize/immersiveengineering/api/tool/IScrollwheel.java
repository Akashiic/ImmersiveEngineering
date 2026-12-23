package blusunrize.immersiveengineering.api.tool;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** A held item that does something when the player sneaks and turns the mouse wheel */
public interface IScrollwheel
{
	/** Is only called on the server */
	void onScrollwheel(ItemStack stack, EntityPlayer player, boolean forward);
}
