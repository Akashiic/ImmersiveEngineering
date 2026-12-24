package blusunrize.lib.manual;

import blusunrize.lib.manual.gui.ManualScreen;
import com.google.common.collect.ImmutableList;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

import java.util.Arrays;
import java.util.List;

/** Large items, in long and short lines by turns */
public class ManualElementItem extends SpecialManualElements
{
	private final List<ItemStack> stacks;
	private final float scale;
	private final int lines;
	private final int longLineLen;
	private final int shortLineLen;
	private final int itemsLastLine;

	public ManualElementItem(ManualInstance manual, ItemStack... stacks)
	{
		this(manual, Arrays.asList(stacks));
	}
	public ManualElementItem(ManualInstance manual, List<ItemStack> stacks)
	{
		super(manual);
		this.stacks = ImmutableList.copyOf(stacks);
		int total = stacks.size();
		scale = total>6?1: total>5?1.25f: total>4?1.5f: 1.75f;
		int maxLine = (int)(8/scale);
		int maxPair = 2*maxLine-1;
		int rest = total%maxPair;
		lines = total/maxPair*2+rest/maxLine+(rest%maxLine>0?1: 0);
		float average = lines==0?1: total/(float)lines;
		longLineLen = MathHelper.ceiling_float_int(average);
		shortLineLen = MathHelper.floor_float(average);
		int inLastLines = total%(longLineLen+shortLineLen);
		itemsLastLine = inLastLines==longLineLen?longLineLen: inLastLines==0?shortLineLen: inLastLines%longLineLen;
	}

	private int getItemSize(int count)
	{
		return (int)(count*18*scale);
	}

	@Override
	public void render(ManualScreen gui, int x, int y, int mouseX, int mouseY)
	{
		highlighted = null;
		GL11.glPushMatrix();
		GL11.glScalef(scale, scale, scale);
		for(int line = 0; line<lines; line++)
		{
			int perLine = Math.min(stacks.size(), line==lines-1?itemsLastLine: line%2==0?longLineLen: shortLineLen);
			int first = line/2*(longLineLen+shortLineLen)+line%2*longLineLen;
			for(int i = 0; i<perLine&&first+i<stacks.size(); i++)
			{
				ItemStack stack = stacks.get(first+i);
				int xx = x+60-perLine*getItemSize(1)/2+getItemSize(i);
				int yy = y+(lines<2?4: 0)+line*getItemSize(1);
				ManualUtils.renderItemStack(stack, (int)(xx/scale), (int)(yy/scale), false);
				if(mouseX>=xx&&mouseX<xx+16*scale&&mouseY>=yy&&mouseY<yy+16*scale)
					highlighted = stack;
			}
		}
		GL11.glPopMatrix();
		renderHighlightedTooltip(gui);
	}

	@Override
	public boolean listForSearch(String searchTag)
	{
		for(ItemStack stack : stacks)
			if(ManualUtils.listStack(searchTag, stack))
				return true;
		return false;
	}

	@Override
	public int getPixelsTaken()
	{
		return lines*getItemSize(1);
	}
}
