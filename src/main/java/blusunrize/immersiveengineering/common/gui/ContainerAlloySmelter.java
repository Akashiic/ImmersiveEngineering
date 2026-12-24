package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityAlloySmelter;

public class ContainerAlloySmelter extends ContainerMachine<TileEntityAlloySmelter>
{
	public ContainerAlloySmelter(InventoryPlayer player, TileEntityAlloySmelter machine)
	{
		super(machine);
		addSlotToContainer(new IESlot.Filtered(this, machine.inventory, 0, 38, 17));
		addSlotToContainer(new IESlot.Filtered(this, machine.inventory, 1, 66, 17));
		addSlotToContainer(new IESlot.Filtered(this, machine.inventory, 2, 52, 53));
		addSlotToContainer(new IESlot.Output(this, machine.inventory, 3, 120, 35));
		addPlayerSlots(player, 8, 84);
	}
}
