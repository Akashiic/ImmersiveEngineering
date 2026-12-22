package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityRefinery;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;

public class ContainerRefinery extends ContainerMachine<TileEntityRefinery>
{
	public ContainerRefinery(InventoryPlayer player, TileEntityRefinery machine)
	{
		super(machine);
		addSlotToContainer(new Slot(machine.inventory, TileEntityRefinery.CATALYST_SLOT, 73, 26));
		addSlotToContainer(new IESlot(this, machine.inventory, TileEntityRefinery.EMPTY_CONTAINER_SLOT, 133, 15)
		{
			@Override
			public boolean isItemValid(ItemStack stack)
			{
				return MachineFluids.isContainer(stack);
			}
		});
		addSlotToContainer(new IESlot.Output(this, machine.inventory, TileEntityRefinery.FILLED_CONTAINER_SLOT, 133, 54));
		addPlayerSlots(player, 8, 85);
	}
}
