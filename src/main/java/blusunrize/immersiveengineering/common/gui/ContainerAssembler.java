package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAssembler;
import blusunrize.immersiveengineering.common.util.Utils;

public class ContainerAssembler extends ContainerMachine<TileEntityAssembler>
{
	public ContainerAssembler(InventoryPlayer player, TileEntityAssembler machine)
	{
		super(machine);
		for(int i=0; i<TileEntityAssembler.NUM_PATTERNS; i++)
		{
			for(int j=0; j<9; j++)
				addSlotToContainer(new IESlot.Ghost(this, machine.patterns[i], j, 9+i*58+j%3*18, 7+j/3*18));
			addSlotToContainer(new IESlot.Output(this, machine.inventory, 18+i, 27+i*58, 64));
		}
		for(int i=0; i<18; i++)
			addSlotToContainer(new Slot(machine.inventory, i, 13+i%9*18, 87+i/9*18));
		addPlayerSlots(player, 13, 137);
	}

	@Override
	public ItemStack slotClick(int id, int button, int modifier, EntityPlayer player)
	{
		Slot slot = id<0?null: getSlot(id);
		if(!(slot instanceof IESlot.Ghost))
			return super.slotClick(id, button, modifier, player);
		ItemStack before = ItemStack.copyItemStack(slot.getStack());
		ItemStack held = player.inventory.getItemStack();
		if(button==2)
			slot.putStack(null);
		else if(button==0||button==1||button==5&&before==null)
			slot.putStack(held==null?null: Utils.copyStackWithAmount(held, 1));
		return before;
	}
	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		return getSlot(index) instanceof IESlot.Ghost?null: super.transferStackInSlot(player, index);
	}
	@Override
	protected boolean moveIn(ItemStack stack)
	{
		return mergeItemStack(stack, 30, 48, false);
	}
}
