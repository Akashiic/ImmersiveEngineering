package blusunrize.immersiveengineering.common.entities;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

/** Is repaired instead of fed */
public class EntityRobotWolf extends EntityWolf
{
	private static final int HEALTH = 50;

	public EntityRobotWolf(World world)
	{
		super(world);
	}

	public void setOwner(EntityPlayer player)
	{
		setTamed(true);
		func_152115_b(player.getUniqueID().toString());
		aiSit.setSitting(true);
		setSitting(true);
		setHealth(HEALTH);
	}
	@Override
	public String getCommandSenderName()
	{
		return hasCustomNameTag()?getCustomNameTag(): new ItemStack(IEContent.itemRobotWolf).getDisplayName();
	}
	@Override
	protected void applyEntityAttributes()
	{
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(HEALTH);
	}
	@Override
	public void setTamed(boolean tamed)
	{
		super.setTamed(tamed);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(HEALTH);
	}
	@Override
	public boolean attackEntityAsMob(Entity target)
	{
		return target.attackEntityFrom(DamageSource.causeMobDamage(this), 6);
	}

	@Override
	public boolean isBreedingItem(ItemStack stack)
	{
		return false;
	}
	@Override
	public EntityWolf createChild(EntityAgeable other)
	{
		return null;
	}
	@Override
	protected Item getDropItem()
	{
		return null;
	}
	@Override
	public ItemStack getPickedResult(MovingObjectPosition target)
	{
		return new ItemStack(IEContent.itemRobotWolf);
	}
	@Override
	public boolean interact(EntityPlayer player)
	{
		ItemStack held = player.getCurrentEquippedItem();
		if(held!=null&&(held.getItem() instanceof ItemFood&&((ItemFood)held.getItem()).isWolfsFavoriteMeat()||held.getItem() instanceof ItemMonsterPlacer))
			return true;
		//There is only one hand, so the plate just has to be carried
		int plate = getHealth() < getMaxHealth()&&Utils.isHammer(held)?findPlate(player): -1;
		if(plate < 0)
			return super.interact(player);
		if(!worldObj.isRemote)
		{
			heal(16);
			held.damageItem(1, player);
			if(held.stackSize <= 0)
				player.destroyCurrentEquippedItem();
			if(!player.capabilities.isCreativeMode)
				player.inventory.decrStackSize(plate, 1);
			worldObj.playSoundAtEntity(player, "random.anvil_use", 1, 1);
		}
		return true;
	}
	private static int findPlate(EntityPlayer player)
	{
		for(int i = 0; i < player.inventory.mainInventory.length; i++)
		{
			ItemStack stack = player.inventory.mainInventory[i];
			if(stack!=null)
				for(int id : OreDictionary.getOreIDs(stack))
					if(OreDictionary.getOreName(id).startsWith("plate"))
						return i;
		}
		return -1;
	}
}
