package blusunrize.immersiveengineering.client.gui;

import net.minecraft.client.gui.Gui;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import org.lwjgl.opengl.GL11;

/** Lines to choose from, with a slider if there are too many */
public class GuiTextList
{
	private static final int SLIDER_WIDTH = 6;

	/** Draws a texture of the GUI: its name, x, y, width, height */
	public interface SpriteDrawer
	{
		void draw(String name, int x, int y, int width, int height);
	}

	private final int x;
	private final int y;
	private final int width;
	private final int height;
	private final int paddingX;
	private final int colour;
	private final int colourHovered;
	private int offset;
	/** The line that is marked, or -1 */
	public int selected = -1;
	public boolean shadow = false;
	private int hovered = -1;
	private long hoveredSince;

	public GuiTextList(int x, int y, int width, int height, int paddingX, int colour, int colourHovered)
	{
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.paddingX = paddingX;
		this.colour = colour;
		this.colourHovered = colourHovered;
	}

	private int getMaxOffset(FontRenderer font, int lines)
	{
		return Math.max(0, lines-height/font.FONT_HEIGHT);
	}
	private boolean isInside(int mouseX, int mouseY)
	{
		return mouseX>=x&&mouseX<x+width&&mouseY>=y&&mouseY<y+height;
	}
	/** @return the number of the line there, or -1 */
	public int getLineAt(FontRenderer font, int mouseX, int mouseY, int lines)
	{
		int line = (mouseY-y)/font.FONT_HEIGHT;
		return isInside(mouseX, mouseY)&&line<height/font.FONT_HEIGHT&&line+offset<lines?line+offset: -1;
	}
	/** @param wheel as the mouse tells it: positive for up */
	public void scroll(int wheel)
	{
		offset += wheel>0?-1: wheel<0?1: 0;
	}

	public void draw(FontRenderer font, List<String> lines, int mouseX, int mouseY, SpriteDrawer sprites)
	{
		int maxOffset = getMaxOffset(font, lines.size());
		offset = Math.max(0, Math.min(offset, maxOffset));
		if(maxOffset>0)
			drawSlider(font, maxOffset, sprites);
		int hoveredNow = getLineAt(font, mouseX, mouseY, lines.size());
		if(hoveredNow!=hovered)
		{
			hovered = hoveredNow;
			hoveredSince = Minecraft.getSystemTime();
		}
		int space = width-2*paddingX-(maxOffset>0?SLIDER_WIDTH: 0);
		for(int i=0; i<height/font.FONT_HEIGHT&&i+offset<lines.size(); i++)
		{
			String line = lines.get(i+offset);
			boolean isHovered = i+offset==hovered;
			if(font.getStringWidth(line)>space)
			{
				//One that is too long moves along after a while
				long time = Minecraft.getSystemTime()-hoveredSince;
				if(isHovered&&time>350)
				{
					int start = (int)(time/170%line.length());
					line = line.substring(start)+" "+line.substring(0, start);
				}
				line = font.trimStringToWidth(line, space);
			}
			if(i+offset==selected)
			{
				Gui.drawRect(x, y+i*font.FONT_HEIGHT-1, x+width-(maxOffset>0?SLIDER_WIDTH: 0), y+(i+1)*font.FONT_HEIGHT-1, 0x88000000|colourHovered);
				GL11.glEnable(GL11.GL_BLEND);
			}
			font.drawString(line, x+paddingX, y+i*font.FONT_HEIGHT, isHovered?colourHovered: colour, shadow);
		}
	}
	private void drawSlider(FontRenderer font, int maxOffset, SpriteDrawer sprites)
	{
		int left = x+width-SLIDER_WIDTH;
		GL11.glColor4f(1, 1, 1, 1);
		sprites.draw("slider_vertical/top", left, y, 6, 4);
		sprites.draw("slider_vertical/bottom", left, y+height-4, 6, 4);
		for(int i=0; i<height-8; i += 2)
			sprites.draw("slider_vertical/center", left, y+4+i, 6, 2);
		int size = Math.max(6, height-maxOffset*font.FONT_HEIGHT);
		int top = y+(height-size)*offset/maxOffset;
		sprites.draw("slider_vertical/button_top", left+1, top+1, 4, 2);
		sprites.draw("slider_vertical/button_bottom", left+1, top+size-4, 4, 3);
		for(int i=0; i<size-7; i++)
			sprites.draw("slider_vertical/button_center", left+1, top+3+i, 4, 1);
	}
}
