package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.common.blocks.ICanonBlock;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/** Draws the items of canonical blocks whose looks depend on more than their damage */
public class ItemRenderCanon implements IItemRenderer
{
	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type)
	{
		return type!=ItemRenderType.FIRST_PERSON_MAP;
	}
	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper)
	{
		return true;
	}
	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data)
	{
		GL11.glPushMatrix();
		if(type==ItemRenderType.EQUIPPED || type==ItemRenderType.EQUIPPED_FIRST_PERSON)
			GL11.glTranslatef(.5f, .5f, .5f);
		BlockRenderCanon.renderItem((ICanonBlock)Block.getBlockFromItem(stack.getItem()), stack, stack.getItemDamage());
		GL11.glPopMatrix();
	}
}
