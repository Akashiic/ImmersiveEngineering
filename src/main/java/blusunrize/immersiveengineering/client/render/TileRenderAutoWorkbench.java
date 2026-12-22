package blusunrize.immersiveengineering.client.render;

import java.util.List;

import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessInWorld;

public class TileRenderAutoWorkbench extends MachineRenderer<TileEntityAutoWorkbench>
{
	private static final String MODEL = "dynamic_auto_workbench_animated";

	@Override
	protected void render(TileEntityAutoWorkbench workbench, float partialTicks)
	{
		List<ProcessInWorld<BlueprintCraftingRecipe>> queue = workbench.processor.getQueue();
		float[][] itemDisplays = new float[queue.size()][];
		float drill = 0;
		float lift = 0;
		float press = 0;
		float liftPress = 0;
		for(int i=0; i<itemDisplays.length; i++)
		{
			ProcessInWorld<BlueprintCraftingRecipe> process = queue.get(i);
			if(process.processTick<=0||process.processTick>=process.maxTicks)
				continue;
			float processTimer = process.processTick/(float)process.maxTicks*180f;
			if(processTimer<=9)
				continue;

			float itemX = -1f;
			float itemY = -.34375f;
			float itemZ = -.9375f;
			float itemAngle = 90f;
			if(processTimer<=24)
			{
				itemAngle = 67.5f;
				if(processTimer<=19)
				{
					itemZ += .25f+(19-processTimer)/10f*.5f;
					itemY += .25f+(19-processTimer)/10f*.21875f;
				}
				else
				{
					itemZ += (24-processTimer)/5f*.25f;
					itemY += (24-processTimer)/5f*.25f;
				}
			}
			else if(processTimer<=40)
				itemX += (processTimer-24)/16f;
			else if(processTimer<=100)
			{
				itemX += 1;
				float drillStep;
				if(processTimer<=60)
				{
					lift = (processTimer-40)/20f*.3125f;
					drillStep = 4+(60-processTimer)*4;
				}
				else if(processTimer<=80)
				{
					lift = .3125f;
					drillStep = 4;
				}
				else
				{
					lift = (100-processTimer)/20f*.3125f;
					drillStep = 4+(processTimer-80)*4;
				}
				if(drillStep>0)
					drill = processTimer%drillStep/drillStep*360f;
				itemY += Math.max(0, lift-.0625f);
			}
			else if(processTimer<=116)
			{
				itemX += 1;
				itemZ += (processTimer-100)/16f;
			}
			else if(processTimer<=132)
			{
				itemX += 1+(processTimer-116)/16f;
				itemZ += 1;
			}
			else if(processTimer<=172)
			{
				itemX += 2;
				itemZ += 1;
				if(processTimer<=142)
					press = (processTimer-132)/10f;
				else if(processTimer<=162)
					press = 1;
				else
					press = (172-processTimer)/10f;
				liftPress = press*.0625f;
				itemY += liftPress;
			}
			else if(processTimer<=180)
			{
				itemX += 2+(processTimer-172)/16f;
				itemZ += 1;
			}
			itemDisplays[i] = new float[]{processTimer, itemX, itemY, itemZ, itemAngle};
		}

		if(workbench.mirrored)
			mirror();
		GL11.glTranslatef(.5f, .5f, .5f);
		if(workbench.inventory.stacks[0]!=null)
			drawPart("blueprint");

		GL11.glPushMatrix();
		GL11.glTranslatef(0, lift, 0);
		drawPart("lift");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(0, 0, -.9375f);
		GL11.glRotatef(drill, 0, 1, 0);
		drawPart("drill");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(0, -.21875f, -.59375f);
		GL11.glRotatef(press*90, 1, 0, 0);
		drawPart("press");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(0, liftPress, 0);
		drawPart("pressLift");
		GL11.glPopMatrix();

		for(int i=0; i<itemDisplays.length; i++)
			if(itemDisplays[i]!=null)
			{
				List<ItemStack> display = queue.get(i).getDisplayItems();
				if(display.size()==1)
					drawItem(display.get(0), itemDisplays[i][1], itemDisplays[i][2], itemDisplays[i][3], itemDisplays[i][4]);
				else if(!display.isEmpty())
					drawItems(display, itemDisplays[i]);
			}
		AutoWorkbenchBlueprintRenderer.draw(workbench);
		if(workbench.mirrored)
			endMirror();
	}
	private static void drawPart(String part)
	{
		GL11.glPushMatrix();
		GL11.glTranslatef(-.5f, -.5f, -.5f);
		draw(MODEL, part);
		GL11.glPopMatrix();
	}

	private void drawItems(List<ItemStack> display, float[] state)
	{
		int size = display.size();
		int lines = (int)Math.ceil(size/2f);
		float spacer = (lines-1)*.234375f;
		for(int i=0; i<size; i++)
		{
			float offsetX = (size>2?-.3125f:0)+(lines-i/2)*.0625f+i%2*.3125f;
			float offsetZ = -spacer/2f+i/2*.234375f;
			float localX = state[1]+offsetX;
			float localY = state[2];
			float localZ = state[3]+offsetZ;
			float subProcess = state[0]-i/2*4;
			float angle = state[4];
			if(subProcess<=24)
			{
				angle = 67.5f;
				if(subProcess<=19)
				{
					localZ = -1+.25f+(19-subProcess)/10f*.5f;
					localY = -.34375f+.25f+(19-subProcess)/10f*.21875f;
				}
				else
				{
					localZ = -1+(offsetZ-(24-subProcess)/5f*offsetZ);
					localY = -.34375f+(24-subProcess)/5f*.25f;
				}
			}
			drawItem(display.get(i), localX, localY, localZ, angle);
		}
	}

	private static void drawItem(ItemStack stack, float x, float y, float z, float angle)
	{
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y, z);
		GL11.glRotatef(angle, 1, 0, 0);
		GL11.glScalef(.3125f, .3125f, .5f);
		MachineItems.draw(stack);
		GL11.glPopMatrix();
	}
}
