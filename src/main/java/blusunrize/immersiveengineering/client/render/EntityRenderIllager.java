package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.models.ModelIllager;
import blusunrize.immersiveengineering.common.entities.illager.EntityEngineerIllager;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Shows an illager with its weapon, its shield and what it wears */
public class EntityRenderIllager extends RenderBiped
{
	private static final float SCALE = .9375f;
	private static final ShieldRenderer SHIELD = new ShieldRenderer();
	private final ResourceLocation texture;

	public EntityRenderIllager(String name, ModelIllager model)
	{
		super(model, .5f);
		texture = new ResourceLocation("immersiveengineering", "textures/entity/illager/"+name+".png");
	}

	@Override
	protected void preRenderCallback(EntityLivingBase entity, float partialTicks)
	{
		GL11.glScalef(SCALE, SCALE, SCALE);
	}
	@Override
	protected ResourceLocation getEntityTexture(EntityLiving entity)
	{
		return texture;
	}
	@Override
	protected void renderEquippedItems(EntityLiving entity, float partialTicks)
	{
		GL11.glColor3f(1, 1, 1);
		ItemStack weapon = entity.getHeldItem();
		if(weapon!=null)
		{
			GL11.glPushMatrix();
			modelBipedMain.bipedRightArm.postRender(.0625f);
			//What the game does to blocks in the hands of players, where the weapons start from
			GL11.glTranslatef(-.0625f, .4375f, .0625f);
			GL11.glTranslatef(0, .1875f, -.3125f);
			GL11.glRotatef(20, 1, 0, 0);
			GL11.glRotatef(45, 0, 1, 0);
			GL11.glScalef(-.375f, -.375f, .375f);
			renderManager.itemRenderer.renderItem(entity, weapon, 0);
			GL11.glPopMatrix();
		}
		ItemStack shield = ((EntityEngineerIllager)entity).getShield();
		if(shield!=null)
		{
			GL11.glPushMatrix();
			modelBipedMain.bipedLeftArm.postRender(.0625f);
			SHIELD.renderInLeftHand(shield, entity, ((EntityEngineerIllager)entity).isUsingShield());
			GL11.glPopMatrix();
		}
		WornItemRenderer.render(entity, modelBipedMain, partialTicks);
	}
}
