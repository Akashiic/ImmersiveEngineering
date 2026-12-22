package blusunrize.immersiveengineering.common.blocks.devices;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;

/** A device with slots that everything can reach */
public abstract class TileEntityInventoryDevice extends TileEntityDevice implements ISidedInventory
{
	public final SlotInventory inventory;
	private final int[] slots;

	protected TileEntityInventoryDevice(int size)
	{
		inventory = new SlotInventory(this, this::getInventoryName, size);
		slots = new int[size];
		for(int i=0; i<size; i++)
			slots[i] = i;
	}

	/** Called on the server after something in the slots may have changed */
	protected void onInventoryChanged()
	{
	}
	@Override
	public void markDirty()
	{
		super.markDirty();
		if(worldObj!=null && !worldObj.isRemote)
			onInventoryChanged();
	}

	@Override
	public String getInventoryName()
	{
		return getBlockType().getUnlocalizedName()+".name";
	}
	@Override
	public boolean hasCustomInventoryName()
	{
		return false;
	}
	@Override
	public int getSizeInventory()
	{
		return inventory.getSizeInventory();
	}
	@Override
	public ItemStack getStackInSlot(int slot)
	{
		return inventory.getStackInSlot(slot);
	}
	@Override
	public ItemStack decrStackSize(int slot, int amount)
	{
		return inventory.decrStackSize(slot, amount);
	}
	@Override
	public ItemStack getStackInSlotOnClosing(int slot)
	{
		return inventory.getStackInSlotOnClosing(slot);
	}
	@Override
	public void setInventorySlotContents(int slot, ItemStack stack)
	{
		inventory.setInventorySlotContents(slot, stack);
	}
	@Override
	public int getInventoryStackLimit()
	{
		return inventory.getInventoryStackLimit();
	}
	@Override
	public boolean isUseableByPlayer(EntityPlayer player)
	{
		return canBeUsedBy(player);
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
		return inventory.isItemValidForSlot(slot, stack);
	}
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		return slots;
	}
	@Override
	public boolean canInsertItem(int slot, ItemStack stack, int side)
	{
		return isItemValidForSlot(slot, stack);
	}
	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side)
	{
		return true;
	}

	@Override
	public void onBroken()
	{
		dropInventory();
	}
	protected void dropInventory()
	{
		for(int i=0; i<inventory.stacks.length; i++)
		{
			dropItem(inventory.stacks[i]);
			inventory.stacks[i] = null;
		}
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		inventory.load(nbt.getTagList("inventory", 10));
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setTag("inventory", inventory.save());
	}
}
