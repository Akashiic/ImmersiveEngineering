package blusunrize.immersiveengineering.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityAlloySmelter;
import blusunrize.immersiveengineering.common.gui.ContainerAlloySmelter;

public class GuiAlloySmelter extends GuiMachine<TileEntityAlloySmelter>
{
	public GuiAlloySmelter(InventoryPlayer player, TileEntityAlloySmelter machine)
	{
		super(new ContainerAlloySmelter(player, machine), "alloy_smelter");
	}
	@Override
	protected void drawBackground()
	{
		drawFlameAndArrow(machine.furnace, 84);
	}
}
