package blusunrize.immersiveengineering.client.render;

import java.nio.DoubleBuffer;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import blusunrize.immersiveengineering.client.ClientUtils;

/** Draws items like item frames of newer versions show them: in the middle of a block, and facing the south */
public class MachineItems
{
	private static final RenderBlocks blocks = new RenderBlocks();

	public static void draw(ItemStack stack)
	{
		if(stack==null||stack.getItem()==null)
			return;
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		if(MinecraftForgeClient.getItemRenderer(stack, IItemRenderer.ItemRenderType.ENTITY)!=null)
			drawEntity(stack);
		else if(stack.getItemSpriteNumber()==0&&RenderBlocks.renderItemIn3d(Block.getBlockFromItem(stack.getItem()).getRenderType()))
			drawBlock(stack);
		else
			drawSprites(stack);
		GL11.glPopAttrib();
		GL11.glPopMatrix();
		GL11.glColor4f(1, 1, 1, 1);
		ClientUtils.bindAtlas(0);
	}
	private static void drawBlock(ItemStack stack)
	{
		ClientUtils.bindAtlas(0);
		GL11.glScalef(.5f, .5f, .5f);
		int color = stack.getItem().getColorFromItemStack(stack, 0);
		GL11.glColor3f((color>>16&255)/255f, (color>>8&255)/255f, (color&255)/255f);
		GL11.glRotatef(-90, 0, 1, 0);
		blocks.renderBlockAsItem(Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 1);
	}
	private static void drawSprites(ItemStack stack)
	{
		ClientUtils.bindAtlas(stack.getItemSpriteNumber());
		GL11.glTranslatef(-.5f, -.5f, .03125f);
		for(int pass=0; pass<stack.getItem().getRenderPasses(stack.getItemDamage()); pass++)
		{
			IIcon icon = stack.getItem().getIcon(stack, pass);
			if(icon==null)
				continue;
			int color = stack.getItem().getColorFromItemStack(stack, pass);
			GL11.glColor3f((color>>16&255)/255f, (color>>8&255)/255f, (color&255)/255f);
			ItemRenderer.renderItemIn2D(Tessellator.instance, icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(), icon.getIconWidth(), icon.getIconHeight(), .0625f);
		}
	}
	private static void drawEntity(ItemStack stack)
	{
		ItemStack one = stack.copy();
		one.stackSize = 1;
		EntityItem item = new EntityItem(ClientUtils.mc().theWorld, 0, 0, 0, one);
		item.hoverStart = 0;
		GL11.glTranslatef(0, -.25f, 0);
		GL11.glScalef(2, 2, 2);
		RenderItem.renderInFrame = true;
		RenderManager.instance.renderEntityWithPosYaw(item, 0, 0, 0, 0, 0);
		RenderItem.renderInFrame = false;
	}

	/** Only draws what is above or below a height
	 * @param above whether the upper part shall be left */
	public static void drawPart(ItemStack stack, double height, boolean above)
	{
		DoubleBuffer plane = BufferUtils.createDoubleBuffer(4);
		plane.put(0).put(above?1: -1).put(0).put(above?-height: height).flip();
		GL11.glClipPlane(GL11.GL_CLIP_PLANE0, plane);
		GL11.glEnable(GL11.GL_CLIP_PLANE0);
		draw(stack);
		GL11.glDisable(GL11.GL_CLIP_PLANE0);
	}
}
