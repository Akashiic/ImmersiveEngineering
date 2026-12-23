package blusunrize.lib.manual.gui;

import blusunrize.lib.manual.ManualUtils;

/** The arrows and other small buttons on the texture of the manual */
public class GuiButtonManualNavigation extends ManualButton
{
	/** 0: left, 1: right, 2: down, 3: up, 4: stop, 5: play, 6: show the finished structure */
	public int type;
	private final ManualScreen gui;

	public GuiButtonManualNavigation(ManualScreen gui, int x, int y, int w, int h, int type, Runnable handler)
	{
		super(x, y, type>=4?10: Math.min(type<2?16: 10, w), type>=4?10: Math.min(type<2?10: 16, h), "", handler);
		this.gui = gui;
		this.type = type;
	}

	@Override
	protected void draw(boolean hovered, int mouseX, int mouseY)
	{
		int u;
		int v = 216;
		switch(type)
		{
		case 0:
			u = 0;
			break;
		case 1:
			u = 16-width;
			v += 10;
			break;
		case 2:
			u = 26-width;
			v += 16-height;
			break;
		case 3:
			u = 36-width;
			break;
		default:
			u = type==5?46: 36;
			if(type!=6)
				v += 10;
		}
		ManualUtils.bindTexture(gui.getManual().texture);
		drawTexturedModalRect(xPosition, yPosition, u, hovered?v+20: v, width, height);
	}
}
