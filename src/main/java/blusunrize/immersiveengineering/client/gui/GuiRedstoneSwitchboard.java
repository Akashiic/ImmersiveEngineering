package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityRedstoneSwitchboard;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;

/** Plugs cables from the signals above to those below */
public class GuiRedstoneSwitchboard extends GuiTile<TileEntityRedstoneSwitchboard>
{
	private final boolean[] inverted = new boolean[16];
	/** Where the cable in the hand comes from, or -1 */
	private int clickedInput = -1;
	private boolean wasButtonClicked;

	public GuiRedstoneSwitchboard(TileEntityRedstoneSwitchboard tile)
	{
		super(tile, 240, 138);
		for(TileEntityRedstoneSwitchboard.Setting setting : tile.settings)
			inverted[setting.output] = setting.invert;
	}

	@Override
	protected void addButtons()
	{
		for(int i=0; i<16; i++)
		{
			int channel = i;
			add(new SettingButton(9+i*14, 105, 12, 11, () -> inverted[channel]?"switchboard/invert": "switchboard/ident", () -> invert(channel)));
			add(new SettingButton(9+i*14, 30, 12, 12, () -> "switchboard/empty", () -> clickedInput = channel));
			add(new SettingButton(9+i*14, 86, 12, 12, () -> "switchboard/empty", () -> clickOutput(channel)));
		}
	}
	private TileEntityRedstoneSwitchboard.Setting findByOutput(int output)
	{
		for(TileEntityRedstoneSwitchboard.Setting setting : tile.settings)
			if(setting.output==output)
				return setting;
		return null;
	}
	private void invert(int output)
	{
		inverted[output] = !inverted[output];
		TileEntityRedstoneSwitchboard.Setting setting = findByOutput(output);
		if(setting!=null)
			connect(setting.input, output);
	}
	private void clickOutput(int output)
	{
		if(clickedInput>=0)
		{
			connect(clickedInput, output);
			clickedInput = -1;
			return;
		}
		TileEntityRedstoneSwitchboard.Setting setting = findByOutput(output);
		if(setting!=null)
			clickedInput = setting.input;
		tile.removeSetting(output);
		send("remove", output);
	}
	private void connect(int input, int output)
	{
		TileEntityRedstoneSwitchboard.Setting setting = new TileEntityRedstoneSwitchboard.Setting(input, inverted[output], output);
		tile.addSetting(setting);
		send(setting.writeToNBT());
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		wasButtonClicked = true;
		super.actionPerformed(button);
	}
	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button)
	{
		wasButtonClicked = false;
		super.mouseClicked(mouseX, mouseY, button);
		if(!wasButtonClicked)
			clickedInput = -1;
	}

	@Override
	protected void drawBackground(int mouseX, int mouseY)
	{
		mc.getTextureManager().bindTexture(GuiMachine.getTexture("switchboard"));
		GL11.glColor4f(1, 1, 1, 1);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
	}
	@Override
	protected void drawForeground(int mouseX, int mouseY, List<String> tooltip)
	{
		for(TileEntityRedstoneSwitchboard.Setting setting : tile.settings)
		{
			drawSprite("switchboard/plug", guiLeft+7+setting.input*14, guiTop+31, 16, 16);
			drawSprite("switchboard/plug", guiLeft+7+setting.output*14, guiTop+87, 16, 16);
			drawCable(setting.input, guiLeft+17.5+setting.output*14, guiTop+100);
		}
		if(clickedInput>=0)
		{
			drawSprite("switchboard/plug", guiLeft+7+clickedInput*14, guiTop+31, 16, 16);
			drawCable(clickedInput, mouseX, mouseY);
		}
		fontRendererObj.drawStringWithShadow(translate(Lib.CANON_DESC+"info.blockSide.io.input"), guiLeft+8, guiTop+4, RedstoneChannels.getTextColour(7));
		fontRendererObj.drawStringWithShadow(translate(Lib.CANON_DESC+"info.blockSide.io.output"), guiLeft+8, guiTop+74, RedstoneChannels.getTextColour(7));
		int x = mouseX-guiLeft, y = mouseY-guiTop;
		if(x>8 && x<232 && (y>14&&y<48 || y>84&&y<132))
		{
			boolean output = y>48;
			int channel = (x-8)/14;
			tooltip.add(EnumChatFormatting.GRAY+RedstoneChannels.describe(output?"_output": "_input", channel));
			if(output)
				tooltip.add(EnumChatFormatting.DARK_GRAY+translate(Lib.CANON_CHAT_INFO+"rsSignal."+(inverted[channel]?"invertedOn": "invertedOff")));
		}
	}
	private void drawCable(int input, double toX, double toY)
	{
		double x = guiLeft+17.5+input*14, y = guiTop+42, dx = toX-x, dy = toY-y, length = Math.sqrt(dx*dx+dy*dy);
		if(length==0)
			return;
		double sideX = -dy/length*2.5, sideY = dx/length*2.5;
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_CULL_FACE);
		Tessellator tes = Tessellator.instance;
		tes.startDrawingQuads();
		tes.setColorOpaque_I(RedstoneChannels.getCableColour(input));
		tes.addVertex(x+sideX, y+sideY, zLevel);
		tes.addVertex(toX+sideX, toY+sideY, zLevel);
		tes.addVertex(toX-sideX, toY-sideY, zLevel);
		tes.addVertex(x-sideX, y-sideY, zLevel);
		tes.draw();
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
	}
}
