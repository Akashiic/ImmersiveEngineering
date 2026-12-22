package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityConnectorProbe;
import blusunrize.immersiveengineering.common.util.Lib;

public class GuiRedstoneProbe extends GuiTile<TileEntityConnectorProbe>
{
	public GuiRedstoneProbe(TileEntityConnectorProbe tile)
	{
		super(tile, 216, 80);
	}

	@Override
	protected void addButtons()
	{
		addColours(20, 28, () -> tile.sendingChannel, "redstone_color_sending", colour -> send("sendingChannel", colour));
		addColours(136, 28, () -> tile.channel, "redstone_color_receiving", colour -> send("channel", colour));
		add(new Slider(15, 0, 64, 0, 15, tile.threshold, value -> translate(Lib.GUI_CONFIG+"output_threshold")+value, value -> send("threshold", value)));
	}
	@Override
	protected void drawForeground(int mouseX, int mouseY, List<String> tooltip)
	{
		drawLabel("redstone_color_sending", 0, 18);
		drawLabel("redstone_color_receiving", 116, 18);
	}
}
