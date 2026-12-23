package blusunrize.immersiveengineering.client;

import blusunrize.immersiveengineering.api.tool.IBulletContainer;
import blusunrize.immersiveengineering.common.gui.ContainerRevolver;
import blusunrize.immersiveengineering.common.util.ItemCooldowns;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/** What held tools show on the HUD, and all items on their icon */
public class ItemOverlays
{
	private static float partialTicks = 0;

	static void setPartialTicks(float ticks)
	{
		partialTicks = ticks;
	}

	public static void drawCooldown(ItemStack stack, int x, int y)
	{
		Minecraft mc = Minecraft.getMinecraft();
		float part = mc.thePlayer==null?0: ItemCooldowns.getPart(mc.thePlayer, stack.getItem(), partialTicks);
		if(part <= 0)
			return;
		int top = y+MathHelper.floor_float(16*(1-part)), bottom = top+MathHelper.ceiling_float_int(16*part);
		boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING), depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
		GL11.glPushMatrix();
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setColorRGBA_I(0xffffff, 0x7f);
		tessellator.addVertex(x, bottom, 0);
		tessellator.addVertex(x+16, bottom, 0);
		tessellator.addVertex(x+16, top, 0);
		tessellator.addVertex(x, top, 0);
		tessellator.draw();
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glColor4f(1, 1, 1, 1);
		if(lighting)
			GL11.glEnable(GL11.GL_LIGHTING);
		if(depth)
			GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glPopMatrix();
	}

	/** Draws the cylinder with its cartridges */
	static void drawBullets(ItemStack equipped, ScaledResolution resolution)
	{
		ItemStack[] bullets = ((IBulletContainer)equipped.getItem()).getBullets(equipped);
		GL11.glPushMatrix();
		GL11.glTranslatef(resolution.getScaledWidth()-32-48, resolution.getScaledHeight()-64, 0);
		GL11.glScalef(.5f, .5f, 1);
		drawBullets(bullets);
		GL11.glPopMatrix();
	}
	private static void drawBullets(ItemStack[] bullets)
	{
		int amount = bullets.length;
		GL11.glEnable(GL11.GL_BLEND);
		ClientUtils.bindTexture("immersiveengineering:textures/gui/revolver.png");
		ClientUtils.drawTexturedRect(0, 1, 74, 74, 0/256f, 74/256f, 51/256f, 125/256f);
		if(amount >= 18)
			ClientUtils.drawTexturedRect(47, 1, 103, 74, 74/256f, 177/256f, 51/256f, 125/256f);
		else if(amount > 8)
			ClientUtils.drawTexturedRect(57, 1, 79, 39, 57/256f, 136/256f, 12/256f, 51/256f);

		int[][] slots = ContainerRevolver.slotPositions[amount >= 18?2: amount > 8?1: 0];
		for(int i = 0; i < amount; i++)
		{
			if(bullets[i]==null)
				continue;
			int x, y;
			if(i==0)
			{
				x = 29;
				y = 3;
			}
			else if(i-1 < slots.length)
			{
				x = slots[i-1][0];
				y = slots[i-1][1];
			}
			else
			{
				int rest = i-(slots.length+1);
				x = rest==0?48: rest==1?29: rest==3?2: 10;
				y = rest==1?57: rest==3?30: rest==4?11: 49;
			}
			RenderItem.getInstance().renderItemIntoGUI(ClientUtils.mc().fontRenderer, ClientUtils.mc().renderEngine, bullets[i], x, y);
		}
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL11.GL_BLEND);
	}
}
