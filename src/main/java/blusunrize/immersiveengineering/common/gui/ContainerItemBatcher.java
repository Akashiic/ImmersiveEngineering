package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityItemBatcher;

public class ContainerItemBatcher extends ContainerMachine<TileEntityItemBatcher>
{
	public ContainerItemBatcher(InventoryPlayer player, TileEntityItemBatcher batcher)
	{
		super(batcher);
		for(int i=0; i<TileEntityItemBatcher.SLOTS; i++)
			addSlotToContainer(new IESlot.Ghost(this, batcher.filters, i, 8+i*18, 30, 64));
		for(int i=0; i<TileEntityItemBatcher.SLOTS; i++)
			addSlotToContainer(new IESlot(this, batcher.inventory, i, 8+i*18, 59)
			{
			});
		addPlayerSlots(player, 8, 118);
	}
	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		return getSlot(index) instanceof IESlot.Ghost?null: super.transferStackInSlot(player, index);
	}
	@Override
	protected boolean moveIn(ItemStack stack)
	{
		return moveIn(stack, TileEntityItemBatcher.SLOTS, ownSlots);
	}
}
