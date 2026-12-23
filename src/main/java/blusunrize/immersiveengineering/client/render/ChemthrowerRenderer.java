package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.common.items.ItemChemthrower;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class ChemthrowerRenderer extends ShadedToolRenderer
{
	public ChemthrowerRenderer()
	{
		super("chemthrower", "chemthrower");
	}

	@Override
	protected void render(ItemStack stack, Place place, EntityLivingBase holder)
	{
		NBTTagCompound upgrades = ((ItemChemthrower)stack.getItem()).getUpgrades(stack);
		drawShaded(stack, place, null, "base", "grip", "cage", "tanks", "tank");
		if(upgrades.getInteger("capacity") > 0)
			drawShaded(stack, place, null, "large_tank");
		else if(upgrades.getBoolean("multitank"))
			drawShaded(stack, place, null, "multi_tank");
	}
}
