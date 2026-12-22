package blusunrize.immersiveengineering.client.render;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;

/** The agitator and the fluids around it */
public class TileRenderMixer extends MachineRenderer<TileEntityMixer>
{
	private static final float PIXEL = 1/16f;

	@Override
	protected void render(TileEntityMixer machine, float partialTicks)
	{
		if(machine.mirrored)
			mirror();
		GL11.glPushMatrix();
		GL11.glTranslatef(1, 0, 0);
		GL11.glRotatef(machine.agitator-(machine.active?(1-partialTicks)*9: 0), 0, 1, 0);
		GL11.glTranslatef(-.5f, 0, -.5f);
		draw("dynamic_mixer_agitator");
		GL11.glPopMatrix();
		if(machine.mirrored)
			endMirror();

		if(machine.tank.getFluidTypes()<=0)
			return;
		GL11.glPushMatrix();
		GL11.glTranslatef(1, -.125f, 0);
		GL11.glScalef(PIXEL, 1, PIXEL);
		GL11.glRotatef(90, 1, 0, 0);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glNormal3f(0, 0, -1);
		int last = machine.tank.getFluidTypes()-1;
		for(int i=last; i>=0; i--)
		{
			FluidStack fluid = machine.tank.getFluidAt(i);
			float height = fluid.amount/(float)machine.tank.getCapacity()*1.0625f;
			GL11.glTranslatef(0, 0, -height);
			//The bottom of the bowl is narrower
			float width = i<last||height>=.125f?26: 16+height/.0125f;
			ClientUtils.drawRepeatedFluidIcon(fluid, -width/2, -width/2, width, width);
		}
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
	}
}
