package blusunrize.lib.manual.gui;

import net.minecraft.client.gui.FontRenderer;
import org.lwjgl.opengl.GL11;

/** A flat button with text */
public class GuiButtonManual extends ManualButton
{
	private final ManualScreen gui;
	private int[] colour = {0x33000000, 0x33cb7f32};
	private int[] textColour = {0xffe0e0e0, 0xffffffa0};

	public GuiButtonManual(ManualScreen gui, int x, int y, int w, int h, String text, Runnable handler)
	{
		super(x, y, w, h, text, handler);
		this.gui = gui;
	}

	public GuiButtonManual setColour(int normal, int hovered)
	{
		colour = new int[]{normal, hovered};
		return this;
	}
	public GuiButtonManual setTextColour(int normal, int hovered)
	{
		textColour = new int[]{normal, hovered};
		return this;
	}

	@Override
	protected void draw(boolean hovered, int mouseX, int mouseY)
	{
		drawRect(xPosition, yPosition, xPosition+width, yPosition+height, colour[hovered?1: 0]);
		GL11.glEnable(GL11.GL_BLEND);
		FontRenderer font = gui.getManual().fontRenderer;
		font.drawStringWithShadow(displayString, xPosition+width/2-font.getStringWidth(displayString)/2, yPosition+height/2-font.FONT_HEIGHT/2, textColour[hovered?1: 0]);
	}
}
