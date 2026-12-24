package blusunrize.immersiveengineering.client.models;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelVillager;

/** The common villager with the hat of later versions */
public class ModelVillagerClothes extends ModelVillager
{
	private static final float HAT_SIZE = .51f;

	public ModelVillagerClothes()
	{
		super(0);
		ModelRenderer hat = new ModelRenderer(this, 32, 0).setTextureSize(64, 64);
		hat.addBox(-4, -10, -4, 8, 10, 8, HAT_SIZE);
		ModelRenderer rim = new ModelRenderer(this, 30, 47).setTextureSize(64, 64);
		rim.addBox(-8, -8, -6, 16, 16, 1);
		rim.rotateAngleX = (float)-Math.PI/2;
		hat.addChild(rim);
		villagerHead.addChild(hat);
	}
}
