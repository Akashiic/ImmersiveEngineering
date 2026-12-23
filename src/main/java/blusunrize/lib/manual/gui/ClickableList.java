package blusunrize.lib.manual.gui;

import blusunrize.lib.manual.ManualEntry;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.Tree.AbstractNode;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.function.Consumer;

/** A list of categories and entries that scrolls */
public class ClickableList extends ManualButton
{
	private final ManualScreen gui;
	private final Consumer<AbstractNode<String, ManualEntry>> handler;
	private final int perPage;
	private List<AbstractNode<String, ManualEntry>> nodes;
	private int offset;
	private int maxOffset;

	ClickableList(ManualScreen gui, int x, int y, int w, int h, List<AbstractNode<String, ManualEntry>> nodes, Consumer<AbstractNode<String, ManualEntry>> handler)
	{
		super(x, y, w, h, "", null);
		this.gui = gui;
		this.handler = handler;
		this.perPage = (h-8)/getLineHeight();
		setEntries(nodes);
	}

	private int getLineHeight()
	{
		return gui.getManual().fontRenderer.FONT_HEIGHT;
	}
	private int getShownLines()
	{
		return Math.min(perPage, nodes.size());
	}

	@Override
	protected void draw(boolean hovered, int mouseX, int mouseY)
	{
		FontRenderer font = gui.getManual().fontRenderer;
		int hoveredLine = hovered?(mouseY-yPosition)/getLineHeight(): -1;
		for(int i = 0; i<getShownLines(); i++)
		{
			AbstractNode<String, ManualEntry> node = nodes.get(offset+i);
			int y = yPosition+i*getLineHeight();
			if(!node.isLeaf())
			{
				GL11.glColor4f(1, 1, 1, 1);
				GL11.glEnable(GL11.GL_BLEND);
				OpenGlHelper.glBlendFunc(770, 771, 1, 0);
				ManualUtils.bindTexture(gui.getManual().texture);
				drawTexturedModalRect(xPosition, y, 11, 226+(i==hoveredLine?20: 0), 5, 10);
			}
			int colour = i==hoveredLine?gui.getManual().getHighlightColour(): gui.getManual().getTextColour();
			font.drawString(ManualUtils.getTitleForNode(node, gui.getManual()), xPosition+(node.isLeaf()?0: 7), y, colour);
		}
		if(maxOffset>0)
		{
			float totalHeight = maxOffset*getLineHeight()+height;
			int top = (int)(offset*getLineHeight()/totalHeight*height);
			int bottom = (int)((offset*getLineHeight()+height)/totalHeight*height);
			drawRect(xPosition+width, yPosition, xPosition+width+8, yPosition+height, 0x1b000000);
			drawRect(xPosition+width+1, yPosition+top, xPosition+width+7, yPosition+bottom, 0x28000000);
		}
	}

	@Override
	public boolean onScroll(int direction)
	{
		int newOffset = Math.max(0, Math.min(maxOffset, offset-direction));
		boolean scrolled = newOffset!=offset;
		offset = newOffset;
		return scrolled;
	}

	@Override
	public void onClick(int mouseX, int mouseY)
	{
		handler.accept(nodes.get(offset+(mouseY-yPosition)/getLineHeight()));
	}

	public void setEntries(List<AbstractNode<String, ManualEntry>> nodes)
	{
		this.nodes = nodes;
		offset = 0;
		maxOffset = Math.max(0, nodes.size()-perPage);
		height = getLineHeight()*getShownLines();
	}

	public int getHeight()
	{
		return height;
	}
}
