package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityExtractor;

public class ContainerExtractor extends ContainerMachine<TileEntityExtractor<?>>
{
	/** @param inputY where the slots of the inputs begin */
	public ContainerExtractor(InventoryPlayer player, TileEntityExtractor<?> machine, int inputY)
	{
		super(machine);
		for(int i=0; i<TileEntityExtractor.NUM_INPUT_SLOTS; i++)
			addSlotToContainer(new Slot(machine.inventory, i, 8+i%4*18, inputY+i/4*18));
		addSlotToContainer(new IESlot.Output(this, machine.inventory, TileEntityExtractor.OUTPUT_SLOT, 91, 53));
		addSlotToContainer(new IESlot.Filtered(this, machine.inventory, TileEntityExtractor.EMPTY_CONTAINER_SLOT, 134, 17));
		addSlotToContainer(new IESlot.Output(this, machine.inventory, TileEntityExtractor.FILLED_CONTAINER_SLOT, 134, 53));
		addPlayerSlots(player, 8, 85);
	}
}
