package blusunrize.immersiveengineering.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.items.ItemBuzzsaw;
import blusunrize.immersiveengineering.common.items.ItemChemthrower;
import blusunrize.immersiveengineering.common.items.ItemDrill;
import blusunrize.immersiveengineering.common.items.ItemRailgun;
import blusunrize.immersiveengineering.common.items.ItemRevolver;
import blusunrize.immersiveengineering.common.items.ItemShield;
import blusunrize.immersiveengineering.common.util.GliderFlight;

/** How players hold tools. All angles are in radians. */
public class BipedPoses
{
	/** The arms and legs swing less, the faster it goes */
	private static void glide(ModelBiped model, EntityPlayer player)
	{
		if(GliderFlight.getTicks(player) <= 4)
			return;
		model.bipedHead.rotateAngleX = -(float)Math.PI/4;
		model.bipedHeadwear.rotateAngleX = model.bipedHead.rotateAngleX;
		double x = player.posX-player.prevPosX, y = player.posY-player.prevPosY, z = player.posZ-player.prevPosZ;
		float calm = (float)Math.max(1, Math.pow((x*x+y*y+z*z)/.2, 3));
		for(ModelRenderer limb : new ModelRenderer[]{model.bipedRightArm, model.bipedLeftArm, model.bipedRightLeg, model.bipedLeftLeg})
			limb.rotateAngleX /= calm;
	}
	/** Lays players who glide into the air, in the direction that they look and move in */
	public static void turnGliding(EntityPlayer player, float partialTicks)
	{
		if(!GliderFlight.isGliding(player))
			return;
		float time = GliderFlight.getTicks(player)+partialTicks;
		GL11.glRotatef(Math.min(time*time/100, 1)*(-90-player.rotationPitch), 1, 0, 0);
		Vec3 look = player.getLook(partialTicks);
		double x = player.posX-player.prevPosX, z = player.posZ-player.prevPosZ;
		double speed = Math.sqrt(x*x+z*z), length = Math.sqrt(look.xCoord*look.xCoord+look.zCoord*look.zCoord);
		if(speed <= 0||length <= 0)
			return;
		double cos = Math.max(-1, Math.min(1, (x*look.xCoord+z*look.zCoord)/speed/length));
		GL11.glRotatef((float)(Math.signum(x*look.zCoord-z*look.xCoord)*Math.toDegrees(Math.acos(cos))), 0, 1, 0);
	}

	public static void apply(ModelBiped model, Entity entity)
	{
		if(!(entity instanceof EntityPlayer))
			return;
		if(GliderFlight.isGliding((EntityPlayer)entity))
			glide(model, (EntityPlayer)entity);
		if(!Config.getBoolean("fancyItemHolding"))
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
		else if(item instanceof ItemShield&&((EntityPlayer)entity).isUsingItem())
		{
			model.bipedRightArm.rotateAngleX += MathHelper.clamp_float(model.bipedHead.rotateAngleX, -1.39626f, .43633f);
			model.bipedRightArm.rotateAngleY = -.5236f+MathHelper.clamp_float(model.bipedHead.rotateAngleY, -.5236f, .5236f);
		}
		else if(item instanceof ItemRailgun)
			model.bipedRightArm.rotateAngleX = -.87266f;
	}
}
