package blusunrize.lib.manual.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

/** A button that knows what it does */
public abstract class ManualButton extends GuiButton
{
	private final Runnable handler;

	protected ManualButton(int x, int y, int w, int h, String text, Runnable handler)
	{
		super(0, x, y, w, h, text);
		this.handler = handler;
	}

	/** @return whether a click at this position reaches the button */
	public boolean isAt(int mouseX, int mouseY)
	{
		return visible&&enabled&&mouseX>=xPosition&&mouseX<xPosition+width&&mouseY>=yPosition&&mouseY<yPosition+height;
	}

	public void onClick(int mouseX, int mouseY)
	{
		handler.run();
	}

	/** @return whether it took the scrolling */
	public boolean onScroll(int direction)
	{
		return false;
	}

	@Override
	public void drawButton(Minecraft mc, int mouseX, int mouseY)
	{
		if(!visible)
			return;
		field_146123_n = isAt(mouseX, mouseY);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		draw(field_146123_n, mouseX, mouseY);
		GL11.glColor4f(1, 1, 1, 1);
	}

	protected abstract void draw(boolean hovered, int mouseX, int mouseY);
}
