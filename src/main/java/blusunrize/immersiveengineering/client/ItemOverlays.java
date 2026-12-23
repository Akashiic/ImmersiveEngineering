package blusunrize.immersiveengineering.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import blusunrize.immersiveengineering.api.tool.IBulletContainer;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.gui.ContainerRevolver;
import blusunrize.immersiveengineering.common.items.ItemChemthrower;
import blusunrize.immersiveengineering.common.items.ItemDieselTool;
import blusunrize.immersiveengineering.common.items.ItemRailgun;
import blusunrize.immersiveengineering.common.items.ItemShield;
import blusunrize.immersiveengineering.common.util.ItemCooldowns;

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

	private static void drawSprite(String name, int x, int y, int width, int height)
	{
		ClientUtils.bindTexture("immersiveengineering:textures/gui/hud/"+name+".png");
		ClientUtils.drawTexturedRect(x, y, width, height, 0., 1., 0., 1.);
	}
	private static void drawItem(ItemStack stack, int x, int y)
	{
		RenderHelper.enableGUIStandardItemLighting();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		RenderItem.getInstance().renderItemAndEffectIntoGUI(ClientUtils.font(), ClientUtils.mc().renderEngine, stack, x, y);
		RenderItem.getInstance().renderItemOverlayIntoGUI(ClientUtils.font(), ClientUtils.mc().renderEngine, stack, x, y);
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		RenderHelper.disableStandardItemLighting();
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(1, 1, 1, 1);
	}
	/** Moves the origin to where the gauge is, near the lower right corner */
	private static void startGauge(ScaledResolution resolution, float amount, float capacity)
	{
		GL11.glPushMatrix();
		GL11.glTranslatef(resolution.getScaledWidth()-16, resolution.getScaledHeight(), 0);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(1, 1, 1, 1);
		drawSprite("gauge_full_empty", -24, -68, 31, 62);
		GL11.glPushMatrix();
		GL11.glTranslatef(-23, -37, 0);
		GL11.glRotatef(83-166*amount/capacity, 0, 0, 1);
		drawSprite("gauge_pointer", 6, -2, 24, 4);
		GL11.glPopMatrix();
	}

	/** Draws the fuel gauge of the drill or buzzsaw, and its head */
	static void drawDieselTool(ItemStack equipped, ScaledResolution resolution)
	{
		ItemDieselTool tool = (ItemDieselTool)equipped.getItem();
		FluidStack fuel = tool.getFluid(equipped);
		startGauge(resolution, fuel==null?0: fuel.amount, tool.getCapacity(equipped));
		drawSprite("gauge_with_item", -54, -73, 66, 72);
		ItemStack head = tool.getHead(equipped);
		if(head!=null)
			drawItem(head, -51, -45);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
	}

	static void drawChemthrower(ItemStack equipped, EntityPlayer player, ScaledResolution resolution)
	{
		ItemChemthrower chemthrower = (ItemChemthrower)equipped.getItem();
		FluidStack fluid = chemthrower.getFluid(equipped);
		int amount = fluid==null?0: fluid.amount;
		if(player.isUsingItem())
			amount = Math.max(0, amount-player.getItemInUseDuration()*Config.getInt("chemthrower_consumption"));
		startGauge(resolution, amount, chemthrower.getCapacity(equipped));
		drawSprite("gauge_no_item", -41, -73, 53, 72);
		drawSprite(ItemChemthrower.isIgniteEnabled(equipped)?"with_flame": "no_flame", -32, -43, 12, 12);
		drawSprite("text_label", -52, -93, 64, 16);
		if(fluid!=null)
		{
			FontRenderer font = ClientUtils.font();
			String name = font.trimStringToWidth(fluid.getLocalizedName(), 50).trim();
			font.drawString(name, -20-font.getStringWidth(name)/2, -88, 0x333333);
			GL11.glColor4f(1, 1, 1, 1);
		}
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
	}

	static void drawRailgun(ItemStack equipped, EntityPlayer player, ScaledResolution resolution)
	{
		int charge = player.isUsingItem()?Math.min(99, player.getItemInUseDuration()*100/((ItemRailgun)equipped.getItem()).getChargeTime(equipped)): 0;
		GL11.glPushMatrix();
		GL11.glTranslatef(resolution.getScaledWidth()-24-64, resolution.getScaledHeight()-16, 0);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(1, 1, 1, 1);
		drawSprite("railgun_base", 0, -32, 64, 32);
		ItemStack ammo = ItemRailgun.findAmmo(equipped, player);
		if(ammo!=null)
			drawItem(ammo, 6, -22);
		GL11.glTranslatef(30, -27.5f, 0);
		GL11.glScalef(1.5f, 1.5f, 1);
		ClientUtils.font().drawStringWithShadow(charge/10+" "+charge%10, 0, 0, 0xfff78034);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
	}

	/** Draws the upgrades of the shield and how far they are recharged */
	static void drawShield(ItemStack equipped, ScaledResolution resolution)
	{
		NBTTagCompound upgrades = ((ItemShield)equipped.getItem()).getUpgrades(equipped);
		GL11.glPushMatrix();
		GL11.glTranslatef(resolution.getScaledWidth()-16-64, resolution.getScaledHeight()-16, 0);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(1, 1, 1, 1);
		drawSprite("shield_upgrades_base", 0, -22, 64, 22);
		drawShieldUpgrade(equipped, upgrades, ItemShield.FLASH, 11, 16);
		drawShieldUpgrade(equipped, upgrades, ItemShield.SHOCK, 40, 12);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
	}
	private static void drawShieldUpgrade(ItemStack shield, NBTTagCompound upgrades, String upgrade, int x, int width)
	{
		if(!upgrades.getBoolean(upgrade))
			return;
		drawSprite("shield_upgrade_"+upgrade, x, -38, width, 16);
		float part = ItemShield.getCooldown(shield, upgrade)/(float)ItemShield.UPGRADE_COOLDOWN;
		if(part <= 0)
			return;
		ClientUtils.bindTexture("immersiveengineering:textures/gui/hud/shield_"+upgrade+"_cooldown.png");
		ClientUtils.drawTexturedRect(x, -22-part*16, width, part*16, 0., 1., 1-part, 1.);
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
