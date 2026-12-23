package blusunrize.immersiveengineering.common.items;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;

/** An item that says itself which enchantments it takes. See the mixin for Enchantment */
public interface IEnchantFilter
{
	boolean canEnchant(ItemStack stack, Enchantment enchantment);
}
