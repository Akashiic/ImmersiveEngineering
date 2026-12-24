package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemEarmuffs;
import blusunrize.immersiveengineering.common.items.ItemGlider;
import blusunrize.immersiveengineering.common.util.AttachedItems;
import blusunrize.immersiveengineering.common.util.GliderFlight;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

/** Shows what is worn like armour, or in armour, but looks different */
public class WornItemRenderer
{
	private static final float SCALE = .0625f;
	private static final String TEXTURES = "immersiveengineering:textures/models/";
	private static final Earmuffs EARMUFFS = new Earmuffs();
	private static final Glider GLIDER = new Glider();

	private static class Earmuffs extends ModelBase
	{
		private final ModelRenderer frame;
		private final ModelRenderer coloured;

		Earmuffs()
		{
			textureWidth = 64;
			textureHeight = 32;
			frame = new ModelRenderer(this);
			for(float z = 0; z >= -1.5f; z -= 1.5f)
			{
				frame.setTextureOffset(0, 16).addBox(-4.5f, -8.5f, z, 9, 1, 1);
				frame.setTextureOffset(0, 18).addBox(-4.5f, -7.5f, z, 1, 4, 1);
				frame.setTextureOffset(0, 18).addBox(3.5f, -7.5f, z, 1, 4, 1);
			}
			frame.setTextureOffset(20, 24).addBox(-4.375f, -5.5f, -1.75f, 1, 4, 3);
			frame.setTextureOffset(20, 24).addBox(3.375f, -5.5f, -1.75f, 1, 4, 3);
			coloured = new ModelRenderer(this);
			coloured.setTextureOffset(20, 16).addBox(-4.875f, -6.5f, -1.75f, 1, 5, 3);
			coloured.setTextureOffset(28, 16).addBox(-5.25f, -5, -1.25f, 1, 3, 2);
			coloured.setTextureOffset(20, 16).addBox(3.875f, -6.5f, -1.75f, 1, 5, 3);
			coloured.setTextureOffset(28, 16).addBox(4.25f, -5, -1.25f, 1, 3, 2);
		}
		void render()
		{
			frame.render(SCALE);
			coloured.render(SCALE);
		}
	}
	private static class Glider extends ModelBase
	{
		private final ModelRenderer harness;
		private final ModelRenderer wings;

		Glider()
		{
			textureWidth = 64;
			textureHeight = 48;
			harness = new ModelRenderer(this);
			harness.setTextureOffset(0, 30).addBox(-4, 0, -2, 8, 12, 4, .01f);
			wings = new ModelRenderer(this);
			wings.setTextureOffset(24, 30).addBox(-6, 10, 3, 12, 2, 2);
			wings.setTextureOffset(0, 28).addBox(-15, 22, 5, 30, 1, 1);
			wings.setTextureOffset(24, 36).addBox(-8, 10, -4, 2, 2, 8);
			wings.setTextureOffset(24, 36).addBox(6, 10, -4, 2, 2, 8);
			wings.setTextureOffset(0, 0).addBox(-15, -6, 5.5f, 30, 28, 0);
			addBar(-3.25f, -15.1f, 30, -1.2392f);
			addBar(-26.75f, -15.1f, 30, 1.2392f);
			addBar(-21, -11.8f, 29, .7854f);
			addBar(-8, -11.8f, 29, -.7854f);
		}
		private void addBar(float x, float y, int length, float angle)
		{
			ModelRenderer bar = new ModelRenderer(this, 0, 28);
			bar.addBox(x, y, 5, length, 1, 1);
			bar.setRotationPoint(0, 24, 0);
			bar.rotateAngleZ = angle;
			wings.addChild(bar);
		}
		void render(boolean isOpen)
		{
			harness.render(SCALE);
			if(isOpen)
				wings.render(SCALE);
		}
	}

	/** Has to be called where the origin is the neck of the model, with y going down */
	public static void render(EntityLivingBase wearer, ModelBiped biped, float partialTicks)
	{
		ItemStack earmuffs = AttachedItems.EARMUFFS.getWorn(wearer, IEContent.itemEarmuffs);
		ItemStack powerpack = AttachedItems.POWERPACK.getWorn(wearer, IEContent.itemPowerpack);
		ItemStack chestplate = wearer.getEquipmentInSlot(3);
		if(earmuffs!=null)
		{
			startPart(biped.bipedHead);
			ClientUtils.bindTexture(TEXTURES+"earmuffs_overlay.png");
			EARMUFFS.render();
			ClientUtils.bindTexture(TEXTURES+"earmuffs.png");
			int colour = ItemEarmuffs.getColour(earmuffs);
			GL11.glColor4f((colour>>16&255)/255f, (colour>>8&255)/255f, (colour&255)/255f, 1);
			EARMUFFS.render();
			endPart();
		}
		if(chestplate!=null&&chestplate.getItem() instanceof ItemGlider)
		{
			startPart(biped.bipedBody);
			GL11.glDisable(GL11.GL_CULL_FACE);
			ClientUtils.bindTexture(TEXTURES+"glider.png");
			GLIDER.render(wearer instanceof EntityPlayer&&GliderFlight.isGliding((EntityPlayer)wearer));
			GL11.glEnable(GL11.GL_CULL_FACE);
			endPart();
		}
		if(powerpack!=null)
			PowerpackRenderer.renderWorn(powerpack, wearer, biped, partialTicks);
	}
	private static void startPart(ModelRenderer part)
	{
		GL11.glPushMatrix();
		part.postRender(SCALE);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glColor4f(1, 1, 1, 1);
	}
	private static void endPart()
	{
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
	}
}
