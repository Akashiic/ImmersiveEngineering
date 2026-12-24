package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** A place where items can go into a machine or come out of it. A machine keeps the same port for as long as it stands. */
public abstract class ItemPort
{
	/** Something that offers a port at its sides */
	public interface Holder
	{
		/** @return null if there is none */
		ItemPort getItemPort(int side);
	}

	public abstract int size();
	public abstract ItemStack get(int slot);
	/** @return what does not fit, or null. The given stack stays as it is. */
	public abstract ItemStack insert(int slot, ItemStack stack, boolean simulate);
	/** @return null if there is nothing to take */
	public abstract ItemStack extract(int slot, int amount, boolean simulate);
	/** For those who change a slot themselves */
	public abstract void set(int slot, ItemStack stack);
	public int limit(int slot)
	{
		return 64;
	}

	/** First to where the same items are, then to the empty slots */
	public ItemStack insert(ItemStack stack, boolean simulate)
	{
		for(int pass=0; pass<2; pass++)
			for(int i=0; i<size()&&stack!=null; i++)
				if((get(i)==null)==(pass==1))
					stack = insert(i, stack, simulate);
		return stack;
	}

	/** Slots of the machine */
	public static class Slots extends ItemPort
	{
		private final SlotInventory inventory;
		private final int first;
		private final int amount;
		private final boolean allowInsert;
		private final boolean allowExtract;

		public Slots(SlotInventory inventory, int first, int amount, boolean allowInsert, boolean allowExtract)
		{
			this.inventory = inventory;
			this.first = first;
			this.amount = amount;
			this.allowInsert = allowInsert;
			this.allowExtract = allowExtract;
		}
		public static Slots input(SlotInventory inventory, int first, int amount)
		{
			return new Slots(inventory, first, amount, true, false);
		}
		public static Slots output(SlotInventory inventory, int first, int amount)
		{
			return new Slots(inventory, first, amount, false, true);
		}

		@Override
		public int size()
		{
			return amount;
		}
		@Override
		public ItemStack get(int slot)
		{
			return inventory.stacks[first+slot];
		}
		@Override
		public int limit(int slot)
		{
			return inventory.getInventoryStackLimit();
		}
		@Override
		public ItemStack insert(int slot, ItemStack stack, boolean simulate)
		{
			if(!allowInsert||stack==null||!inventory.isItemValidForSlot(first+slot, stack))
				return stack;
			ItemStack here = get(slot);
			if(here!=null&&!areSame(here, stack))
				return stack;
			int moved = Math.min(stack.stackSize, Math.min(limit(slot), stack.getMaxStackSize())-(here==null?0: here.stackSize));
			if(moved<=0)
				return stack;
			if(!simulate)
			{
				ItemStack now = stack.copy();
				now.stackSize = moved+(here==null?0: here.stackSize);
				inventory.setInventorySlotContents(first+slot, now);
			}
			if(moved==stack.stackSize)
				return null;
			ItemStack rest = stack.copy();
			rest.stackSize -= moved;
			return rest;
		}
		@Override
		public ItemStack extract(int slot, int amount, boolean simulate)
		{
			ItemStack here = get(slot);
			if(!allowExtract||here==null||amount<=0)
				return null;
			if(!simulate)
				return inventory.decrStackSize(first+slot, amount);
			ItemStack taken = here.copy();
			taken.stackSize = Math.min(amount, here.stackSize);
			return taken;
		}
		@Override
		public void set(int slot, ItemStack stack)
		{
			inventory.setInventorySlotContents(first+slot, stack);
		}
	}

	/** Takes items right into the machine. Pipes of this version ask first and then put in everything, so what does not fit has to wait here. */
	public abstract static class Intake extends ItemPort
	{
		private ItemStack waiting;

		/** @return what the machine does not take, or null. The given stack must stay as it is. */
		public abstract ItemStack insertInto(ItemStack stack, boolean simulate);

		/** To be called every tick, or things stay stuck */
		public void update()
		{
			if(waiting!=null)
				waiting = insertInto(waiting, false);
		}
		public ItemStack getWaiting()
		{
			return waiting;
		}
		public void save(NBTTagCompound nbt, String key)
		{
			if(waiting!=null)
				nbt.setTag(key, waiting.writeToNBT(new NBTTagCompound()));
		}
		public void load(NBTTagCompound nbt, String key)
		{
			waiting = nbt.hasKey(key)?ItemStack.loadItemStackFromNBT(nbt.getCompoundTag(key)): null;
		}

		@Override
		public int size()
		{
			return 1;
		}
		@Override
		public ItemStack get(int slot)
		{
			return waiting;
		}
		@Override
		public ItemStack insert(int slot, ItemStack stack, boolean simulate)
		{
			return waiting!=null||stack==null?stack: insertInto(stack, simulate);
		}
		@Override
		public ItemStack extract(int slot, int amount, boolean simulate)
		{
			return null;
		}
		@Override
		public void set(int slot, ItemStack stack)
		{
			waiting = stack==null?null: insertInto(stack, false);
		}
	}

	public static boolean areSame(ItemStack a, ItemStack b)
	{
		return a.getItem()==b.getItem()&&a.getItemDamage()==b.getItemDamage()&&ItemStack.areItemStackTagsEqual(a, b);
	}
}
