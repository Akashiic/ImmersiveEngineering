package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import net.minecraft.util.EnumChatFormatting;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityConnectorRedstone;
import blusunrize.immersiveengineering.common.util.Lib;

public class GuiRedstoneConnector extends GuiTile<TileEntityConnectorRedstone>
{
	public GuiRedstoneConnector(TileEntityConnectorRedstone tile)
	{
		super(tile, 100, 120);
	}

	@Override
	protected void addButtons()
	{
		add(new SettingButton(41, 20, 18, 18, () -> "redstone_configuration/"+(tile.isOutput?"output": "input"), () -> send("isOutput", !tile.isOutput))
		{
			@Override
			protected void addTooltip(List<String> tooltip)
			{
				tooltip.add(translate(Lib.GUI_CONFIG+"redstone_iomode"));
				tooltip.add(EnumChatFormatting.GRAY+translate(Lib.CANON_DESC+"info.blockSide.io."+(tile.isOutput?"output": "input")));
			}
		});
		addColours(22, 44, () -> tile.channel, "redstone_color", colour -> send("channel", colour));
	}
}
