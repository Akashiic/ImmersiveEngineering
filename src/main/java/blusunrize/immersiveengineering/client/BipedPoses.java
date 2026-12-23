package blusunrize.immersiveengineering.client;

import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.items.ItemBuzzsaw;
import blusunrize.immersiveengineering.common.items.ItemChemthrower;
import blusunrize.immersiveengineering.common.items.ItemDrill;
import blusunrize.immersiveengineering.common.items.ItemRailgun;
import blusunrize.immersiveengineering.common.items.ItemRevolver;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** How players hold tools. All angles are in radians. */
public class BipedPoses
{
	public static void apply(ModelBiped model, Entity entity)
	{
		if(!(entity instanceof EntityPlayer)||!Config.getBoolean("fancyItemHolding"))
			return;
		ItemStack held = ((EntityPlayer)entity).getCurrentEquippedItem();
		Item item = held==null?null: held.getItem();
		if(item instanceof ItemRevolver)
		{
			model.bipedRightArm.rotateAngleX = -1.39626f+model.bipedHead.rotateAngleX;
			model.bipedRightArm.rotateAngleY = -.08726f+model.bipedHead.rotateAngleY;
		}
		else if(item instanceof ItemDrill||item instanceof ItemChemthrower)
		{
			model.bipedLeftArm.rotateAngleX = -.87266f;
			model.bipedLeftArm.rotateAngleY = .5236f;
		}
		else if(item instanceof ItemBuzzsaw)
		{
			model.bipedLeftArm.rotateAngleX = -.87266f;
			model.bipedLeftArm.rotateAngleY = .78539f;
		}
		else if(item instanceof ItemRailgun)
			model.bipedRightArm.rotateAngleX = -.87266f;
	}
}
