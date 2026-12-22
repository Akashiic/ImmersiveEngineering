package blusunrize.immersiveengineering.client.render;

import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBlastFurnacePreheater;

public class TileRenderBlastFurnacePreheater extends DeviceRenderer<TileEntityBlastFurnacePreheater>
{
	@Override
	protected void render(TileEntityBlastFurnacePreheater preheater, float partialTicks)
	{
		GL11.glTranslatef(.5f, .5f, .5f);
		GL11.glRotatef(preheater.angle+(preheater.active?TileEntityBlastFurnacePreheater.ANGLE_PER_TICK*partialTicks: 0), 0, 0, 1);
		GL11.glTranslatef(-.5f, -.5f, -.5f);
		MachineRenderer.draw("dynamic_blastfurnace_preheater_fan");
	}
}
