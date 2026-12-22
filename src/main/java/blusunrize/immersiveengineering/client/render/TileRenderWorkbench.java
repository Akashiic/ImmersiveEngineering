package blusunrize.immersiveengineering.client.render;

import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;

/** Shows the tool on the table, or the drawings of the blueprint and the materials */
public class TileRenderWorkbench extends DeviceRenderer<TileEntityModWorkbench>
{
	private static final float ITEM_WIDTH = 16.6f;

	@Override
	protected void render(TileEntityModWorkbench workbench, float partialTicks)
	{
		GL11.glTranslatef(.5f, .5f, .5f);
		ItemStack tool = workbench.getTool();
		if(tool!=null && !(tool.getItem() instanceof ItemEngineersBlueprint))
		{
			GL11.glTranslatef(0, .5625f, 0);
			GL11.glRotatef(180, 0, 1, 0);
			GL11.glRotatef(90, 1, 0, 0);
			GL11.glTranslatef(-.875f, 0, 0);
			GL11.glScalef(.75f, .75f, .75f);
			MachineItems.draw(tool);
			return;
		}
		if(tool!=null && ClientUtils.mc().thePlayer.getDistanceSq(workbench.xCoord+.5, workbench.yCoord+.5, workbench.zCoord+.5)<120)
			drawBlueprint(ItemEngineersBlueprint.getRecipes(tool));
		for(int i=1; i<=TileEntityModWorkbench.INPUTS; i++)
		{
			ItemStack stack = workbench.inventory.stacks[i];
			if(stack==null)
				continue;
			GL11.glPushMatrix();
			GL11.glRotatef(180, 0, 1, 0);
			GL11.glRotatef(90, 1, 0, 0);
			if(i<5)
				GL11.glTranslatef(-.5f+(i==2?-.0625f: i==4?.03215f: 0), i*.25f-.625f, -.515f);
			else
				GL11.glTranslatef(-1.25f, -.125f-(i-5)*.25f, -.515f);
			GL11.glScalef(.25f, .25f, .25f);
			MachineItems.draw(stack);
			GL11.glPopMatrix();
		}
	}
	/** The first drawings are in the lower row, and the others above it from the right to the left */
	private static void drawBlueprint(BlueprintCraftingRecipe[] recipes)
	{
		int amount = Math.min(recipes.length, 9);
		if(amount==0)
			return;
		int perRow = amount>6?amount-3: amount>4?amount-2: amount==1?2: amount==2?3: amount;
		float scale = amount>4?.009375f: .012f;
		GL11.glPushMatrix();
		GL11.glTranslatef(0, .502f, 0);
		GL11.glRotatef(-22.5f, 0, 1, 0);
		GL11.glRotatef(-90, 1, 0, 0);
		GL11.glTranslatef(.39f, amount>4?.72f: .78f, 0);
		GL11.glScalef(scale, -scale, scale);
		BlueprintRenderer.begin();
		int drawn = 0;
		for(int i=0; i<amount; i++)
		{
			BlueprintRenderer.BlueprintLines lines = BlueprintRenderer.getLines(recipes[i]);
			if(lines==null)
				continue;
			GL11.glPushMatrix();
			if(drawn<perRow)
				GL11.glTranslatef(.93725f/scale-perRow*ITEM_WIDTH+drawn*ITEM_WIDTH, 0, 0);
			else
				GL11.glTranslatef(.70375f/scale-drawn%perRow*ITEM_WIDTH, -.15625f/scale, 0);
			float size = 16f/lines.textureScale;
			GL11.glScalef(size, size, size);
			lines.draw();
			GL11.glPopMatrix();
			drawn++;
		}
		BlueprintRenderer.end();
		GL11.glPopMatrix();
	}
}
