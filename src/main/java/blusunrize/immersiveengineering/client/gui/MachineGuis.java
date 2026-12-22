package blusunrize.immersiveengineering.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityArcFurnace;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAssembler;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFermenter;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityRefinery;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySqueezer;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityAlloySmelter;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityBlastFurnace;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityBlastFurnaceAdvanced;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityCokeOven;

/** The GUIs of the machines */
public class MachineGuis
{
	/** @return null if the machine has none */
	public static GuiContainer create(InventoryPlayer player, TileEntityMachine machine)
	{
		if(machine instanceof TileEntityCokeOven)
			return new GuiCokeOven(player, (TileEntityCokeOven)machine);
		if(machine instanceof TileEntityBlastFurnaceAdvanced)
			return new GuiBlastFurnace.Advanced(player, (TileEntityBlastFurnaceAdvanced)machine);
		if(machine instanceof TileEntityBlastFurnace)
			return new GuiBlastFurnace(player, (TileEntityBlastFurnace)machine);
		if(machine instanceof TileEntityAlloySmelter)
			return new GuiAlloySmelter(player, (TileEntityAlloySmelter)machine);
		if(machine instanceof TileEntityAutoWorkbench)
			return new GuiAutoWorkbench(player, (TileEntityAutoWorkbench)machine);
		if(machine instanceof TileEntityAssembler)
			return new GuiAssembler(player, (TileEntityAssembler)machine);
		if(machine instanceof TileEntitySqueezer)
			return new GuiExtractor(player, (TileEntitySqueezer)machine, "squeezer");
		if(machine instanceof TileEntityFermenter)
			return new GuiExtractor(player, (TileEntityFermenter)machine, "fermenter");
		if(machine instanceof TileEntityRefinery)
			return new GuiRefinery(player, (TileEntityRefinery)machine);
		if(machine instanceof TileEntityArcFurnace)
			return new GuiArcFurnace(player, (TileEntityArcFurnace)machine);
		return null;
	}
}
