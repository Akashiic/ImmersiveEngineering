package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.util.network.MessageGuiState;

/** The GUI of a machine: its slots come first, then those of the player */
public class ContainerMachine<T extends TileEntityMachine> extends Container
{
	public final T machine;
	protected int ownSlots;
	private NBTTagCompound lastState;

	public ContainerMachine(T machine)
	{
		this.machine = machine;
	}
	/** To be called after all other slots were added */
	protected void addPlayerSlots(InventoryPlayer player, int x, int y)
	{
		ownSlots = inventorySlots.size();
		for(int i=0; i<27; i++)
			addSlotToContainer(new Slot(player, i+9, x+i%9*18, y+i/9*18));
		for(int i=0; i<9; i++)
			addSlotToContainer(new Slot(player, i, x+i*18, y+58));
	}

	@Override
	public boolean canInteractWith(EntityPlayer player)
	{
		return machine.canBeUsedBy(player);
	}

	private NBTTagCompound getState()
	{
		NBTTagCompound state = new NBTTagCompound();
		machine.writeGui(state);
		return state;
	}
	@Override
	public void addCraftingToCrafters(ICrafting crafter)
	{
		super.addCraftingToCrafters(crafter);
		send(crafter, getState());
	}
	@Override
	public void detectAndSendChanges()
	{
		super.detectAndSendChanges();
		NBTTagCompound state = getState();
		if(state.equals(lastState))
			return;
		lastState = state;
		for(Object crafter : crafters)
			send((ICrafting)crafter, state);
	}
	private void send(ICrafting crafter, NBTTagCompound state)
	{
		if(crafter instanceof EntityPlayerMP&&!state.hasNoTags())
			ImmersiveEngineering.packetHandler.sendTo(new MessageGuiState(windowId, state), (EntityPlayerMP)crafter);
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		Slot slot = (Slot)inventorySlots.get(index);
		if(slot==null||!slot.getHasStack())
			return null;
		ItemStack stack = slot.getStack();
		ItemStack before = stack.copy();
		if(index<ownSlots?!mergeItemStack(stack, ownSlots, inventorySlots.size(), true): !moveIn(stack))
			return null;
		slot.onSlotChange(stack, before);
		if(stack.stackSize==0)
			slot.putStack(null);
		else
			slot.onSlotChanged();
		slot.onPickupFromSlot(player, stack);
		return before;
	}
	/** Puts items into the slots of the machine that take them */
	protected boolean moveIn(ItemStack stack)
	{
		boolean moved = false;
		for(int pass=0; pass<2; pass++)
			for(int i=0; i<ownSlots&&stack.stackSize>0; i++)
			{
				Slot slot = (Slot)inventorySlots.get(i);
				ItemStack here = slot.getStack();
				if((here==null)!=(pass==1)||here!=null&&!ItemPort.areSame(here, stack)||!slot.isItemValid(stack))
					continue;
				int amount = Math.min(stack.stackSize, Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize())-(here==null?0: here.stackSize));
				if(amount<=0)
					continue;
				ItemStack now = stack.splitStack(amount);
				if(here!=null)
					now.stackSize += here.stackSize;
				slot.putStack(now);
				moved = true;
			}
		return moved;
	}
}
