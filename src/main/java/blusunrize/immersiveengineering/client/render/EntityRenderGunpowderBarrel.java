package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.ICanonBlock;
import blusunrize.immersiveengineering.common.entities.EntityGunpowderBarrel;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class EntityRenderGunpowderBarrel extends Render
{
	public EntityRenderGunpowderBarrel()
	{
		this.shadowSize = .5f;
	}

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks)
	{
		EntityGunpowderBarrel barrel = (EntityGunpowderBarrel)entity;
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		float left = barrel.fuse-partialTicks+1;
		if(left<10)
		{
			float swell = 1-left/10;
			swell = MathHelper.clamp_float(swell, 0, 1);
			swell *= swell;
			swell *= swell;
			float scale = 1+swell*.3f;
			GL11.glScalef(scale, scale, scale);
		}
		this.bindTexture(TextureMap.locationBlocksTexture);
		float brightness = entity.getBrightness(partialTicks);
		ICanonBlock block = (ICanonBlock)IEContent.blockGunpowderBarrel;
		GL11.glColor4f(brightness, brightness, brightness, 1);
		BlockRenderCanon.renderItem(block, null, 0);
		if(barrel.fuse/5%2==0)
		{
			GL11.glDisable(GL11.GL_TEXTURE_2D);
			GL11.glDisable(GL11.GL_LIGHTING);
			GL11.glEnable(GL11.GL_BLEND);
			OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
			GL11.glPolygonOffset(-1, -1);
			GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
			BlockRenderCanon.renderItem(block, null, 0, (int)((1-left/100)*.8f*255));
			GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
			GL11.glDisable(GL11.GL_BLEND);
			GL11.glEnable(GL11.GL_LIGHTING);
			GL11.glEnable(GL11.GL_TEXTURE_2D);
		}
		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity)
	{
		return TextureMap.locationBlocksTexture;
	}
}
