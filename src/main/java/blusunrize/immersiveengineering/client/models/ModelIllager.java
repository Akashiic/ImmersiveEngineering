package blusunrize.immersiveengineering.client.models;

import blusunrize.immersiveengineering.common.entities.illager.EntityEngineerIllager;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/** Illagers have a longer head with a nose, and hold their arms like their weapons need it */
public abstract class ModelIllager extends ModelBiped
{
	private static final float PI = (float)Math.PI;

	private ModelIllager()
	{
		super(0, 0, 64, 64);
		bipedHeadwear = new ModelRenderer(this);
		bipedCloak = new ModelRenderer(this);
		bipedEars = new ModelRenderer(this);
	}

	protected static class Pillager extends ModelIllager
	{
		Pillager()
		{
			setHead(.45f);
			bipedBody = new ModelRenderer(this);
			bipedBody.setTextureOffset(16, 20).addBox(-4, 0, -3, 8, 12, 6);
			bipedBody.setTextureOffset(0, 38).addBox(-4, 0, -3, 8, 20, 6, .5f);
			bipedRightLeg = createLimb(-2, 12, -2, false, 0, 22, 0);
			bipedLeftLeg = createLimb(2, 12, -2, true, 0, 22, 0);
			bipedRightArm = createLimb(-5, 2, -3, false, 40, 46, 0);
			bipedLeftArm = createLimb(5, 2, -1, true, 40, 46, 0);
		}
	}
	public static class Bulwark extends ModelIllager
	{
		public Bulwark()
		{
			setHead(.5f);
			bipedBody = new ModelRenderer(this);
			bipedBody.setTextureOffset(16, 20).addBox(-4, 0, -3, 8, 12, 6);
			bipedBody.setTextureOffset(0, 38).addBox(-4, 0, -3, 8, 12, 6, 1);
			bipedRightLeg = createLimb(-2, 12, -2, false, 0, 22, .5f, 44, 22, 1);
			bipedLeftLeg = createLimb(2, 12, -2, true, 0, 22, .5f, 44, 22, 1);
			bipedRightArm = createLimb(-5, 2, -3, false, 28, 40, .5f, 44, 40, 1);
			bipedLeftArm = createLimb(5, 2, -1, true, 28, 40, .5f, 44, 40, 1);
		}

		@Override
		protected void pose(EntityEngineerIllager illager)
		{
			if(illager.isUsingShield())
			{
				bipedLeftArm.rotateAngleX = bipedLeftArm.rotateAngleX*.5f-1.11701f;
				bipedLeftArm.rotateAngleY = PI/4;
			}
			bipedRightArm.rotateAngleX = -.523599f;
		}
	}
	public static class Commando extends Pillager
	{
		@Override
		protected void pose(EntityEngineerIllager illager)
		{
			if(illager.isUsingShield())
			{
				bipedLeftArm.rotateAngleX = bipedLeftArm.rotateAngleX*.5f-.9424779f;
				bipedLeftArm.rotateAngleY = PI/6;
			}
			if(illager.isAiming())
			{
				bipedRightArm.rotateAngleX = -1.39626f+bipedHead.rotateAngleX;
				bipedRightArm.rotateAngleY = -.08726f+bipedHead.rotateAngleY;
			}
		}
	}
	public static class Fusilier extends Pillager
	{
		@Override
		protected void pose(EntityEngineerIllager illager)
		{
			if(illager.isAiming())
			{
				bipedRightArm.rotateAngleY = -.3f+bipedHead.rotateAngleY;
				bipedLeftArm.rotateAngleY = .6f+bipedHead.rotateAngleY;
				bipedRightArm.rotateAngleX = -PI/2+bipedHead.rotateAngleX+.1f;
				bipedLeftArm.rotateAngleX = -1.5f+bipedHead.rotateAngleX;
			}
			else
				bipedRightArm.rotateAngleX = -.87266f;
		}
	}

	protected void setHead(float hatSize)
	{
		bipedHead = new ModelRenderer(this);
		bipedHead.setTextureOffset(0, 0).addBox(-4, -10, -4, 8, 10, 8);
		bipedHead.setTextureOffset(32, 0).addBox(-4, -10, -4, 8, 12, 8, hatSize);
		bipedHead.setTextureOffset(24, 0).addBox(-1, -3, -6, 2, 4, 2);
	}
	/** @param layers the place on the texture and size of each layer */
	protected ModelRenderer createLimb(float pivotX, float pivotY, float left, boolean mirrored, float... layers)
	{
		ModelRenderer limb = new ModelRenderer(this);
		limb.mirror = mirrored;
		for(int i = 0; i < layers.length; i += 3)
			limb.setTextureOffset((int)layers[i], (int)layers[i+1]).addBox(left, pivotY > 10?0: -2, -2, 4, 12, 4, layers[i+2]);
		limb.setRotationPoint(pivotX, pivotY, 0);
		return limb;
	}
	/** Moves the arms after they swing like those of everyone */
	protected void pose(EntityEngineerIllager illager)
	{
	}

	@Override
	public void setRotationAngles(float limbSwing, float swingAmount, float age, float headYaw, float headPitch, float scale, Entity entity)
	{
		bipedHead.rotateAngleY = headYaw*PI/180;
		bipedHead.rotateAngleX = headPitch*PI/180;
		bipedRightArm.rotateAngleY = bipedLeftArm.rotateAngleY = bipedRightArm.rotateAngleZ = bipedLeftArm.rotateAngleZ = 0;
		bipedRightLeg.rotateAngleZ = bipedLeftLeg.rotateAngleZ = 0;
		if(isRiding)
		{
			bipedRightArm.rotateAngleX = bipedLeftArm.rotateAngleX = -PI/5;
			bipedRightLeg.rotateAngleX = bipedLeftLeg.rotateAngleX = -1.4137167f;
			bipedRightLeg.rotateAngleY = PI/10;
			bipedLeftLeg.rotateAngleY = -PI/10;
			bipedRightLeg.rotateAngleZ = .07853982f;
			bipedLeftLeg.rotateAngleZ = -.07853982f;
		}
		else
		{
			bipedRightArm.rotateAngleX = MathHelper.cos(limbSwing*.6662f+PI)*swingAmount;
			bipedLeftArm.rotateAngleX = MathHelper.cos(limbSwing*.6662f)*swingAmount;
			bipedRightLeg.rotateAngleX = MathHelper.cos(limbSwing*.6662f)*.7f*swingAmount;
			bipedLeftLeg.rotateAngleX = MathHelper.cos(limbSwing*.6662f+PI)*.7f*swingAmount;
			bipedRightLeg.rotateAngleY = bipedLeftLeg.rotateAngleY = 0;
		}
		if(entity instanceof EntityEngineerIllager)
			pose((EntityEngineerIllager)entity);
	}
}
