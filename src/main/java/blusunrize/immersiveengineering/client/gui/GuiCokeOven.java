package blusunrize.immersiveengineering.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityCokeOven;
import blusunrize.immersiveengineering.common.gui.ContainerCokeOven;

public class GuiCokeOven extends GuiMachine<TileEntityCokeOven>
{
	public GuiCokeOven(InventoryPlayer player, TileEntityCokeOven machine)
	{
		super(new ContainerCokeOven(player, machine), "coke_oven");
		addTank(machine.tank, 129, 20, 16, 47, "coke_oven/tank_overlay", 20, 51);
	}
	@Override
	protected void drawBackground()
	{
		int height = (int)(12*machine.getFlame());
		if(height>0)
			drawSprite("coke_oven/flame", guiLeft+59, guiTop+49-height, 0, 12-height, 9, height, 9, 12);
	}
}
