package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityRedstoneStateCell;

public class GuiRedstoneStateCell extends GuiTile<TileEntityRedstoneStateCell>
{
	public GuiRedstoneStateCell(TileEntityRedstoneStateCell tile)
	{
		super(tile, 216, 80);
	}

	@Override
	protected void addButtons()
	{
		addColours(0, 12, () -> tile.setChannel, "redstone_color_set", colour -> send("setChannel", colour));
		addColours(120, 12, () -> tile.resetChannel, "redstone_color_reset", colour -> send("resetChannel", colour));
		addColours(60, 88, () -> tile.channel, "redstone_color_output", colour -> send("channel", colour));
	}
	@Override
	protected void drawForeground(int mouseX, int mouseY, List<String> tooltip)
	{
		drawCenteredLabel("redstone_color_set", 20, 0);
		drawCenteredLabel("redstone_color_reset", 156, 0);
		drawCenteredLabel("redstone_color_output", 88, 76);
	}
}
