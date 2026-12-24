package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityFluidSorter;

public class ContainerFluidSorter extends ContainerMachine<TileEntityFluidSorter>
{
	public ContainerFluidSorter(InventoryPlayer player, TileEntityFluidSorter sorter)
	{
		super(sorter);
		addPlayerSlots(player, 8, 163);
	}
	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		return null;
	}
}
