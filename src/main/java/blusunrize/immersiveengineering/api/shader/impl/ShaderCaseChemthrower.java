package blusunrize.immersiveengineering.api.shader.impl;

import java.util.Collection;

import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;

public class ShaderCaseChemthrower extends ShaderCase
{
	public static final ResourceLocation TYPE = new ResourceLocation("immersiveengineering", "chemthrower");
	public boolean renderCageOnBase = true;
	/** Whether the tanks have only the last layer instead of all others */
	public boolean tanksUncoloured = false;

	public ShaderCaseChemthrower(ShaderLayer... layers)
	{
		super(layers);
	}
	public ShaderCaseChemthrower(Collection<ShaderLayer> layers)
	{
		super(layers);
	}

	@Override
	public ResourceLocation getShaderType()
	{
		return TYPE;
	}
	@Override
	public boolean shouldRenderGroupForPass(String modelPart, int pass)
	{
		if("grip".equals(modelPart))
			return pass==0;
		//The first pass is just for the grip
		if(pass==0)
			return false;
		//Useful for a cage that is different from the base one
		if(pass==1&&"cage".equals(modelPart))
			return renderCageOnBase;
		if("tanks".equals(modelPart))
			return tanksUncoloured==(pass==layers.length-1);
		return true;
	}
}
