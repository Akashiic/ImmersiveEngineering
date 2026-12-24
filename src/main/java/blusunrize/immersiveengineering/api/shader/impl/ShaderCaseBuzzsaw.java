package blusunrize.immersiveengineering.api.shader.impl;

import java.util.Collection;

import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;

public class ShaderCaseBuzzsaw extends ShaderCase
{
	public static final ResourceLocation TYPE = new ResourceLocation("immersiveengineering", "buzzsaw");
	private int headLayers = 1;
	/** Where the upgrades show */
	private int uncolouredPass;

	public ShaderCaseBuzzsaw(ShaderLayer... layers)
	{
		super(layers);
		uncolouredPass = this.layers.length-2;
	}
	public ShaderCaseBuzzsaw(Collection<ShaderLayer> layers)
	{
		super(layers);
		uncolouredPass = this.layers.length-2;
	}

	@Override
	public ResourceLocation getShaderType()
	{
		return TYPE;
	}
	@Override
	public boolean shouldRenderGroupForPass(String modelPart, int pass)
	{
		//The last pass is just for the blades
		if("blade".equals(modelPart)||modelPart.startsWith("upgrade_blades"))
			return pass >= layers.length-headLayers;
		if(pass >= layers.length-headLayers)
			return false;
		//Upgrades only have the uncoloured pass
		if("upgrade_lube".equals(modelPart))
			return pass==uncolouredPass;
		if("grip".equals(modelPart))
			return pass==0;
		return pass!=0;
	}
	public ShaderCaseBuzzsaw addHeadLayers(ShaderLayer... addedLayers)
	{
		addLayers(layers.length, addedLayers);
		headLayers += addedLayers.length;
		return this;
	}
	@Override
	public ShaderCase addLayers(int index, ShaderLayer... addedLayers)
	{
		if(index <= uncolouredPass)
			uncolouredPass += addedLayers.length;
		return super.addLayers(index, addedLayers);
	}
	/** Unlike with other things, more layers go above the uncoloured one */
	@Override
	public int getLayerInsertionIndex()
	{
		return layers.length-headLayers;
	}
}
