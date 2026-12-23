package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemShield;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.opengl.GL11;

public class ShieldRenderer extends ToolRenderer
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
	@Override
	protected void render(ItemStack stack, Place place, EntityLivingBase holder)
	{
		NBTTagCompound upgrades = IEContent.itemShield.getUpgrades(stack);
		MachineRenderer.draw(model, "shield");
		for(String upgrade : new String[]{ItemShield.FLASH, ItemShield.SHOCK})
			if(upgrades.getBoolean(upgrade))
				MachineRenderer.draw(model, upgrade);
	}
}
