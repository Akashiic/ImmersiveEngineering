package blusunrize.immersiveengineering.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityExtractor;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFermenter;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySqueezer;
import blusunrize.immersiveengineering.common.gui.ContainerExtractor;

/** For the squeezer and the fermenter */
public abstract class GuiExtractor extends GuiMachine<TileEntityExtractor<?>>
{
	private GuiExtractor(InventoryPlayer player, TileEntityExtractor<?> machine, String name)
	{
		super((ContainerExtractor)machine.createContainer(player), name);
		addTank(machine.tank, 112, 21, 16, 47, name+"/tank_overlay", 20, 51);
		addEnergy(machine.energyStorage, 158, 22);
	}

	public static class Squeezer extends GuiExtractor
	{
		public Squeezer(InventoryPlayer player, TileEntitySqueezer machine)
		{
			super(player, machine, "squeezer");
		}
	}

	public static class Fermenter extends GuiExtractor
	{
		public Fermenter(InventoryPlayer player, TileEntityFermenter machine)
		{
			super(player, machine, "fermenter");
		}
	}
}
