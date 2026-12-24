package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemShield;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.opengl.GL11;

public class ShieldRenderer extends ShadedToolRenderer
{
	public ShieldRenderer()
	{
		super("shield");
	}

	@Override
	protected void pose(ItemStack stack, Place place, EntityLivingBase holder)
	{
		if(!(holder instanceof EntityPlayer)||!((EntityPlayer)holder).isUsingItem())
			return;
		if(place==Place.FIRST_PERSON)
		{
			GL11.glRotatef(-8.594f, 1, 0, 0);
			GL11.glTranslatef(-.25f, .5f, -.4375f);
		}
		else if(place==Place.THIRD_PERSON)
		{
			GL11.glRotatef(30, 1, 0, 0);
			GL11.glRotatef(45, 0, 1, 0);
			GL11.glTranslatef(.40625f, -.125f, -.125f);
		}
	}
	/** Draws a shield at the end of the left arm of a mob */
	public void renderInLeftHand(ItemStack stack, EntityLivingBase holder, boolean raised)
	{
		GL11.glPushMatrix();
		moveToHand(true);
		GL11.glTranslatef(-.59375f, .375f, -.25f);
		GL11.glRotatef(180, 0, 1, 0);
		if(raised)
		{
			GL11.glRotatef(-30, 1, 0, 0);
			GL11.glRotatef(-45, 0, 1, 0);
			GL11.glTranslatef(-.1875f, .3125f, .4375f);
		}
		draw(stack, Place.THIRD_PERSON, holder, true);
		GL11.glPopMatrix();
	}

	@Override
	protected void render(ItemStack stack, Place place, EntityLivingBase holder)
	{
		NBTTagCompound upgrades = IEContent.itemShield.getUpgrades(stack);
		drawShaded(stack, null, "shield");
		for(String upgrade : new String[]{ItemShield.FLASH, ItemShield.SHOCK})
			if(upgrades.getBoolean(upgrade))
				drawShaded(stack, null, upgrade);
	}
}
