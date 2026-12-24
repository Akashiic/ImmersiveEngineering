package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;
import blusunrize.immersiveengineering.common.util.network.MessageTileSync;

/** The settings of a block without items. Changes go to the server, which sends the block again */
public abstract class GuiTile<T extends TileEntityIEBase> extends GuiScreen
{
	protected static final int ORANGE = 0xf78034;
	private static final int TEXT = 0xe0e0e0;

	protected final T tile;
	protected int xSize;
	protected final int ySize;
	protected int guiLeft;
	protected int guiTop;
	private Runnable clicked = null;

	protected GuiTile(T tile, int xSize, int ySize)
	{
		this.tile = tile;
		this.xSize = xSize;
		this.ySize = ySize;
	}

	@Override
	public void initGui()
	{
		super.initGui();
		guiLeft = (width-xSize)/2;
		guiTop = (height-ySize)/2;
		buttonList.clear();
		addButtons();
	}
	protected abstract void addButtons();
	@SuppressWarnings("unchecked")
	protected void add(GuiButton button)
	{
		button.id = buttonList.size();
		buttonList.add(button);
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		if(button instanceof GuiTile.SettingButton && clicked==null)
			clicked = ((GuiTile<?>.SettingButton)button).onClick;
	}

	protected void send(NBTTagCompound message)
	{
		ImmersiveEngineering.packetHandler.sendToServer(new MessageTileSync(tile, message));
	}
	protected void send(String key, int value)
	{
		NBTTagCompound message = new NBTTagCompound();
		message.setInteger(key, value);
		send(message);
	}
	protected void send(String key, boolean value)
	{
		NBTTagCompound message = new NBTTagCompound();
		message.setBoolean(key, value);
		send(message);
	}

	@Override
	public void updateScreen()
	{
		super.updateScreen();
		if(tile.isInvalid() || !mc.thePlayer.isEntityAlive())
			mc.displayGuiScreen(null);
	}
	@Override
	protected void keyTyped(char typed, int key)
	{
		super.keyTyped(typed, key);
		if(key==mc.gameSettings.keyBindInventory.getKeyCode())
		{
			mc.displayGuiScreen(null);
			mc.setIngameFocus();
		}
	}
	@Override
	public boolean doesGuiPauseGame()
	{
		return false;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partial)
	{
		drawDefaultBackground();
		drawBackground(mouseX, mouseY);
		super.drawScreen(mouseX, mouseY, partial);
		SelectBox opened = getOpened();
		if(opened!=null)
		{
			opened.drawButton(mc, mouseX, mouseY);
			return;
		}
		List<String> tooltip = new ArrayList<String>();
		drawForeground(mouseX, mouseY, tooltip);
		for(Object button : buttonList)
			if(button instanceof GuiTile.SettingButton && ((GuiTile<?>.SettingButton)button).isHovered(mouseX, mouseY))
				((GuiTile<?>.SettingButton)button).addTooltip(tooltip);
		if(!tooltip.isEmpty())
		{
			func_146283_a(tooltip, mouseX, mouseY);
			GL11.glDisable(GL11.GL_LIGHTING);
		}
	}
	/** @return the box that shows its options over everything else, or null */
	private SelectBox getOpened()
	{
		for(Object button : buttonList)
			if(button instanceof GuiTile.SelectBox && ((GuiTile<?>.SelectBox)button).opened)
				return (SelectBox)button;
		return null;
	}
	/** Only the opened box can be clicked, and anything else closes it */
	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button)
	{
		SelectBox opened = getOpened();
		if(opened==null)
		{
			super.mouseClicked(mouseX, mouseY, button);
			//Only now, because it can replace the buttons that are gone through before
			Runnable action = clicked;
			clicked = null;
			if(action!=null)
				action.run();
		}
		else if(button==0)
		{
			opened.func_146113_a(mc.getSoundHandler());
			opened.toggle();
		}
	}
	protected void drawBackground(int mouseX, int mouseY)
	{
	}
	protected void drawForeground(int mouseX, int mouseY, List<String> tooltip)
	{
	}

	protected static String translate(String key)
	{
		return StatCollector.translateToLocal(key);
	}
	protected void drawLabel(String key, int x, int y)
	{
		fontRendererObj.drawStringWithShadow(translate(Lib.GUI_CONFIG+key), guiLeft+x, guiTop+y, 0xffffff);
	}
	protected void drawCenteredLabel(String key, int x, int y)
	{
		drawCenteredString(fontRendererObj, translate(Lib.GUI_CONFIG+key), guiLeft+x, guiTop+y, 0xffffff);
	}
	protected void drawSprite(String name, int x, int y, int width, int height)
	{
		mc.getTextureManager().bindTexture(GuiMachine.getTexture("sprites/"+name));
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		func_146110_a(x, y, 0, 0, width, height, width, height);
	}
	/** Draws a texture so that its border keeps its size */
	protected void drawStretched(String name, int x, int y, int width, int height, int textureWidth, int textureHeight, int border)
	{
		mc.getTextureManager().bindTexture(GuiMachine.getTexture("sprites/"+name));
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		int[] toX = {0, border, width-border, width}, toY = {0, border, height-border, height};
		int[] u = {0, border, textureWidth-border, textureWidth}, v = {0, border, textureHeight-border, textureHeight};
		Tessellator tes = Tessellator.instance;
		tes.startDrawingQuads();
		for(int i=0; i<3; i++)
			for(int j=0; j<3; j++)
			{
				double u0 = u[i]/(double)textureWidth, u1 = u[i+1]/(double)textureWidth, v0 = v[j]/(double)textureHeight, v1 = v[j+1]/(double)textureHeight;
				tes.addVertexWithUV(x+toX[i], y+toY[j+1], zLevel, u0, v1);
				tes.addVertexWithUV(x+toX[i+1], y+toY[j+1], zLevel, u1, v1);
				tes.addVertexWithUV(x+toX[i+1], y+toY[j], zLevel, u1, v0);
				tes.addVertexWithUV(x+toX[i], y+toY[j], zLevel, u0, v0);
			}
		tes.draw();
	}

	/** Looks like a texture and does something when it is clicked */
	protected class SettingButton extends GuiButton
	{
		private final Supplier<String> sprite;
		Runnable onClick;

		protected SettingButton(int x, int y, int width, int height, Supplier<String> sprite, Runnable onClick)
		{
			super(0, guiLeft+x, guiTop+y, width, height, "");
			this.sprite = sprite;
			this.onClick = onClick;
		}
		boolean isHovered(int mouseX, int mouseY)
		{
			return visible && mouseX>=xPosition && mouseY>=yPosition && mouseX<xPosition+width && mouseY<yPosition+height;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			if(visible)
				drawSprite(sprite.get(), xPosition, yPosition, width, height);
		}
		protected void addTooltip(List<String> tooltip)
		{
		}
	}

	private class ColourButton extends SettingButton
	{
		private final int colour;
		private final IntSupplier selected;
		private final String label;

		ColourButton(int x, int y, int colour, IntSupplier selected, String label, Runnable onClick)
		{
			super(x, y, 12, 12, () -> "redstone_configuration/color_"+(selected.getAsInt()==colour), onClick);
			this.colour = colour;
			this.selected = selected;
			this.label = label;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			super.drawButton(mc, mouseX, mouseY);
			int shown = RedstoneChannels.getTextColour(colour);
			if(selected.getAsInt()!=colour)
				shown = (shown>>16&255)*3/5<<16|(shown>>8&255)*3/5<<8|(shown&255)*3/5;
			drawRect(xPosition+3, yPosition+3, xPosition+9, yPosition+9, 0xff000000|shown);
			GL11.glColor4f(1, 1, 1, 1);
		}
		@Override
		protected void addTooltip(List<String> tooltip)
		{
			tooltip.add(translate(Lib.GUI_CONFIG+label));
			tooltip.add(EnumChatFormatting.GRAY+RedstoneChannels.getName(colour));
		}
	}
	protected void addColours(int x, int y, IntSupplier selected, String label, IntConsumer onSelected)
	{
		for(int i=0; i<16; i++)
		{
			int colour = i;
			add(new ColourButton(x+i%4*14, y+i/4*14, colour, selected, label, () -> onSelected.accept(colour)));
		}
	}

	protected class Checkbox extends SettingButton
	{
		private final BooleanSupplier state;
		private final String label;

		protected Checkbox(int x, int y, String label, BooleanSupplier state, Runnable onClick)
		{
			super(x, y, 8, 8, () -> "hud/checkbox", onClick);
			this.state = state;
			this.label = label;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			super.drawButton(mc, mouseX, mouseY);
			int colour = isHovered(mouseX, mouseY)?ORANGE: TEXT;
			fontRendererObj.drawString(translate(Lib.GUI_CONFIG+label), xPosition+width+1, yPosition+height/2-3, colour);
			if(state.getAsBoolean())
				drawCenteredString(fontRendererObj, "\u2714", xPosition+width/2, yPosition-2, colour);
		}
	}

	protected class Slider extends GuiButton
	{
		private final int min;
		private final int max;
		private final IntFunction<String> text;
		private final IntConsumer onChanged;
		private int value;
		private boolean dragged = false;

		protected Slider(int x, int y, int width, int min, int max, int value, IntFunction<String> text, IntConsumer onChanged)
		{
			super(0, guiLeft+x, guiTop+y, width, 8, "");
			this.min = min;
			this.max = max;
			this.value = value;
			this.text = text;
			this.onChanged = onChanged;
		}
		private void slideTo(int mouseX)
		{
			float part = MathHelper.clamp_float((mouseX-xPosition-4)/(float)(width-8), 0, 1);
			int next = min+Math.round(part*(max-min));
			if(next==value)
				return;
			value = next;
			onChanged.accept(value);
		}
		@Override
		public boolean mousePressed(Minecraft mc, int mouseX, int mouseY)
		{
			if(!super.mousePressed(mc, mouseX, mouseY))
				return false;
			dragged = true;
			slideTo(mouseX);
			return true;
		}
		@Override
		public void mouseReleased(int mouseX, int mouseY)
		{
			dragged = false;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			if(dragged)
				slideTo(mouseX);
			boolean hovered = mouseX>=xPosition && mouseY>=yPosition && mouseX<xPosition+width && mouseY<yPosition+height;
			drawSprite("slider_horizontal/left", xPosition, yPosition, 4, height);
			drawSprite("slider_horizontal/right", xPosition+width-4, yPosition, 4, height);
			for(int i=0; i<width-8; i+=2)
				drawSprite("slider_horizontal/center", xPosition+4+i, yPosition, 2, height);
			drawSprite("slider_horizontal/slider", xPosition+(int)((value-min)/(float)(max-min)*(width-2)), yPosition, 4, 8);
			drawCenteredString(fontRendererObj, text.apply(value), xPosition+width/2, yPosition-10+height/2-3, hovered?0xffffa0: TEXT);
		}
	}

	/** Shows one of several names, or all of them after a click */
	protected class SelectBox extends SettingButton
	{
		private static final int CLOSED_HEIGHT = 16;
		private static final int BUTTON_WIDTH = 10;

		private final String[] options;
		private final IntSupplier selected;
		private final IntConsumer onSelected;
		private boolean opened = false;

		protected SelectBox(int x, int y, int minWidth, String[] options, IntSupplier selected, IntConsumer onSelected)
		{
			super(x, y, 0, CLOSED_HEIGHT, null, null);
			this.options = options;
			this.selected = selected;
			this.onSelected = onSelected;
			this.width = 20+minWidth;
			for(String option : options)
				this.width = Math.max(width, 20+fontRendererObj.getStringWidth(option));
			this.onClick = this::toggle;
		}
		private int getHighlighted(int mouseX, int mouseY)
		{
			int line = Math.floorDiv(mouseY-yPosition-8, fontRendererObj.FONT_HEIGHT);
			return mouseX>=xPosition && mouseX<=xPosition+width-BUTTON_WIDTH && line>=0 && line<options.length?line: -1;
		}
		private void toggle()
		{
			if(opened)
			{
				int clicked = getHighlighted(Mouse.getEventX()*GuiTile.this.width/mc.displayWidth, GuiTile.this.height-Mouse.getEventY()*GuiTile.this.height/mc.displayHeight-1);
				if(clicked>=0)
					onSelected.accept(clicked);
			}
			opened = !opened;
			height = CLOSED_HEIGHT+(opened?options.length*fontRendererObj.FONT_HEIGHT: 0);
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			boolean hovered = isHovered(mouseX, mouseY);
			drawSprite("machine_interface/select_button", xPosition+width-BUTTON_WIDTH, yPosition, BUTTON_WIDTH, CLOSED_HEIGHT);
			drawStretched("machine_interface/select_box", xPosition, yPosition, width-BUTTON_WIDTH, opened?options.length*fontRendererObj.FONT_HEIGHT+10: CLOSED_HEIGHT, 14, 16, 5);
			if(!opened)
				fontRendererObj.drawString(options[selected.getAsInt()], xPosition+4, yPosition+4, hovered?ORANGE: 0x555555);
			else
				for(int i=0; i<options.length; i++)
					fontRendererObj.drawString(options[i], xPosition+4, yPosition+8+i*fontRendererObj.FONT_HEIGHT, hovered&&getHighlighted(mouseX, mouseY)==i?ORANGE: 0x555555);
		}
	}
}
