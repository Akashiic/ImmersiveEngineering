package blusunrize.immersiveengineering.client.render;

import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySawmill;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.SawmillProcess;

/** The blade and what is on the conveyor */
public class TileRenderSawmill extends MachineRenderer<TileEntitySawmill>
{
	@Override
	protected void render(TileEntitySawmill machine, float partialTicks)
	{
		if(machine.mirrored)
			mirror();
		GL11.glTranslatef(.5f, 0, .5f);
		if(machine.sawblade!=null)
		{
			GL11.glPushMatrix();
			GL11.glTranslatef(1, .125f, -.5f);
			GL11.glRotatef(machine.bladeRotation+(machine.state==TileEntitySawmill.State.NOT_RUNNING?0: 36*partialTicks), 0, 0, 1);
			draw("dynamic_sawmill_blade");
			GL11.glPopMatrix();
		}
		for(SawmillProcess process : machine.processes)
		{
			GL11.glPushMatrix();
			GL11.glTranslatef(-2.5f+process.getProgress()*5, .375f, 0);
			GL11.glRotatef(90, 0, 0, 1);
			MachineItems.draw(process.getCurrentStack(machine.sawblade!=null));
			GL11.glPopMatrix();
		}
		if(machine.mirrored)
			endMirror();
	}
}
