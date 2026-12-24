package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityShelf;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.util.inventory.CrateVariant;

/** The crates at one height, four at a time: those that were clicked on, or those behind them */
public class ContainerShelf extends ContainerMachine<TileEntityShelf>
{
	public static final int COLUMN_WIDTH = 176;
	public static final int CRATE_SEGMENT = 69;
	public static final int INVENTORY_SEGMENT = 94;

	private final int[][] crates = new int[2][];
	private boolean backside;

	public ContainerShelf(InventoryPlayer player, TileEntityShelf machine, Cell clicked)
	{
		super(machine);
		crates[0] = TileEntityShelf.getCratesOfSide(clicked, false);
		crates[1] = TileEntityShelf.getCratesOfSide(clicked, true);
		for(int i=0; i<4; i++)
			for(int j=0; j<CrateVariant.SLOTS; j++)
				for(int side=0; side<2; side++)
					addSlotToContainer(new CrateSlot(side==1, crates[side][i], j, 8+i%2*COLUMN_WIDTH+j%9*18, 13+i/2*CRATE_SEGMENT+j/9*18));
		addPlayerSlots(player, 8+COLUMN_WIDTH/2, 13+2*CRATE_SEGMENT);
	}
	public boolean isBackside()
	{
		return backside;
	}
	public void setBackside(boolean backside)
	{
		this.backside = backside;
	}
	/** @return the crates that show, from the left to the right and then the next row */
	public int[] getShownCrates()
	{
		return crates[backside?1: 0];
	}

	/** First to where the same items are, then to what is free behind the last of them */
	@Override
	protected boolean moveIn(ItemStack stack)
	{
		boolean moved = false;
		int last = 0;
		for(int i=0; i<ownSlots&&stack.stackSize>0; i++)
		{
			Slot slot = (Slot)inventorySlots.get(i);
			ItemStack here = slot.getStack();
			if(here==null||!ItemPort.areSame(here, stack))
				continue;
			last = i;
			int amount = Math.min(stack.stackSize, Math.min(slot.getSlotStackLimit(), here.getMaxStackSize())-here.stackSize);
			if(amount<=0)
				continue;
			stack.stackSize -= amount;
			here.stackSize += amount;
			slot.onSlotChanged();
			moved = true;
		}
		for(int i=last; i<ownSlots&&stack.stackSize>0; i++)
		{
			Slot slot = (Slot)inventorySlots.get(i);
			if(slot.getHasStack()||!slot.isItemValid(stack))
				continue;
			slot.putStack(stack.splitStack(Math.min(stack.stackSize, Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize()))));
			moved = true;
		}
		return moved;
	}

	public class CrateSlot extends Slot
	{
		private final boolean isBehind;
		private final int crate;
		private final int x;

		CrateSlot(boolean isBehind, int crate, int slot, int x, int y)
		{
			super(machine.contents, crate*CrateVariant.SLOTS+slot, x, y);
			this.isBehind = isBehind;
			this.crate = crate;
			this.x = x;
		}
		private boolean isActive()
		{
			return isBehind==backside&&machine.getCrate(crate)!=null;
		}
		/** The game draws every slot, so one that is not in use has to be somewhere else */
		public void updatePlace()
		{
			xDisplayPosition = isActive()?x: -10000;
		}
		@Override
		public boolean isItemValid(ItemStack stack)
		{
			return isActive()&&inventory.isItemValidForSlot(getSlotIndex(), stack);
		}
		@Override
		public boolean canTakeStack(EntityPlayer player)
		{
			return isActive();
		}
	}
}
