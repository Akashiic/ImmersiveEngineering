package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityRedstoneTimer;

public class GuiRedstoneTimer extends GuiTile<TileEntityRedstoneTimer>
{
	public GuiRedstoneTimer(TileEntityRedstoneTimer tile)
	{
		super(tile, 216, 80);
	}

	@Override
	protected void addButtons()
	{
		addColours(20, 28, () -> tile.channel, "redstone_color_output", colour -> send("channel", colour));
		addColours(136, 28, () -> tile.controlChannel, "redstone_color_control", colour -> send("controlChannel", colour));
		add(new Checkbox(106, 84, "redstone_require_control_signal", () -> tile.requireControlSignal, () -> send("requireControlSignal", !tile.requireControlSignal)));
		add(new Slider(15, 0, 176, TileEntityRedstoneTimer.TIMER_MIN, TileEntityRedstoneTimer.TIMER_MAX, tile.timerSetting, TileEntityRedstoneTimer::formatTime, value -> send("timerSetting", value)));
	}
	@Override
	protected void drawForeground(int mouseX, int mouseY, List<String> tooltip)
	{
		drawLabel("redstone_color_output", 0, 18);
		drawLabel("redstone_color_control", 116, 18);
	}
}
