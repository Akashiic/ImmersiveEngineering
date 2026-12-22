package blusunrize.immersiveengineering.client.render;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil.Lightning;

public class TileRenderTeslaCoil extends TileEntitySpecialRenderer
{
	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		TileEntityTeslaCoil coil = (TileEntityTeslaCoil)tile;
		if(coil.lightnings.isEmpty())
			return;
		GL11.glPushMatrix();
		GL11.glTranslated(x-tile.xCoord, y-tile.yCoord, z-tile.zCoord);
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_LINE_BIT);
		float lightX = OpenGlHelper.lastBrightnessX, lightY = OpenGlHelper.lastBrightnessY;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		for(Lightning lightning : coil.lightnings)
		{
			draw(lightning, 4, 77/255f, 74/255f, 152/255f, .75f);
			draw(lightning, 1, 1, 1, 1, 1);
		}
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
		GL11.glPopAttrib();
		GL11.glPopMatrix();
	}
	private static void draw(Lightning lightning, float width, float red, float green, float blue, float alpha)
	{
		GL11.glLineWidth(width);
		Tessellator tes = ClientUtils.tes();
		tes.startDrawing(GL11.GL_LINE_STRIP);
		tes.setColorRGBA_F(red, green, blue, alpha);
		addVertex(tes, lightning.start);
		for(Vec3 point : lightning.getPoints(ClientUtils.mc().theWorld.rand))
			addVertex(tes, point);
		addVertex(tes, lightning.getEnd());
		tes.draw();
	}
	private static void addVertex(Tessellator tes, Vec3 point)
	{
		tes.addVertex(point.xCoord, point.yCoord, point.zCoord);
	}
}
