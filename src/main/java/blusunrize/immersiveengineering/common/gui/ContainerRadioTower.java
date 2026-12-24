package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityRadioTower;

public class ContainerRadioTower extends ContainerMachine<TileEntityRadioTower>
{
	public ContainerRadioTower(TileEntityRadioTower machine)
	{
		super(machine);
	}
	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		return null;
	}
}
