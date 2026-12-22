package blusunrize.immersiveengineering.client.render;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySheetmetalTank;

/** Shows on each side how full it is */
public class TileRenderSheetmetalTank extends MachineRenderer<TileEntitySheetmetalTank>
{
	private static final float PIXEL = 1/16f;

	@Override
	protected void render(TileEntitySheetmetalTank tank, float partialTicks)
	{
		FluidStack fluid = tank.tank.getFluid();
		GL11.glTranslatef(.5f, 3.5f, .5f);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		for(int side=0; side<4; side++)
		{
			GL11.glPushMatrix();
			GL11.glRotatef(90*side, 0, 1, 0);
			GL11.glTranslatef(-.5f, 0, 1.5f-.004f);
			GL11.glScalef(PIXEL, -PIXEL, PIXEL);
			drawBack();
			if(fluid!=null&&fluid.getFluid()!=null)
			{
				float height = 16f*fluid.amount/tank.tank.getCapacity();
				GL11.glTranslatef(0, 0, .016f);
				GL11.glDepthMask(false);
				ClientUtils.drawRepeatedFluidIcon(fluid.getFluid(), 0, 16-height, 16, height);
				GL11.glDepthMask(true);
			}
			GL11.glPopMatrix();
		}
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glColor3f(1, 1, 1);
	}
	private static void drawBack()
	{
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_LIGHTING);
		Tessellator tes = Tessellator.instance;
		tes.startDrawingQuads();
		tes.setColorOpaque_I(0x222222);
		tes.addVertex(-4, -4, 0);
		tes.addVertex(-4, 20, 0);
		tes.addVertex(20, 20, 0);
		tes.addVertex(20, -4, 0);
		tes.draw();
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
	}
}
