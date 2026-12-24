package blusunrize.immersiveengineering.common.util;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Things that are worn on their own, or crafted onto a piece of armour */
public enum AttachedItems
{
	EARMUFFS("containedEarmuffs", 0),
	POWERPACK("containedPowerpack", 1);

	private final String key;
	/** What {@link ItemArmor} calls the piece that it goes onto */
	public final int armorType;

	AttachedItems(String key, int armorType)
	{
		this.key = key;
		this.armorType = armorType;
	}

	public boolean canAttachTo(ItemStack armour)
	{
		return armour!=null&&armour.getItem() instanceof ItemArmor&&((ItemArmor)armour.getItem()).armorType==armorType;
	}
	public boolean isAttachedTo(ItemStack armour)
	{
		return armour!=null&&armour.hasTagCompound()&&armour.getTagCompound().hasKey(key);
	}
	/** @return a copy of what is attached to the armour, or null */
	public ItemStack get(ItemStack armour)
	{
		return isAttachedTo(armour)?ItemStack.loadItemStackFromNBT(armour.getTagCompound().getCompoundTag(key)): null;
	}
	public void set(ItemStack armour, ItemStack attached)
	{
		if(attached==null)
			ItemNBTHelper.remove(armour, key);
		else
			ItemNBTHelper.setTagCompound(armour, key, attached.writeToNBT(new NBTTagCompound()));
	}

	public ItemStack getArmour(EntityLivingBase entity)
	{
		return entity.getEquipmentInSlot(4-armorType);
	}
	/** @return the item that someone wears in either way, or null. Changes to it have to be given to {@link #update}. */
	public ItemStack getWorn(EntityLivingBase entity, Item item)
	{
		ItemStack armour = getArmour(entity);
		return armour!=null&&armour.getItem()==item?armour: get(armour);
	}
	/** Saves changes to what {@link #getWorn} gave */
	public void update(EntityLivingBase entity, ItemStack worn)
	{
		ItemStack armour = getArmour(entity);
		if(armour!=worn&&isAttachedTo(armour))
			set(armour, worn);
	}
}
