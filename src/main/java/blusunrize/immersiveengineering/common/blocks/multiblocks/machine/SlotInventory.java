package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import java.util.List;
import java.util.function.Predicate;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import blusunrize.immersiveengineering.common.util.Utils;

/** The slots of a machine, as its GUI shows them. What pipes can reach is up to its {@link ItemPort}s. */
public class SlotInventory implements IInventory
{
	private final TileEntityMachine machine;
	public ItemStack[] stacks;
	private final Predicate<ItemStack>[] filters;
	private int stackLimit = 64;

	@SuppressWarnings("unchecked")
	public SlotInventory(TileEntityMachine machine, int size)
	{
		this.machine = machine;
		this.stacks = new ItemStack[size];
		this.filters = new Predicate[size];
	}
	/** Decides what can go in, from the first to the last of these slots */
	public SlotInventory filter(int first, int last, Predicate<ItemStack> filter)
	{
		for(int i=first; i<=last; i++)
			filters[i] = filter;
		return this;
	}
	public SlotInventory stackLimit(int limit)
	{
		this.stackLimit = limit;
		return this;
	}

	public NBTTagList save()
	{
		return Utils.writeInventory(stacks);
	}
	public void load(NBTTagList nbt)
	{
		stacks = Utils.readInventory(nbt, stacks.length);
	}
	public void addDrops(List<ItemStack> drops)
	{
		for(ItemStack stack : stacks)
			if(stack!=null)
				drops.add(stack.copy());
	}

	@Override
	public int getSizeInventory()
	{
		return stacks.length;
	}
	@Override
	public ItemStack getStackInSlot(int slot)
	{
		return stacks[slot];
	}
	@Override
	public ItemStack decrStackSize(int slot, int amount)
	{
		ItemStack stack = stacks[slot];
		if(stack==null)
			return null;
		if(stack.stackSize<=amount)
			stacks[slot] = null;
		else
			stack = stack.splitStack(amount);
		markDirty();
		return stack;
	}
	@Override
	public ItemStack getStackInSlotOnClosing(int slot)
	{
		ItemStack stack = stacks[slot];
		stacks[slot] = null;
		return stack;
	}
	@Override
	public void setInventorySlotContents(int slot, ItemStack stack)
	{
		stacks[slot] = stack;
		if(stack!=null&&stack.stackSize>getInventoryStackLimit())
			stack.stackSize = getInventoryStackLimit();
		markDirty();
	}
	@Override
	public String getInventoryName()
	{
		return machine.getTemplate().getUniqueName();
	}
	@Override
	public boolean hasCustomInventoryName()
	{
		return false;
	}
	@Override
	public int getInventoryStackLimit()
	{
		return stackLimit;
	}
	@Override
	public void markDirty()
	{
		machine.markDirty();
	}
	@Override
	public boolean isUseableByPlayer(EntityPlayer player)
	{
		return machine.canBeUsedBy(player);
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
		return filters[slot]==null||stack!=null&&filters[slot].test(stack);
	}

	/** @return how full some slots are, from 0 to 15 */
	public int getComparatorValue(int first, int amount)
	{
		float fill = 0;
		boolean any = false;
		for(int i=first; i<first+amount; i++)
			if(stacks[i]!=null)
			{
				fill += stacks[i].stackSize/(float)Math.min(getInventoryStackLimit(), stacks[i].getMaxStackSize());
				any = true;
			}
		return (int)(fill/amount*14)+(any?1: 0);
	}
}
