package blusunrize.immersiveengineering.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCloche;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityToolbox;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurret;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityCircuitTable;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityCraftingTable;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityFluidSorter;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityItemBatcher;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityLogicUnit;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntitySorter;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWoodenCrate;
import blusunrize.immersiveengineering.common.gui.ContainerToolbox;

/** The GUIs of everything that is no machine */
public class DeviceGuis
{
	/** @return null if it has none */
	public static GuiContainer create(InventoryPlayer player, TileEntityDevice device)
	{
		if(device instanceof TileEntityWoodenCrate)
			return new GuiCrate(player, (TileEntityWoodenCrate)device);
		if(device instanceof TileEntityModWorkbench)
			return new GuiModWorkbench(player, (TileEntityModWorkbench)device);
		if(device instanceof TileEntityCraftingTable)
			return new GuiCraftingTable(player, (TileEntityCraftingTable)device);
		if(device instanceof TileEntityToolbox)
			return new GuiToolbox(new ContainerToolbox(player, (TileEntityToolbox)device, false));
		if(device instanceof TileEntityCircuitTable)
			return new GuiCircuitTable(player, (TileEntityCircuitTable)device);
		if(device instanceof TileEntityLogicUnit)
			return new GuiLogicUnit(player, (TileEntityLogicUnit)device);
		if(device instanceof TileEntityItemBatcher)
			return new GuiItemBatcher(player, (TileEntityItemBatcher)device);
		if(device instanceof TileEntitySorter)
			return new GuiSorter(player, (TileEntitySorter)device);
		if(device instanceof TileEntityFluidSorter)
			return new GuiFluidSorter(player, (TileEntityFluidSorter)device);
		if(device instanceof TileEntityTurret)
			return new GuiTurret(player, (TileEntityTurret)device);
		if(device instanceof TileEntityCloche)
			return new GuiCloche(player, (TileEntityCloche)device);
		return null;
	}
}
