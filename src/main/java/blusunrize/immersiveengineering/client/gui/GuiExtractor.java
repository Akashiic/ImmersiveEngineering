package blusunrize.immersiveengineering.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityExtractor;
import blusunrize.immersiveengineering.common.gui.ContainerExtractor;

/** For the squeezer and the fermenter */
public class GuiExtractor extends GuiMachine<TileEntityExtractor<?>>
{
	public GuiExtractor(InventoryPlayer player, TileEntityExtractor<?> machine, String name)
	{
		super((ContainerExtractor)machine.createContainer(player), name);
		addTank(machine.tank, 112, 21, 16, 47, name+"/tank_overlay", 20, 51);
		addEnergy(machine.energyStorage, 158, 22);
	}
}
