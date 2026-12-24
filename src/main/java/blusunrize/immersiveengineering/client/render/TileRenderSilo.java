package blusunrize.immersiveengineering.client.render;

import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySilo;

/** Shows on each side what is in it, and how much */
public class TileRenderSilo extends MachineRenderer<TileEntitySilo>
{
	/** An item is 16 of these wide */
	private static final float ITEM_SCALE = .75f/16;
	private static final float TEXT_SCALE = .375f;
	private static final float FLAT = .001f;

	@Override
	protected void render(TileEntitySilo silo, float partialTicks)
	{
		if(silo.identStack==null)
			return;
		GL11.glTranslatef(.5f, 5, .5f);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		for(int side=0; side<4; side++)
		{
			GL11.glPushMatrix();
			GL11.glRotatef(90*side, 0, 1, 0);
			GL11.glTranslatef(-.375f, 0, 1.501f);
			GL11.glScalef(ITEM_SCALE, -ITEM_SCALE, ITEM_SCALE);
			drawContent(silo.identStack, String.valueOf(silo.storageAmount));
			GL11.glPopMatrix();
		}
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glColor3f(1, 1, 1);
	}
	private static void drawContent(ItemStack stack, String amount)
	{
		TextureManager textures = ClientUtils.mc().getTextureManager();
		GL11.glPushMatrix();
		GL11.glScalef(1, 1, FLAT);
		if(!ForgeHooksClient.renderInventoryItem(RenderBlocks.getInstance(), textures, stack, true, 0, 0, 0))
			RenderItem.getInstance().renderItemIntoGUI(ClientUtils.font(), textures, stack, 0, 0);
		GL11.glPopMatrix();

		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDepthMask(false);
		GL11.glTranslatef(8-ClientUtils.font().getStringWidth(amount)*TEXT_SCALE/2, 17, FLAT);
		GL11.glScalef(TEXT_SCALE, TEXT_SCALE, 1);
		ClientUtils.font().drawString(amount, 0, 0, 0x888888, true);
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_LIGHTING);
	}
}
