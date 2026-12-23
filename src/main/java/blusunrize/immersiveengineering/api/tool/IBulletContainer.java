package blusunrize.immersiveengineering.api.tool;

import net.minecraft.item.ItemStack;

/** A held item with chambers for cartridges, which are shown on the HUD and opened in the revolver's GUI */
public interface IBulletContainer
{
	int getBulletCount(ItemStack container);

	ItemStack[] getBullets(ItemStack container);
}
