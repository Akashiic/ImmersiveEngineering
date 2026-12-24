package blusunrize.immersiveengineering.client.gui;

import blusunrize.immersiveengineering.api.tool.IConfigurableTool;
import blusunrize.immersiveengineering.api.tool.IConfigurableTool.ToolConfigBoolean;
import blusunrize.immersiveengineering.api.tool.IConfigurableTool.ToolConfigFloat;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.function.Consumer;

/** The settings of a tool in the workbench or maintenance kit */
class ToolOptions
{
	private static final int TEXT = 0xe0e0e0;
	private static final int ORANGE = 0xf78034;
	private static final int YELLOW = 0xffffa0;
	private static final int SLIDER_WIDTH = 80;

	private final ItemStack stack;
	private final Consumer<NBTTagCompound> send;
	private NBTTagCompound lastMessage;

	/** @param send gets each setting that is changed, for the server */
	private ToolOptions(ItemStack stack, Consumer<NBTTagCompound> send)
	{
		this.stack = stack;
		this.send = send;
	}

	static void add(List<GuiButton> buttons, ItemStack stack, int left, int top, Consumer<NBTTagCompound> send)
	{
		if(stack==null||!(stack.getItem() instanceof IConfigurableTool))
			return;
		IConfigurableTool tool = (IConfigurableTool)stack.getItem();
		ToolOptions options = new ToolOptions(stack, send);
		ToolConfigBoolean[] switches = tool.getBooleanOptions(stack);
		if(switches!=null)
			for(ToolConfigBoolean option : switches)
				buttons.add(options.new Checkbox(left+option.x, top+option.y, option.name, tool.fomatConfigName(stack, option), option.value));
		ToolConfigFloat[] sliders = tool.getFloatOptions(stack);
		if(sliders!=null)
			for(ToolConfigFloat option : sliders)
				buttons.add(options.new Slider(left+option.x, top+option.y, tool.fomatConfigName(stack, option), option));
	}

	private void change(NBTTagCompound message)
	{
		if(message.equals(lastMessage))
			return;
		lastMessage = message;
		TileEntityModWorkbench.applyConfig(stack, message);
		send.accept(message);
	}
	private static void drawSprite(String name, int x, int y, int width, int height)
	{
		ClientUtils.bindTexture("immersiveengineering:textures/gui/sprites/"+name+".png");
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glColor4f(1, 1, 1, 1);
		GuiButton.func_146110_a(x, y, 0, 0, width, height, width, height);
	}

	private class Checkbox extends GuiButton
	{
		private final String option;
		private boolean value;

		Checkbox(int x, int y, String option, String text, boolean value)
		{
			super(0, x, y, 8, 8, text);
			this.option = option;
			this.value = value;
		}
		@Override
		public boolean mousePressed(Minecraft mc, int mouseX, int mouseY)
		{
			if(!super.mousePressed(mc, mouseX, mouseY))
				return false;
			value = !value;
			NBTTagCompound message = new NBTTagCompound();
			message.setBoolean(option, value);
			change(message);
			return true;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			boolean hovered = mouseX >= xPosition&&mouseY >= yPosition&&mouseX < xPosition+width&&mouseY < yPosition+height;
			int colour = hovered?ORANGE: TEXT;
			drawSprite("hud/checkbox", xPosition, yPosition, width, height);
			mc.fontRenderer.drawString(displayString, xPosition+width+1, yPosition+height/2-3, colour);
			if(value)
				drawCenteredString(mc.fontRenderer, "\u2714", xPosition+width/2, yPosition-2, colour);
			GL11.glColor4f(1, 1, 1, 1);
		}
	}

	private class Slider extends GuiButton
	{
		private final ToolConfigFloat option;
		private int value;
		private boolean dragged = false;

		Slider(int x, int y, String text, ToolConfigFloat option)
		{
			super(0, x, y, SLIDER_WIDTH, 8, text);
			this.option = option;
			this.value = Math.round(option.value*100);
		}
		private float getMin()
		{
			return option.min*100;
		}
		private float getRange()
		{
			return (option.max-option.min)*100;
		}
		private void slideTo(int mouseX)
		{
			int next = Math.round(getMin()+MathHelper.clamp_float((mouseX-xPosition-4)/(float)(width-8), 0, 1)*getRange());
			if(next==value)
				return;
			value = next;
			NBTTagCompound message = new NBTTagCompound();
			message.setFloat(option.name, value/100f);
			change(message);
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
			boolean hovered = mouseX >= xPosition&&mouseY >= yPosition&&mouseX < xPosition+width&&mouseY < yPosition+height;
			drawSprite("slider_horizontal/left", xPosition, yPosition, 4, height);
			drawSprite("slider_horizontal/right", xPosition+width-4, yPosition, 4, height);
			for(int i = 0; i < width-8; i += 2)
				drawSprite("slider_horizontal/center", xPosition+4+i, yPosition, 2, height);
			drawSprite("slider_horizontal/slider", xPosition+(int)((value-getMin())/getRange()*(width-2)), yPosition, 4, 8);
			drawCenteredString(mc.fontRenderer, displayString+" "+value+"%", xPosition+width/2, yPosition-10+height/2-3, hovered?YELLOW: TEXT);
			GL11.glColor4f(1, 1, 1, 1);
		}
	}
}
