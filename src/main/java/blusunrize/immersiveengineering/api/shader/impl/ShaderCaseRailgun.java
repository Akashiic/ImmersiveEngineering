package blusunrize.immersiveengineering.api.shader.impl;

import java.util.Collection;

import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;

public class ShaderCaseRailgun extends ShaderCase
{
	public static final ResourceLocation TYPE = new ResourceLocation("immersiveengineering", "railgun");

	public ShaderCaseRailgun(ShaderLayer... layers)
	{
		super(layers);
	}
	public ShaderCaseRailgun(Collection<ShaderLayer> layers)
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
		//These parts only have the uncoloured pass
		if("sled".equals(modelPart)||"wires".equals(modelPart)||"tubes".equals(modelPart))
			return pass==layers.length-1;
		return "grip".equals(modelPart)==(pass==0);
	}
}
