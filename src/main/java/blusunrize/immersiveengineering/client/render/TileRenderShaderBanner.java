package blusunrize.immersiveengineering.client.render;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.cloth.TileEntityShaderBanner;

public class TileRenderShaderBanner extends TileEntitySpecialRenderer
{
	private static final ResourceLocation BASE = new ResourceLocation("textures/entity/banner_base.png");
	private final ModelRenderer cloth;
	private final ModelRenderer pole;
	private final ModelRenderer bar;

	public TileRenderShaderBanner()
	{
		ModelBase model = new ModelBase()
		{
		};
		model.textureWidth = 64;
		model.textureHeight = 64;
		cloth = new ModelRenderer(model, 0, 0);
		cloth.addBox(-10, 0, -2, 20, 40, 1);
		cloth.rotationPointY = -32;
		pole = new ModelRenderer(model, 44, 0);
		pole.addBox(-1, -30, -1, 2, 42, 2);
		bar = new ModelRenderer(model, 0, 42);
		bar.addBox(-10, -32, -1, 20, 2, 2);
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		if(tile.getWorldObj()==null)
			return;
		int meta = tile.getBlockMetadata();
		boolean wall = tile.getBlockType()==IEContent.blockShaderBannerWall;
		GL11.glPushMatrix();
		if(wall)
		{
			GL11.glTranslated(x+.5, y-1/6d, z+.5);
			GL11.glRotatef(meta==2?180: meta==3?0: meta==4?-90: 90, 0, 1, 0);
			GL11.glTranslatef(0, -.3125f, -.4375f);
		}
		else
		{
			GL11.glTranslated(x+.5, y+.5, z+.5);
			GL11.glRotatef(-meta*22.5f, 0, 1, 0);
		}
		GL11.glScalef(2/3f, -2/3f, -2/3f);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glColor4f(1, 1, 1, 1);
		bindTexture(BASE);
		if(!wall)
			pole.render(.0625f);
		bar.render(.0625f);
		float time = tile.xCoord*7+tile.yCoord*9+tile.zCoord*13+(tile.getWorldObj().getTotalWorldTime()%100)+partialTicks;
		cloth.rotateAngleX = (-.0125f+.01f*MathHelper.cos(time*(float)Math.PI*.02f))*(float)Math.PI;
		if(ShaderTexture.bindBanner(((TileEntityShaderBanner)tile).getShader()))
			cloth.render(.0625f);
		GL11.glPopMatrix();
	}
}
