package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.items.ItemBuzzsaw;
import blusunrize.immersiveengineering.common.items.ItemSawblade;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

/** The buzzsaw, with the blades that are in it */
public class BuzzsawRenderer extends ShadedToolRenderer
{
	/** How long the blade takes to go around, in ticks */
	private static final float TURN = 10;

	public BuzzsawRenderer()
	{
		super("buzzsaw", "buzzsaw");
	}

	@Override
	protected void render(ItemStack stack, Place place, EntityLivingBase holder)
	{
		ItemBuzzsaw buzzsaw = (ItemBuzzsaw)stack.getItem();
		drawShaded(stack, place, null, "body", "grip");
		if(buzzsaw.getUpgrades(stack).getBoolean("oiled"))
			drawShaded(stack, place, null, "upgrade_lube");
		if(buzzsaw.hasQuiver(stack))
		{
			drawShaded(stack, place, null, "upgrade_blades0");
			drawBlade(stack, place, 1, "upgrade_blades1");
			drawBlade(stack, place, 2, "upgrade_blades2");
		}
		GL11.glPushMatrix();
		GL11.glTranslatef(.60945f, 0, 0);
		if(DrillRenderer.isRunning(stack, place, holder))
			GL11.glRotatef((holder.ticksExisted%TURN+ClientUtils.timer().renderPartialTicks)/TURN*360, 0, 1, 0);
		drawBlade(stack, place, 0, "blade");
		GL11.glPopMatrix();
	}
	private void drawBlade(ItemStack stack, Place place, int spare, String part)
	{
		ItemStack blade = ((ItemBuzzsaw)stack.getItem()).getSawblade(stack, spare);
		if(blade!=null)
			drawShaded(stack, place, ((ItemSawblade)blade.getItem()).getTexture(), part);
	}
}
