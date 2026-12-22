package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityCokeOven;

public class ContainerCokeOven extends ContainerMachine<TileEntityCokeOven>
{
	public ContainerCokeOven(InventoryPlayer player, TileEntityCokeOven machine)
	{
		super(machine);
		addSlotToContainer(new IESlot.Filtered(this, machine.inventory, 0, 30, 35));
		addSlotToContainer(new IESlot.Output(this, machine.inventory, 1, 85, 35));
		addSlotToContainer(new IESlot.Filtered(this, machine.inventory, 2, 152, 17));
		addSlotToContainer(new IESlot.Output(this, machine.inventory, 3, 152, 53));
		addPlayerSlots(player, 8, 84);
	}
}
