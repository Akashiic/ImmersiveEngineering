package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityBlastFurnace;

public class ContainerBlastFurnace extends ContainerMachine<TileEntityBlastFurnace>
{
	public ContainerBlastFurnace(InventoryPlayer player, TileEntityBlastFurnace machine)
	{
		super(machine);
		addSlotToContainer(new IESlot.Filtered(this, machine.inventory, 0, 52, 17));
		addSlotToContainer(new IESlot.Filtered(this, machine.inventory, 1, 52, 53));
		addSlotToContainer(new IESlot.Output(this, machine.inventory, 2, 112, 17));
		addSlotToContainer(new IESlot.Output(this, machine.inventory, 3, 112, 53));
		addPlayerSlots(player, 8, 84);
	}
}
