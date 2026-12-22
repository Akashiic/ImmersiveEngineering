package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.gui.IESlot.ICallbackContainer;

public class ContainerMixer extends ContainerMachine<TileEntityMixer> implements ICallbackContainer
{
	public ContainerMixer(InventoryPlayer player, TileEntityMixer machine)
	{
		super(machine);
		for(int i=0; i<TileEntityMixer.SLOTS; i++)
			addSlotToContainer(new IESlot.ContainerCallback(this, machine.inventory, i, 7+i%2*21, 7+i/2*18));
		addPlayerSlots(player, 8, 86);
	}

	@Override
	public boolean canInsert(ItemStack stack, int slotNumber, Slot slot)
	{
		return !machine.isUsed(slotNumber);
	}
	@Override
	public boolean canTake(ItemStack stack, int slotNumber, Slot slot)
	{
		return !machine.isUsed(slotNumber);
	}
}
