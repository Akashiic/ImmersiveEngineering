package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityLogicUnit;

public class ContainerLogicUnit extends ContainerMachine<TileEntityLogicUnit>
{
	public ContainerLogicUnit(InventoryPlayer player, TileEntityLogicUnit unit)
	{
		super(unit);
		for(int i=0; i<TileEntityLogicUnit.SLOTS; i++)
			addSlotToContainer(new IESlot.Filtered(this, unit.inventory, i, 44+i%5*18, 19+i/5*18));
		addPlayerSlots(player, 8, 85);
	}
}
