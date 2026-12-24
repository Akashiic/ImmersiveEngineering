package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityRefinery;
import blusunrize.immersiveengineering.common.gui.ContainerRefinery;
import blusunrize.immersiveengineering.common.util.Lib;

public class GuiRefinery extends GuiMachine<TileEntityRefinery>
{
	public GuiRefinery(InventoryPlayer player, TileEntityRefinery machine)
	{
		super(new ContainerRefinery(player, machine), "refinery");
		addTank(machine.tanks[0], 13, 20, 16, 47, "refinery/tank_overlay", 20, 51);
		addTank(machine.tanks[1], 40, 20, 16, 47, "refinery/tank_overlay", 20, 51);
		addTank(machine.tanks[2], 109, 20, 16, 47, "refinery/tank_overlay", 20, 51);
		addEnergy(machine.energyStorage, 157, 21);
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		if(isMouseIn(mouseX, mouseY, 73, 26, 16, 16)&&!inventorySlots.getSlot(0).getHasStack())
			tooltip.add(StatCollector.translateToLocal(Lib.DESC_INFO+"refinery.slot.catalyst"));
	}
}
