package blusunrize.immersiveengineering.client.render;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySampleDrill;

public class TileRenderSampleDrill extends TileEntitySpecialRenderer
{
	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		TileEntitySampleDrill drill = (TileEntitySampleDrill)tile;
		if(drill.dummy!=0 || drill.getWorldObj()==null)
			return;
		GL11.glPushMatrix();
		GL11.glTranslated(x+.5, y, z+.5);
		int time = Config.getInt("coredrill_time");
		if(drill.process>0 && drill.process<time)
		{
			GL11.glRotatef((drill.process+(drill.isRunning()?partialTicks: 0))*22.5f%360, 0, 1, 0);
			float push = drill.process/(float)time;
			GL11.glTranslatef(0, -2.8f*(drill.process>time/2?1-push: push), 0);
		}
		GL11.glTranslatef(-.5f, 0, -.5f);
		ClientUtils.bindAtlas(0);
		GL11.glColor3f(1, 1, 1);
		MachineRenderer.draw("dynamic_sample_drill");
		GL11.glPopMatrix();
	}
}
