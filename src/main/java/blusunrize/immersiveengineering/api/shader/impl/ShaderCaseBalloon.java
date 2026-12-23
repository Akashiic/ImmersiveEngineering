package blusunrize.immersiveengineering.api.shader.impl;

import java.util.Collection;

import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;

public class ShaderCaseBalloon extends ShaderCase
{
	public static final ResourceLocation TYPE = new ResourceLocation("immersiveengineering", "balloon");

	public ShaderCaseBalloon(ShaderLayer... layers)
	{
		super(layers);
	}
	public ShaderCaseBalloon(Collection<ShaderLayer> layers)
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
		return true;
	}
}
