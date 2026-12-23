package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.canon.CanonModels;
import blusunrize.immersiveengineering.api.tool.IDrillHead;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.items.ItemDieselTool;
import blusunrize.immersiveengineering.common.items.ItemDrill;
import blusunrize.immersiveengineering.common.items.ItemDrillhead;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;

/** The drill, whose head and augers turn while it runs */
public class DrillRenderer extends ShadedToolRenderer
{
	private static final String TEXTURE = "immersiveengineering:item/drill_diesel";

	public DrillRenderer()
	{
		super("drill", "drill");
	}

	/** @return whether the motor runs in the hand of somebody */
	static boolean isRunning(ItemStack stack, Place place, EntityLivingBase holder)
	{
		return holder!=null&&place.isHeld()&&((ItemDieselTool)stack.getItem()).canToolBeUsed(stack);
	}

	@Override
	protected void render(ItemStack stack, Place place, EntityLivingBase holder)
	{
		ItemDrill drill = (ItemDrill)stack.getItem();
		NBTTagCompound upgrades = drill.getUpgrades(stack);
		drawShaded(stack, place, null, "drill_frame", "drill_grip");
		if(upgrades.getBoolean("waterproof"))
			drawShaded(stack, place, null, "upgrade_waterproof");
		if(upgrades.getBoolean("oiled"))
			drawShaded(stack, place, null, "upgrade_speed");
		if(upgrades.getBoolean("fortune"))
			drawShaded(stack, place, null, "upgrade_fortune");

		ItemStack head = drill.getHead(stack);
		if(head==null)
			return;
		int damage = upgrades.getInteger("damage");
		boolean runs = isRunning(stack, place, holder);
		float angle = runs?(holder.ticksExisted%60+ClientUtils.timer().renderPartialTicks)*6: 0;
		GL11.glPushMatrix();
		GL11.glRotatef(angle, 1, 0, 0);
		if(damage <= 0)
			GL11.glTranslatef(-.25f, 0, 0);
		drawHead(stack, place, head, "drill_head");
		if(damage > 0)
			drawHead(stack, place, head, "upgrade_damage0");
		GL11.glPopMatrix();
		if(damage > 1)
		{
			GL11.glPushMatrix();
			GL11.glTranslatef(runs?.46875f: .441f, 0, 0);
			GL11.glRotatef(angle, 0, 1, 0);
			drawHead(stack, place, head, "upgrade_damage1");
			drawHead(stack, place, head, "upgrade_damage2");
			GL11.glPopMatrix();
		}
		if(damage > 2)
		{
			GL11.glPushMatrix();
			GL11.glTranslatef(runs?.46875f: .441f, 0, 0);
			GL11.glRotatef(angle, 0, 0, 1);
			drawHead(stack, place, head, "upgrade_damage3");
			drawHead(stack, place, head, "upgrade_damage4");
			GL11.glPopMatrix();
		}
	}
	private void drawHead(ItemStack stack, Place place, ItemStack head, String part)
	{
		if(head.getItem() instanceof ItemDrillhead)
		{
			drawShaded(stack, place, ((ItemDrillhead)head.getItem()).getDrillTextureName(head), part);
			return;
		}
		//Heads of other mods have their texture on the sheet of the items
		IIcon icon = ((IDrillHead)head.getItem()).getDrillTexture(stack, head);
		IIcon ours = CanonModels.findIcon(TEXTURE);
		if(icon==null||ours==null)
			return;
		ClientUtils.bindAtlas(1);
		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPushMatrix();
		float scaleU = (icon.getMaxU()-icon.getMinU())/(ours.getMaxU()-ours.getMinU());
		float scaleV = (icon.getMaxV()-icon.getMinV())/(ours.getMaxV()-ours.getMinV());
		GL11.glTranslatef(icon.getMinU(), icon.getMinV(), 0);
		GL11.glScalef(scaleU, scaleV, 1);
		GL11.glTranslatef(-ours.getMinU(), -ours.getMinV(), 0);
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		MachineRenderer.draw(model, part+"="+TEXTURE);
		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		ClientUtils.bindAtlas(0);
	}
}
