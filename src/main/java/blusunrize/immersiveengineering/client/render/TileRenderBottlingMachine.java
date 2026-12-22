package blusunrize.immersiveengineering.client.render;

import java.util.List;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBottlingMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessInWorld;

public class TileRenderBottlingMachine extends MachineRenderer<TileEntityBottlingMachine>
{
	private static final float TANK_WIDTH = 7;

	@Override
	protected void render(TileEntityBottlingMachine machine, float partialTicks)
	{
		if(machine.mirrored)
			mirror();
		List<ProcessInWorld<BottlingMachineRecipe>> queue = machine.processor.getQueue();
		float[] x = new float[queue.size()], y = new float[queue.size()], fill = new float[queue.size()];
		float lift = 0;
		for(int i=0; i<queue.size(); i++)
		{
			float maxTicks = queue.get(i).maxTicks;
			float transportTime = TileEntityBottlingMachine.getTransportTime(maxTicks);
			float liftTime = TileEntityBottlingMachine.getLiftTime(maxTicks);
			float tick = queue.get(i).processTick;
			if(tick<transportTime)
				x[i] = .5f*tick/transportTime;
			else if(tick<maxTicks-transportTime)
			{
				x[i] = .5f;
				if(tick<transportTime+liftTime)
					lift = (tick-transportTime)/liftTime;
				else if(tick<maxTicks-(transportTime+liftTime))
				{
					lift = 1;
					fill[i] = (tick-(transportTime+liftTime))/(maxTicks-2*(transportTime+liftTime));
				}
				else
				{
					lift = 1-(tick-(maxTicks-transportTime-liftTime))/liftTime;
					fill[i] = 1;
				}
				lift *= .125f;
				y[i] = Math.max(0, lift-.0625f);
			}
			else
			{
				x[i] = .5f+.5f*(tick-(maxTicks-transportTime))/transportTime;
				fill[i] = 1;
			}
		}

		GL11.glPushMatrix();
		GL11.glTranslatef(0, lift, 0);
		draw("dynamic_bottling_machine_dynamic", "lift");
		GL11.glPopMatrix();
		GL11.glTranslatef(.5f, .5f, .5f);
		for(int i=0; i<queue.size(); i++)
		{
			GL11.glPushMatrix();
			GL11.glTranslatef((x[i]-.5f)*TileEntityBottlingMachine.TRANSLATION_DISTANCE, y[i]-.15625f, 1);
			GL11.glScalef(.4375f, .4375f, .4375f);
			float height = fill[i]-.5f;
			if(fill[i]<1)
				for(ItemStack stack : queue.get(i).inputItems)
					MachineItems.drawPart(stack, height, true);
			if(fill[i]>0)
				for(ItemStack stack : queue.get(i).getDisplayItems())
					MachineItems.drawPart(stack, height, false);
			GL11.glPopMatrix();
		}
		if(machine.tank.getFluidAmount()>0)
			drawTank(machine);
		if(machine.mirrored)
			endMirror();
	}
	private static void drawTank(TileEntityBottlingMachine machine)
	{
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glTranslatef(-.21875f, .376f, 1.21875f);
		GL11.glScalef(.0625f, .0625f, .0625f);
		GL11.glTranslatef(TANK_WIDTH/2, 0, -TANK_WIDTH/2);
		float height = machine.tank.getFluidAmount()/(float)machine.tank.getCapacity()*9;
		for(int i=0; i<4; i++)
		{
			GL11.glPushMatrix();
			GL11.glTranslatef(0, 0, -TANK_WIDTH/2);
			ClientUtils.drawRepeatedFluidIcon(machine.tank.getFluid().getFluid(), -TANK_WIDTH/2, 0, TANK_WIDTH, height);
			GL11.glPopMatrix();
			GL11.glRotatef(90, 0, 1, 0);
		}
		GL11.glRotatef(-90, 1, 0, 0);
		ClientUtils.drawRepeatedFluidIcon(machine.tank.getFluid().getFluid(), -TANK_WIDTH/2, -TANK_WIDTH/2, TANK_WIDTH, TANK_WIDTH);
		GL11.glRotatef(180, 1, 0, 0);
		GL11.glTranslatef(0, 0, -height);
		ClientUtils.drawRepeatedFluidIcon(machine.tank.getFluid().getFluid(), -TANK_WIDTH/2, -TANK_WIDTH/2, TANK_WIDTH, TANK_WIDTH);
		GL11.glPopAttrib();
		GL11.glColor4f(1, 1, 1, 1);
	}
}
