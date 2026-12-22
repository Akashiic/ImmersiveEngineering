package blusunrize.immersiveengineering.client.render;

import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySqueezer;

public class TileRenderSqueezer extends MachineRenderer<TileEntitySqueezer>
{
	@Override
	protected void render(TileEntitySqueezer squeezer, float partialTicks)
	{
		float piston = squeezer.piston;
		GL11.glTranslatef(0, piston*piston*(3-2*piston), 0);
		if(squeezer.mirrored)
			mirror();
		draw("dynamic_squeezer_piston");
		if(squeezer.mirrored)
			endMirror();
	}
}
