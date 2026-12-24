package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityRadioTower;
import blusunrize.immersiveengineering.common.gui.ContainerRadioTower;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;

public class GuiRadioTower extends GuiMachine<TileEntityRadioTower>
{
	private static final int SLIDER_X = 20;
	private static final int SLIDER_WIDTH = 180;

	public GuiRadioTower(TileEntityRadioTower machine)
	{
		super(new ContainerRadioTower(machine), "radio_tower");
		this.xSize = 240;
		this.ySize = 150;
		addEnergy(machine.energyStorage, 221, 10);
	}
	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		buttonList.clear();
		for(int i=0; i<16; i++)
			buttonList.add(new SaveButton(i));
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		if(isShiftKeyDown())
		{
			setFrequency(machine.savedFrequencies[button.id]);
			return;
		}
		machine.savedFrequencies[button.id] = machine.frequency;
		NBTTagCompound message = new NBTTagCompound();
		message.setIntArray("savedFrequencies", machine.savedFrequencies);
		sendToServer(message);
	}

	private void setFrequency(int frequency)
	{
		machine.frequency = MathHelper.clamp_int(frequency, TileEntityRadioTower.FREQUENCY_MIN, TileEntityRadioTower.FREQUENCY_MAX);
		NBTTagCompound message = new NBTTagCompound();
		message.setInteger("frequency", machine.frequency);
		sendToServer(message);
	}
	private static int toOffset(int frequency)
	{
		return Math.round((frequency-TileEntityRadioTower.FREQUENCY_MIN)*SLIDER_WIDTH/(float)(TileEntityRadioTower.FREQUENCY_MAX-TileEntityRadioTower.FREQUENCY_MIN));
	}
	private void slideTo(int mouseX)
	{
		float part = (mouseX-guiLeft-SLIDER_X)/(float)SLIDER_WIDTH;
		setFrequency(Math.round(TileEntityRadioTower.FREQUENCY_MIN+part*(TileEntityRadioTower.FREQUENCY_MAX-TileEntityRadioTower.FREQUENCY_MIN)));
	}
	private boolean isAtSlider(int mouseX, int mouseY)
	{
		return isMouseIn(mouseX, mouseY, 8, 8, 204, 48);
	}
	private boolean dragged = false;
	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button)
	{
		super.mouseClicked(mouseX, mouseY, button);
		dragged = button==0 && isAtSlider(mouseX, mouseY);
		if(dragged)
			slideTo(mouseX);
	}
	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int button, long time)
	{
		super.mouseClickMove(mouseX, mouseY, button, time);
		if(dragged && button==0)
			slideTo(mouseX);
	}
	@Override
	public void handleMouseInput()
	{
		super.handleMouseInput();
		int wheel = Mouse.getEventDWheel();
		if(wheel!=0 && isAtSlider(Mouse.getEventX()*width/mc.displayWidth, height-Mouse.getEventY()*height/mc.displayHeight-1))
			setFrequency(machine.frequency+(wheel>0?1: -1));
	}

	@Override
	protected void drawBackground()
	{
		int mouseX = Mouse.getX()*width/mc.displayWidth;
		int mouseY = height-Mouse.getY()*height/mc.displayHeight-1;
		boolean hovered = isAtSlider(mouseX, mouseY);
		int x = guiLeft+SLIDER_X, y = guiTop+8;
		drawTexturedModalRect(guiLeft+8, y, 0, 150, 204, 48);
		if(hovered)
			drawTexturedModalRect(guiLeft+8, y, 0, 198, 204, 32);
		drawTexturedModalRect(x+toOffset(machine.frequency)-1, y+19, hovered?243: 240, 0, 3, 6);
		for(int step=TileEntityRadioTower.FREQUENCY_MIN; step<=TileEntityRadioTower.FREQUENCY_MAX; step += 64)
		{
			drawCenteredString(fontRendererObj, String.valueOf(step), x+toOffset(step), y+4, 0xffffff);
			drawRect(x+toOffset(step), y+fontRendererObj.FONT_HEIGHT+4, x+toOffset(step)+1, y+fontRendererObj.FONT_HEIGHT+8, 0xffffffff);
		}
		drawCenteredString(fontRendererObj, translate("khz", machine.frequency), guiLeft+108, y+34, 0xffffff);
		drawCenteredString(fontRendererObj, translate("range_m", String.format("%,d", machine.range*16)), guiLeft+202, guiTop+130, 0xffffff);
		for(int i=0; i+1<machine.nearbyTowers.length; i += 2)
		{
			int towerX = guiLeft+202+(int)Math.ceil(machine.nearbyTowers[i]/1000d*25);
			int towerY = guiTop+96+(int)Math.ceil(machine.nearbyTowers[i+1]/1000d*25);
			drawRect(towerX, towerY, towerX+1, towerY+1, 0xffffffff);
		}
		GL11.glColor4f(1, 1, 1, 1);
		bindTexture();
	}
	private static String translate(String key, Object... arguments)
	{
		return StatCollector.translateToLocalFormatted(Lib.GUI_CONFIG+"radio_tower."+key, arguments);
	}
	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
	{
		fontRendererObj.drawString(translate("saved_frequencies"), 14, 61, 0x2d1a00);
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		if(isMouseIn(mouseX, mouseY, 78, 40, 64, 16))
			tooltip.add(translate("frequency"));
		if(isMouseIn(mouseX, mouseY, 175, 126, 55, 16))
			tooltip.add(translate("range"));
		for(Object button : buttonList)
			if(((SaveButton)button).func_146115_a())
			{
				int colour = ((SaveButton)button).id;
				tooltip.add(RedstoneChannels.getName(colour));
				tooltip.add(EnumChatFormatting.GRAY+translate("khz", machine.savedFrequencies[colour]));
				tooltip.add(EnumChatFormatting.DARK_GRAY+translate("save"));
				tooltip.add(EnumChatFormatting.DARK_GRAY+translate("load"));
			}
	}

	private class SaveButton extends SpriteButton
	{
		SaveButton(int colour)
		{
			super(colour, 12+colour%8*20, 78+colour/8*22, 17, 17, () -> "radio_tower/save", () -> "radio_tower/save_hovered");
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			field_146123_n = mouseX>=xPosition && mouseY>=yPosition && mouseX<xPosition+width && mouseY<yPosition+height;
			super.drawButton(mc, mouseX, mouseY);
			int colour = RedstoneChannels.getColour(id);
			GL11.glColor4f((colour>>16&255)/255f, (colour>>8&255)/255f, (colour&255)/255f, 1);
			drawSprite("radio_tower/save_color", xPosition, yPosition, width, height);
			GL11.glColor4f(1, 1, 1, 1);
		}
	}
}
