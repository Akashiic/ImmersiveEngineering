package blusunrize.immersiveengineering.client.render;

import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityDieselGenerator;

public class TileRenderDieselGenerator extends MachineRenderer<TileEntityDieselGenerator>
{
	@Override
	protected void render(TileEntityDieselGenerator generator, float partialTicks)
	{
		GL11.glTranslatef(.5f, .6875f, .5f);
		GL11.glRotatef(-(generator.fanRotation+generator.fanStep*partialTicks), 0, 0, 1);
		GL11.glTranslatef(-.5f, 0, -.5f);
		draw("dynamic_diesel_gen_fan");
	}
}
