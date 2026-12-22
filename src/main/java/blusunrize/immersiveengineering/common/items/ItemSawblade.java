package blusunrize.immersiveengineering.common.items;

import net.minecraft.item.ItemStack;

/** What turns in the sawmill and in the buzzsaw */
public class ItemSawblade extends ItemIEBase
{
	private final float speed;
	private final float damage;

	public ItemSawblade(String name, int durability, float speed, float damage)
	{
		super(name, 1);
		this.speed = speed;
		this.damage = damage;
		this.setMaxDamage(durability);
		this.setNoRepair();
	}

	public float getSpeed()
	{
		return speed;
	}
	public float getDamage()
	{
		return damage;
	}
	@Override
	public int getItemEnchantability(ItemStack stack)
	{
		return 0;
	}
	@Override
	public boolean isBookEnchantable(ItemStack stack, ItemStack book)
	{
		return false;
	}
}
