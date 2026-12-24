package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityChunkLoader;

public class ContainerChunkLoader extends ContainerMachine<TileEntityChunkLoader>
{
	public ContainerChunkLoader(InventoryPlayer player, TileEntityChunkLoader machine)
	{
		super(machine);
		addSlotToContainer(new IESlot.Filtered(this, machine.inventory, 0, 124, 94));
		addPlayerSlots(player, 8, 160);
	}
}
