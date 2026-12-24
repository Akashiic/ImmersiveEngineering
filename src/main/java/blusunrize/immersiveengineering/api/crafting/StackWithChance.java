package blusunrize.immersiveengineering.api.crafting;

import net.minecraft.item.ItemStack;

public class StackWithChance
{
	public final ItemStack stack;
	public final float chance;

	public StackWithChance(ItemStack stack, float chance)
	{
		this.stack = stack;
		this.chance = chance;
	}
}
