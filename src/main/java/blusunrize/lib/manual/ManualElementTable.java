package blusunrize.lib.manual;

import blusunrize.lib.manual.gui.ManualButton;
import blusunrize.lib.manual.gui.ManualScreen;
import com.google.common.base.Preconditions;
import net.minecraft.client.gui.Gui;
import org.lwjgl.opengl.GL11;

import java.util.List;

/** Rows of text with lines between the columns */
public class ManualElementTable extends SpecialManualElements
{
	private static final int WIDTH = 120;

	private final String[][] table;
	private final boolean horizontalBars;
	/** Where each column begins; null until it is known */
	private int[] columns;
	private int height;

	public ManualElementTable(ManualInstance manual, String[][] table, boolean horizontalBars)
	{
		super(manual);
		this.table = Preconditions.checkNotNull(table);
		this.horizontalBars = horizontalBars;
	}

	@Override
	public void onOpened(ManualScreen gui, int x, int y, List<ManualButton> pageButtons)
	{
		super.onOpened(gui, x, y, pageButtons);
		recalculateLayout();
	}

	@Override
	public void render(ManualScreen gui, int x, int y, int mouseX, int mouseY)
	{
		int colour = manual.getHighlightColour()|0xff000000;
		int lineHeight = manual.fontRenderer.FONT_HEIGHT;
		Gui.drawRect(x, y-2, x+WIDTH, y-1, colour);
		int yy = y;
		for(String[] row : table)
		{
			int lines = 0;
			for(int i = 0; i<row.length; i++)
			{
				List<String> text = splitCell(row, i);
				ManualUtils.drawLines(manual.fontRenderer, text, x+columns[i], yy, manual.getTextColour());
				lines = Math.max(lines, text.size());
			}
			if(horizontalBars)
			{
				GL11.glPushMatrix();
				GL11.glScalef(1, .5f, 1);
				int bar = (yy+lines*lineHeight)*2;
				Gui.drawRect(x, bar, x+WIDTH, bar+1, manual.getTextColour()|0xff000000);
				GL11.glPopMatrix();
			}
			yy += lines*(lineHeight+1);
		}
		for(int i = 1; i<columns.length; i++)
			Gui.drawRect(x+columns[i]-4, y-4, x+columns[i]-3, yy, colour);
	}

	@SuppressWarnings("unchecked")
	private List<String> splitCell(String[] row, int column)
	{
		return manual.fontRenderer.listFormattedStringToWidth(row[column], Math.max(10, WIDTH-columns[column]));
	}

	private void recalculateLayout()
	{
		int count = 2;
		for(String[] row : table)
			count = Math.max(count, row.length);
		columns = new int[count];
		for(int i = 1; i<count; i++)
		{
			int width = 0;
			for(String[] row : table)
				if(row.length>i)
					width = Math.max(width, manual.fontRenderer.getStringWidth(row[i-1]));
			columns[i] = columns[i-1]+width+8;
		}
		height = 0;
		for(String[] row : table)
		{
			int lines = 0;
			for(int i = 0; i<row.length; i++)
				lines = Math.max(lines, splitCell(row, i).size());
			height += lines*(manual.fontRenderer.FONT_HEIGHT+1);
		}
	}

	@Override
	public int getPixelsTaken()
	{
		if(columns==null)
			recalculateLayout();
		return height;
	}

	@Override
	public boolean isAbove()
	{
		return false;
	}
}
