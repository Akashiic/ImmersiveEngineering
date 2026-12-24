package blusunrize.immersiveengineering.api.shader.impl;

import java.util.Collection;

import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;

public class ShaderCaseRevolver extends ShaderCase
{
	public static final ResourceLocation TYPE = new ResourceLocation("immersiveengineering", "revolver");

	public ShaderCaseRevolver(ShaderLayer... layers)
	{
		super(layers);
	}
	public ShaderCaseRevolver(Collection<ShaderLayer> layers)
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
		//The first pass is just for the grip
		if(pass==0)
			return "frame".equals(modelPart)||"bayonet_attachment".equals(modelPart);
		//The third pass is just for the blade of the bayonet
		if(pass==2)
			return "player_bayonet".equals(modelPart)||"dev_bayonet".equals(modelPart);
		return true;
	}
}
