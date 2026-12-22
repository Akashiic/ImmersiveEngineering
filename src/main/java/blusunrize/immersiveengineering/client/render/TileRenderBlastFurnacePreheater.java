package blusunrize.immersiveengineering.client.render;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.client.models.ModelIEObj;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.BlockMetalDevices2;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBlastFurnacePreheater;
import blusunrize.immersiveengineering.common.util.chickenbones.Matrix4;

public class TileRenderBlastFurnacePreheater extends TileRenderIE
{
	private static final ModelIEObj model = new ModelIEObj("immersiveengineering:models/blastfurnace_advanced.obj")
	{
		@Override
		public IIcon getBlockIcon(String groupName)
		{
			return IEContent.blockMetalDevice2.getIcon(0, BlockMetalDevices2.META_blastFurnacePreheater);
		}
	};

	@Override
	public void renderDynamic(TileEntity tile, double x, double y, double z, float f)
	{
		TileEntityBlastFurnacePreheater preheater = (TileEntityBlastFurnacePreheater)tile;
		if(preheater.dummy==0)
		{
			GL11.glPushMatrix();
			GL11.glTranslatef((float)x+.5f, (float)y+.5f, (float)z+.5f);
			GL11.glRotatef(preheater.facing==2?180f: preheater.facing==4?-90f: preheater.facing==5?90f :0, 0,1,0);
			ClientUtils.bindAtlas(0);
			long tick = tile.getWorldObj().getTotalWorldTime();
			if(preheater.active && tick>preheater.lastRenderTick)
			{
				int dif = (int) (preheater.lastRenderTick==-1?0:tick-preheater.lastRenderTick);
				preheater.angle+=20f*dif;
				preheater.angle %= 360;
			}
			preheater.lastRenderTick = tick;
			GL11.glRotatef(preheater.angle+(preheater.active ? (f * 20) : 0), 0,0,1);
			model.model.renderOnly("fan");
			GL11.glRotatef(-preheater.angle-(preheater.active ? (f * 20) : 0), 0,0,1);

			if(preheater.active)
			{
				GL11.glScalef(1.001f, .94f, 1.001f);
				model.model.renderOnly("preheater_active");
			}
			GL11.glPopMatrix();
		}
	}

	@Override
	public void renderStatic(TileEntity tile, Tessellator tes, Matrix4 translationMatrix, Matrix4 rotationMatrix)
	{
		TileEntityBlastFurnacePreheater preheater = (TileEntityBlastFurnacePreheater)tile;
		translationMatrix.translate(.5, .5, .5);
		rotationMatrix.rotate(Math.toRadians(preheater.facing==2?180: preheater.facing==4?-90: preheater.facing==5?90 :0), 0,1,0);
		model.render(tile, tes, translationMatrix, rotationMatrix, tile.getWorldObj()==null?-1:0, false, "preheater");
	}
}
