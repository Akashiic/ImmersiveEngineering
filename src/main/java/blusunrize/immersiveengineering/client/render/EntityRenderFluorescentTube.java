package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** A tube on a stand of iron */
public class EntityRenderFluorescentTube extends Render
{
	private static final float ACTIVE_STRENGTH = .6f;

	public EntityRenderFluorescentTube()
	{
		shadowSize = 0;
	}

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks)
	{
		EntityFluorescentTube tube = (EntityFluorescentTube)entity;
		ClientUtils.bindAtlas(0);
		GL11.glPushMatrix();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glTranslated(x, y+1, z);
		GL11.glRotatef(yaw+90, 0, 1, 0);
		GL11.glPushMatrix();
		GL11.glTranslatef(0, 0, .03125f);
		GL11.glRotatef(tube.getTilt(), 1, 0, 0);
		GL11.glTranslatef(-.5f, -EntityFluorescentTube.TUBE_LENGTH/2+.75f-.5f, -.5f);
		FluorescentTubeRenderer.draw(tube.getColour(), tube.isActive()?ACTIVE_STRENGTH: 0);
		GL11.glPopMatrix();
		GL11.glTranslatef(-.25f, -1, 0);
		IIcon iron = Blocks.iron_block.getIcon(0, 0);
		Tessellator tes = Tessellator.instance;
		tes.startDrawingQuads();
		addBox(tes, iron, 0, 0, 0, .0625, 1, .0625);
		addBox(tes, iron, .0625, .9375, 0, .25, 1, .0625);
		tes.draw();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glPopMatrix();
	}
	private static void addBox(Tessellator tes, IIcon icon, double x0, double y0, double z0, double x1, double y1, double z1)
	{
		addFace(tes, icon, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
		addFace(tes, icon, 0, 1, 0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
		addFace(tes, icon, 0, 0, -1, x0, y1, z0, x1, y1, z0, x1, y0, z0, x0, y0, z0);
		addFace(tes, icon, 0, 0, 1, x1, y1, z1, x0, y1, z1, x0, y0, z1, x1, y0, z1);
		addFace(tes, icon, -1, 0, 0, x0, y1, z1, x0, y1, z0, x0, y0, z0, x0, y0, z1);
		addFace(tes, icon, 1, 0, 0, x1, y1, z0, x1, y1, z1, x1, y0, z1, x1, y0, z0);
	}
	private static void addFace(Tessellator tes, IIcon icon, float normalX, float normalY, float normalZ, double... corners)
	{
		tes.setNormal(normalX, normalY, normalZ);
		for(int i = 0; i < 4; i++)
			tes.addVertexWithUV(corners[i*3], corners[i*3+1], corners[i*3+2], i==0||i==3?icon.getMinU(): icon.getMaxU(), i < 2?icon.getMinV(): icon.getMaxV());
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity)
	{
		return TextureMap.locationBlocksTexture;
	}
}
