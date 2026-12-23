package blusunrize.immersiveengineering.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.google.common.base.Strings;

import blusunrize.immersiveengineering.api.tool.IBulletContainer;
import blusunrize.immersiveengineering.common.util.inventory.CrateVariant;
import blusunrize.immersiveengineering.common.items.ItemToolbox;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Utils;

/** What the tooltip of an item shows below its name: the drum of a revolver, or what a container holds */
public abstract class TooltipPicture
{
	/** Fonts don't draw it */
	private static final String MARK = "\u00a7r\u00a7z";
	private static final int LINE = 10, SPACE = 4;

	public final int width;
	public final int height;

	private TooltipPicture(int width, int height)
	{
		this.width = width;
		this.height = height;
	}

	/** @return null for an item without a picture */
	public static TooltipPicture of(ItemStack stack)
	{
		if(stack==null)
			return null;
		if(stack.getItem() instanceof IBulletContainer)
			return new Drum(((IBulletContainer)stack.getItem()).getBullets(stack));
		ItemStack[] slots = null;
		if(stack.getItem() instanceof ItemToolbox)
			slots = ((ItemToolbox)stack.getItem()).getContainedItems(stack);
		else if(ItemNBTHelper.hasKey(stack, "inventory")&&stack.getItem().delegate.name().startsWith("ImmersiveEngineering:"))
			slots = Utils.readInventory(stack.getTagCompound().getTagList("inventory", 10), CrateVariant.SLOTS);
		if(slots==null)
			return null;
		List<ItemStack> contents = new ArrayList<ItemStack>();
		for(ItemStack content : slots)
			if(content!=null)
				contents.add(content);
		return contents.isEmpty()?null: new Contents(contents);
	}

	/** Makes space for the picture in a tooltip that only consists of text */
	public void addSpace(List<String> lines)
	{
		String wide = MARK+Strings.repeat(" ", MathHelper.ceiling_float_int(width/(float)SPACE));
		int at = Math.min(1, lines.size());
		lines.add(at, wide);
		for(int covered = LINE; covered < height; covered += LINE)
			lines.add(at+1, "");
	}
	public static boolean isSpace(String line)
	{
		return line.contains(MARK);
	}

	/** Draws it above everything else, and leaves everything ready for text */
	public void draw(int x, int y)
	{
		RenderItem items = RenderItem.getInstance();
		float level = items.zLevel;
		items.zLevel = 300;
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y, 0);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		drawPicture();
		GL11.glPopMatrix();
		items.zLevel = level;
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glColor4f(1, 1, 1, 1);
	}
	protected abstract void drawPicture();

	private static class Drum extends TooltipPicture
	{
		private final ItemStack[] bullets;

		private Drum(ItemStack[] bullets)
		{
			super(40, 40);
			this.bullets = bullets;
		}
		@Override
		protected void drawPicture()
		{
			GL11.glColor4f(1, 1, 1, 1);
			GL11.glScalef(.5f, .5f, 1);
			RenderHelper.enableGUIStandardItemLighting();
			GL11.glDisable(GL11.GL_LIGHTING);
			ItemOverlays.drawBullets(bullets);
		}
	}

	private static class Contents extends TooltipPicture
	{
		private static final int SLOT_WIDTH = 18, SLOT_HEIGHT = 20;

		private final List<ItemStack> contents;
		private final int columns;
		private final int rows;
		private final boolean full;

		private Contents(List<ItemStack> contents)
		{
			this(contents, Math.max(2, MathHelper.ceiling_double_int(Math.sqrt(contents.size()+1))));
		}
		private Contents(List<ItemStack> contents, int columns)
		{
			super(columns*SLOT_WIDTH+2, (contents.size()+columns)/columns*SLOT_HEIGHT+6);
			this.contents = contents;
			this.columns = columns;
			this.rows = (contents.size()+columns)/columns;
			float stacks = 0;
			for(ItemStack content : contents)
				stacks += content.stackSize/(float)content.getMaxStackSize();
			this.full = stacks > .999f;
		}

		private static void fill(int x, int y, int width, int height, int colour)
		{
			ClientUtils.drawColouredRect(x, y, width, height, 0xff000000|colour);
		}
		private static void drawSlot(int x, int y, int colour, int corner)
		{
			fill(x, y, SLOT_WIDTH, SLOT_WIDTH, 0x373737);
			fill(x+1, y+1, SLOT_WIDTH-1, SLOT_WIDTH-1, 0xffffff);
			fill(x+1, y+1, SLOT_WIDTH-2, SLOT_WIDTH-2, colour);
			fill(x+SLOT_WIDTH-1, y, 1, 1, corner);
			fill(x, y+SLOT_WIDTH-1, 1, 1, corner);
		}

		@Override
		protected void drawPicture()
		{
			fill(0, 0, columns*SLOT_WIDTH+2, rows*SLOT_HEIGHT+2, 0xc6c6c6);
			for(int i = 0; i < columns*rows; i++)
			{
				int x = 1+i%columns*SLOT_WIDTH, y = 1+i/columns*SLOT_HEIGHT;
				boolean blocked = i >= contents.size()&&full;
				drawSlot(x, y, blocked?0x686868: 0x8b8b8b, 0x8b8b8b);
				if(blocked)
					for(int j = 0; j < 12; j++)
					{
						fill(x+3+j, y+3+j, 1, 1, 0x373737);
						fill(x+14-j, y+3+j, 1, 1, 0x373737);
					}
			}
			Minecraft mc = ClientUtils.mc();
			for(int i = 0; i < contents.size(); i++)
			{
				int x = 2+i%columns*SLOT_WIDTH, y = 2+i/columns*SLOT_HEIGHT;
				ItemStack stack = contents.get(i);
				FontRenderer font = stack.getItem().getFontRenderer(stack);
				GL11.glColor4f(1, 1, 1, 1);
				RenderHelper.enableGUIStandardItemLighting();
				GL11.glEnable(GL11.GL_DEPTH_TEST);
				RenderItem.getInstance().renderItemAndEffectIntoGUI(mc.fontRenderer, mc.renderEngine, stack, x, y);
				RenderItem.getInstance().renderItemOverlayIntoGUI(font==null?mc.fontRenderer: font, mc.renderEngine, stack, x, y);
				RenderHelper.disableStandardItemLighting();
				GL11.glDisable(GL11.GL_LIGHTING);
				GL11.glDisable(GL11.GL_DEPTH_TEST);
			}
			GL11.glColorMask(true, true, true, false);
			ClientUtils.drawColouredRect(2, 2, 16, 16, 0x80ffffff);
			GL11.glColorMask(true, true, true, true);
		}
	}
}
