package blusunrize.immersiveengineering.client.gui;

import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityMachineInterface;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.tileentity.TileEntity;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityConnectorProbe;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityConnectorRedstone;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityRedstoneStateCell;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityRedstoneSwitchboard;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityRedstoneTimer;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntitySiren;

/** Opens the settings of blocks that have no items */
public class TileScreens
{
	public static void open(TileEntity tile)
	{
		GuiScreen screen = null;
		if(tile instanceof TileEntitySiren)
			screen = new GuiSiren((TileEntitySiren)tile);
		else if(tile instanceof TileEntityRedstoneSwitchboard)
			screen = new GuiRedstoneSwitchboard((TileEntityRedstoneSwitchboard)tile);
		else if(tile instanceof TileEntityRedstoneTimer)
			screen = new GuiRedstoneTimer((TileEntityRedstoneTimer)tile);
		else if(tile instanceof TileEntityRedstoneStateCell)
			screen = new GuiRedstoneStateCell((TileEntityRedstoneStateCell)tile);
		else if(tile instanceof TileEntityConnectorProbe)
			screen = new GuiRedstoneProbe((TileEntityConnectorProbe)tile);
		else if(tile instanceof TileEntityConnectorRedstone)
			screen = new GuiRedstoneConnector((TileEntityConnectorRedstone)tile);
		else if(tile instanceof TileEntityMachineInterface)
			screen = new GuiMachineInterface((TileEntityMachineInterface)tile);
		if(screen!=null)
			ClientUtils.mc().displayGuiScreen(screen);
	}
}
