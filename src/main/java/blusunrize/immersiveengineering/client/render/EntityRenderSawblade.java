package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.entities.EntitySawblade;
import blusunrize.immersiveengineering.common.items.ItemSawblade;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class EntityRenderSawblade extends Render
{
	@Override
	public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks)
	{
		ItemStack ammo = ((EntitySawblade)entity).getAmmo();
		String texture = ammo!=null&&ammo.getItem() instanceof ItemSawblade?((ItemSawblade)ammo.getItem()).getTexture(): "immersiveengineering:item/sawblade_blade";
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glScalef(.75f, .75f, .75f);
		GL11.glRotatef(entity.prevRotationYaw+(entity.rotationYaw-entity.prevRotationYaw)*partialTicks-90, 0, 1, 0);
		GL11.glRotatef(entity.prevRotationPitch+(entity.rotationPitch-entity.prevRotationPitch)*partialTicks, 0, 0, 1);
		if(!((EntitySawblade)entity).isInGround())
			GL11.glRotatef((entity.ticksExisted+partialTicks)%10*36, 0, 1, 0);
		ClientUtils.bindAtlas(0);
		GL11.glColor4f(1, 1, 1, 1);
		MachineRenderer.draw("dynamic_sawblade_entity", "blade="+texture);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glPopMatrix();
	}
	@Override
	protected ResourceLocation getEntityTexture(Entity entity)
	{
		return TextureMap.locationBlocksTexture;
	}
}
