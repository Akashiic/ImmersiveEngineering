package blusunrize.immersiveengineering.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.client.canon.CanonModels;
import blusunrize.immersiveengineering.client.canon.CanonQuad;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBucketWheel;

public class TileRenderBucketWheel extends MachineRenderer<TileEntityBucketWheel>
{
	private static final String MODEL = "dynamic_bucket_wheel";

	@Override
	protected void render(TileEntityBucketWheel wheel, float partialTicks)
	{
		float turned = wheel.rotation+(wheel.active?(float)Config.getDouble("excavator_speed")*partialTicks: 0);
		renderWheel(turned, wheel.reverseRotation, wheel.digStacks);
	}
	/** @param contents what is in the buckets */
	static void renderWheel(float turned, boolean reversed, ItemStack... contents)
	{
		GL11.glTranslatef(.5f, .5f, .5f);
		GL11.glRotatef(90, 0, 1, 0);
		GL11.glRotatef(-turned, 1, 0, 0);
		if(reversed)
		{
			GL11.glScalef(1, 1, -1);
			GL11.glCullFace(GL11.GL_FRONT);
		}
		else
			GL11.glRotatef(180, 0, 1, 0);
		GL11.glTranslatef(-.5f, -.5f, -.5f);
		draw(MODEL, "bucketWheel");
		drawContents(contents);
		GL11.glCullFace(GL11.GL_BACK);
	}
	private static void drawContents(ItemStack[] stacks)
	{
		Tessellator tes = Tessellator.instance;
		tes.startDrawingQuads();
		for(int i=0; i<stacks.length; i++)
			if(stacks[i]!=null)
				for(CanonQuad[][] part : CanonModels.getParts(MODEL+"{dig"+i+"}"))
					for(CanonQuad quad : part[0])
						addQuad(tes, quad, getIcon(stacks[i]));
		tes.draw();
	}
	private static IIcon getIcon(ItemStack stack)
	{
		Block block = Block.getBlockFromItem(stack.getItem());
		IIcon icon = block==Blocks.air?null: block.getIcon(1, stack.getItem().getMetadata(stack.getItemDamage()));
		return icon==null?Blocks.cobblestone.getIcon(1, 0): icon;
	}
}
