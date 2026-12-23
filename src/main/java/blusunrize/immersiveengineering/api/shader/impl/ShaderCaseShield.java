package blusunrize.immersiveengineering.api.shader.impl;

import java.util.Collection;

import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;

public class ShaderCaseShield extends ShaderCase
{
	public static final ResourceLocation TYPE = new ResourceLocation("immersiveengineering", "shield");

	public ShaderCaseShield(ShaderLayer... layers)
	{
		super(layers);
	}
	public ShaderCaseShield(Collection<ShaderLayer> layers)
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
		return pass==layers.length-1||!"flash".equals(modelPart)&&!"shock".equals(modelPart);
	}
}
