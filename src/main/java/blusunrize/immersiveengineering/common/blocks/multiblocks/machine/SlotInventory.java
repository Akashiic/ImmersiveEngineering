package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import blusunrize.immersiveengineering.common.util.Utils;

/** The slots of a machine, as its GUI shows them. What pipes can reach is up to its {@link ItemPort}s. */
public class SlotInventory implements IInventory
{
	private final TileEntity owner;
	private final Supplier<String> name;
	public ItemStack[] stacks;
	private final Predicate<ItemStack>[] filters;
	private int stackLimit = 64;

	@SuppressWarnings("unchecked")
	public SlotInventory(TileEntity owner, Supplier<String> name, int size)
	{
		this.owner = owner;
		this.name = name;
		this.stacks = new ItemStack[size];
		this.filters = new Predicate[size];
	}
	public SlotInventory(TileEntityMachine machine, int size)
	{
		this(machine, () -> machine.getTemplate().getUniqueName(), size);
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
		return name.get();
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
		owner.markDirty();
	}
	@Override
	public boolean isUseableByPlayer(EntityPlayer player)
	{
		if(owner instanceof TileEntityMachine)
			return ((TileEntityMachine)owner).canBeUsedBy(player);
		return owner.getWorldObj().getTileEntity(owner.xCoord, owner.yCoord, owner.zCoord)==owner
				&& player.getDistanceSq(owner.xCoord+.5, owner.yCoord+.5, owner.zCoord+.5)<=64;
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
