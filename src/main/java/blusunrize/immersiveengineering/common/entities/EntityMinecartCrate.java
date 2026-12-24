package blusunrize.immersiveengineering.common.entities;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWoodenCrate;
import blusunrize.immersiveengineering.common.util.Lib;

public class EntityMinecartCrate extends EntityIEMinecart<TileEntityWoodenCrate> implements IInventory
{
	public EntityMinecartCrate(World world)
	{
		super(world);
	}
	@Override
	protected TileEntityWoodenCrate createContents()
	{
		return new TileEntityWoodenCrate();
	}
	@Override
	protected int getItemMeta()
	{
		return 0;
	}
	@Override
	public Block func_145817_o()
	{
		return IEContent.blockCrate;
	}
	@Override
	protected void writeToItem(ItemStack stack)
	{
		getContents().writeContents(stack);
	}
	@Override
	public void readFromItem(ItemStack stack)
	{
		getContents().readContents(stack);
	}
	@Override
	public boolean interactFirst(EntityPlayer player)
	{
		if(super.interactFirst(player))
			return true;
		if(!worldObj.isRemote)
			player.openGui(ImmersiveEngineering.instance, Lib.GUIID_CartCrate, worldObj, getEntityId(), 0, 0);
		return true;
	}

	@Override
	public int getSizeInventory()
	{
		return getContents().getSizeInventory();
	}
	@Override
	public ItemStack getStackInSlot(int slot)
	{
		return getContents().getStackInSlot(slot);
	}
	@Override
	public ItemStack decrStackSize(int slot, int amount)
	{
		return getContents().decrStackSize(slot, amount);
	}
	@Override
	public ItemStack getStackInSlotOnClosing(int slot)
	{
		return getContents().getStackInSlotOnClosing(slot);
	}
	@Override
	public void setInventorySlotContents(int slot, ItemStack stack)
	{
		getContents().setInventorySlotContents(slot, stack);
	}
	@Override
	public String getInventoryName()
	{
		return getCommandSenderName();
	}
	@Override
	public int getInventoryStackLimit()
	{
		return getContents().getInventoryStackLimit();
	}
	@Override
	public void markDirty()
	{
	}
	@Override
	public boolean isUseableByPlayer(EntityPlayer player)
	{
		return !isDead && getDistanceSqToEntity(player)<64;
	}
	@Override
	public void openInventory()
	{
	}
	@Override
	public void closeInventory()
	{
	}
	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack)
	{
		return getContents().isItemValidForSlot(slot, stack);
	}

	/** Explosions do nothing to it */
	public static class Reinforced extends EntityMinecartCrate
	{
		public Reinforced(World world)
		{
			super(world);
		}
		@Override
		protected int getItemMeta()
		{
			return 1;
		}
		@Override
		public Block func_145817_o()
		{
			return IEContent.blockReinforcedCrate;
		}
		@Override
		public boolean attackEntityFrom(DamageSource source, float amount)
		{
			return !source.isExplosion() && super.attackEntityFrom(source, amount);
		}
	}
}
