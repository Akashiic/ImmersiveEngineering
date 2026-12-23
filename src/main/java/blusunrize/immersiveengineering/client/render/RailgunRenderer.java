package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.api.tool.ZoomHandler;
import blusunrize.immersiveengineering.common.items.ItemRailgun;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.opengl.GL11;

public class RailgunRenderer extends ShadedToolRenderer
{
	public RailgunRenderer()
	{
		super("railgun", "railgun");
	}

	@Override
	protected void pose(ItemStack stack, Place place, EntityLivingBase holder)
	{
		if(place==Place.FIRST_PERSON&&ZoomHandler.isZooming)
			GL11.glScalef(0, 0, 0);
	}
	@Override
	protected void render(ItemStack stack, Place place, EntityLivingBase holder)
	{
		NBTTagCompound upgrades = ((ItemRailgun)stack.getItem()).getUpgrades(stack);
		drawShaded(stack, place, null, "frame", "grip", "tubes", "barrel_bottom", "wire_top_back_wires.002", "new_power_capacitors.001", "wire_bottom_wires");
		drawShaded(stack, place, null, upgrades.getFloat("speed") > 0?"upgrade_speed": "barrel_top");
		if(upgrades.getBoolean("scope"))
			drawShaded(stack, place, null, "upgrade_scope");
	}
}
