package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntitySorter;

public class ContainerSorter extends ContainerMachine<TileEntitySorter>
{
	public ContainerSorter(InventoryPlayer player, TileEntitySorter sorter)
	{
		super(sorter);
		for(int side=0; side<6; side++)
			for(int i=0; i<TileEntitySorter.FILTERS; i++)
				addSlotToContainer(new IESlot.Ghost(this, sorter.filters, side*TileEntitySorter.FILTERS+i, getX(side, i), getY(side, i)));
		addPlayerSlots(player, 8, 163);
	}
	/** The filters of a side are around its letter */
	public static int getX(int side, int slot)
	{
		return 4+side/2*58+(slot<3?slot: slot==3?0: slot==4?2: slot-5)*18;
	}
	public static int getY(int side, int slot)
	{
		return 22+side%2*76+(slot<3?0: slot<5?18: 36);
	}
	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		return null;
	}
}
