package blusunrize.immersiveengineering.common.gui;

import blusunrize.immersiveengineering.api.tool.IUpgradeableTool;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;
import blusunrize.immersiveengineering.common.items.ItemMaintenanceKit;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Like the workbench, but only for tools, and each use wears off the kit that the player holds */
public class ContainerMaintenanceKit extends Container implements IESlot.ToolContainer
{
	private static final int DYNAMIC_SLOTS = 36;
	private static final int HIDDEN = -2000;

	private final InventoryPlayer player;
	private final int held;
	private final InventoryBasic inventory = new InventoryBasic("maintenanceKit", false, 1);
	private boolean wasUsed = false;

	public ContainerMaintenanceKit(InventoryPlayer player)
	{
		this.player = player;
		this.held = player.currentItem;
		rebindSlots();
	}

	public ItemStack getTool()
	{
		return inventory.getStackInSlot(0);
	}
	public int getOwnSlots()
	{
		return DYNAMIC_SLOTS;
	}
	@Override
	public void rebindSlots()
	{
		inventorySlots.clear();
		inventoryItemStacks.clear();
		addSlotToContainer(new IESlot.Maintenance(this, inventory, 0, 28, 10));
		ItemStack stack = getTool();
		if(stack!=null&&stack.getItem() instanceof IUpgradeableTool)
		{
			wasUsed = true;
			IUpgradeableTool tool = (IUpgradeableTool)stack.getItem();
			InventoryStorageItem contents = new InventoryStorageItem(this, stack);
			contents.stackList = tool.getContainedItems(stack);
			Slot[] slots = tool.getWorkbenchSlots(this, stack, contents);
			if(slots!=null)
				for(Slot slot : slots)
					addSlotToContainer(slot);
		}
		while(inventorySlots.size() < DYNAMIC_SLOTS)
			addSlotToContainer(new IESlot.AlwaysEmpty(this, HIDDEN, HIDDEN));
		for(int i = 0; i < 27; i++)
			addSlotToContainer(new Slot(player, i+9, 8+i%9*18, 85+i/9*18));
		for(int i = 0; i < 9; i++)
			addSlotToContainer(new Slot(player, i, 8+i*18, 143));
	}

	private ItemStack getHeld()
	{
		ItemStack stack = player.getStackInSlot(held);
		return stack!=null&&stack.getItem() instanceof ItemMaintenanceKit?stack: null;
	}
	@Override
	public boolean canInteractWith(EntityPlayer player)
	{
		return player.inventory.currentItem==held&&getHeld()!=null;
	}
	@Override
	public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player)
	{
		if(slot==DYNAMIC_SLOTS+27+held||mode==2&&button==held||getHeld()==null)
			return null;
		return super.slotClick(slot, button, mode, player);
	}
	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		Slot slot = (Slot)inventorySlots.get(index);
		if(slot==null||!slot.getHasStack()||!slot.canTakeStack(player))
			return null;
		ItemStack stack = slot.getStack();
		ItemStack before = stack.copy();
		if(index < DYNAMIC_SLOTS)
		{
			if(!mergeItemStack(stack, DYNAMIC_SLOTS, inventorySlots.size(), true))
				return null;
		}
		else if(!moveIn(stack))
			return null;
		if(stack.stackSize==0)
			slot.putStack(null);
		else
			slot.onSlotChanged();
		slot.onPickupFromSlot(player, index < DYNAMIC_SLOTS?before: stack);
		return before;
	}
	/** Puts items into the first slots that take them, one kind after the other because the slots change with the tool */
	private boolean moveIn(ItemStack stack)
	{
		boolean moved = false;
		for(int i = 0; i < DYNAMIC_SLOTS&&stack.stackSize > 0; i++)
		{
			Slot slot = (Slot)inventorySlots.get(i);
			ItemStack here = slot.getStack();
			if(here!=null&&!ItemPort.areSame(here, stack)||!slot.isItemValid(stack))
				continue;
			int amount = Math.min(stack.stackSize, Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize())-(here==null?0: here.stackSize));
			if(amount <= 0)
				continue;
			ItemStack now = stack.splitStack(amount);
			if(here!=null)
				now.stackSize += here.stackSize;
			slot.putStack(now);
			moved = true;
			if(i==0)
				break;
		}
		return moved;
	}

	/** Is called on the server when the player changes a setting */
	public void applyConfig(NBTTagCompound message)
	{
		TileEntityModWorkbench.applyConfig(getTool(), message);
	}
	@Override
	public void onContainerClosed(EntityPlayer player)
	{
		super.onContainerClosed(player);
		if(player.worldObj.isRemote)
			return;
		ItemStack kit = getHeld();
		if(wasUsed&&kit!=null)
		{
			kit.damageItem(1, player);
			if(kit.stackSize <= 0)
				this.player.setInventorySlotContents(held, null);
		}
		ItemStack tool = inventory.getStackInSlotOnClosing(0);
		if(tool!=null&&!this.player.addItemStackToInventory(tool))
			player.dropPlayerItemWithRandomChoice(tool, false);
	}
}
