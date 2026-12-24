package blusunrize.immersiveengineering.client.render;

import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCrusher;

public class TileRenderCrusher extends MachineRenderer<TileEntityCrusher>
{
	@Override
	protected void render(TileEntityCrusher crusher, float partialTicks)
	{
		float angle = crusher.barrelAngle+(crusher.active?18*partialTicks: 0);
		GL11.glTranslatef(.5f, 1.5f, 0);
		drawBarrel("dynamic_crusher_barrel_left", angle);
		GL11.glTranslatef(0, 0, 1);
		drawBarrel("dynamic_crusher_barrel_right", -angle);
	}
	private static void drawBarrel(String model, float angle)
	{
		GL11.glPushMatrix();
		GL11.glRotatef(angle, 1, 0, 0);
		GL11.glTranslatef(-.5f, -.5f, -.5f);
		draw(model);
		GL11.glPopMatrix();
	}
}
