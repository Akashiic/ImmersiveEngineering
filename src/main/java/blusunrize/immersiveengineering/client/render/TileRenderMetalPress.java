package blusunrize.immersiveengineering.client.render;

import java.util.List;

import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMetalPress;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessInWorld;

public class TileRenderMetalPress extends MachineRenderer<TileEntityMetalPress>
{
	@Override
	protected void render(TileEntityMetalPress press, float partialTicks)
	{
		List<ProcessInWorld<MetalPressRecipe>> queue = press.processor.getQueue();
		float piston = 0;
		float[] shift = new float[queue.size()];
		for(int i=0; i<shift.length; i++)
		{
			float maxTicks = queue.get(i).maxTicks;
			float transportTime = TileEntityMetalPress.getTransportTime(maxTicks);
			float pressTime = TileEntityMetalPress.getPressTime(maxTicks);
			float tick = queue.get(i).processTick;
			if(tick<transportTime)
				shift[i] = .5f*tick/transportTime;
			else if(tick<maxTicks-transportTime)
				shift[i] = .5f;
			else
				shift[i] = .5f+.5f*(tick-(maxTicks-transportTime))/transportTime;
			if(press.mold!=null&&tick>=transportTime&&tick<maxTicks-transportTime)
				if(tick<transportTime+pressTime)
					piston = (tick-transportTime)/pressTime;
				else if(tick<maxTicks-transportTime-pressTime)
					piston = 1;
				else
					piston = 1-(tick-(maxTicks-transportTime-pressTime))/pressTime;
		}

		GL11.glTranslatef(.5f, .5f, .5f);
		if(press.mirrored)
			GL11.glRotatef(180, 0, 1, 0);
		GL11.glPushMatrix();
		GL11.glTranslatef(0, -piston*.6875f, 0);
		GL11.glTranslatef(-.5f, -.5f, -.5f);
		draw("dynamic_metal_press_piston");
		GL11.glTranslatef(.5f, .5f, .5f);
		if(press.mold!=null)
		{
			GL11.glTranslatef(0, .34f, 0);
			GL11.glRotatef(-90, 1, 0, 0);
			GL11.glScalef(.75f, .75f, 1);
			MachineItems.draw(press.mold);
		}
		GL11.glPopMatrix();

		GL11.glTranslatef(-1.25f, -.35f, 0);
		for(int i=0; i<shift.length; i++)
		{
			List<ItemStack> displays = queue.get(i).getDisplayItems();
			if(displays.isEmpty())
				continue;
			GL11.glPushMatrix();
			GL11.glTranslatef(TileEntityMetalPress.TRANSLATION_DISTANCE*shift[i], piston>.92?.92f-piston: 0, 0);
			GL11.glRotatef(-90, 1, 0, 0);
			GL11.glScalef(.625f, .625f, 1);
			MachineItems.draw(displays.get(0));
			GL11.glPopMatrix();
		}
	}
}
