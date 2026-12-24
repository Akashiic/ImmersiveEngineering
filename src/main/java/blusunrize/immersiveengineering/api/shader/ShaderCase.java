package blusunrize.immersiveengineering.api.shader;

import java.util.Collection;

import net.minecraft.util.ResourceLocation;

/** How a shader looks on one kind of thing */
public abstract class ShaderCase
{
	protected ShaderLayer[] layers;

	protected ShaderCase(ShaderLayer... layers)
	{
		this.layers = layers;
	}
	protected ShaderCase(Collection<ShaderLayer> layers)
	{
		this(layers.toArray(new ShaderLayer[0]));
	}

	public ShaderLayer[] getLayers()
	{
		return layers;
	}
	/** Adds layers below the uncoloured one */
	public ShaderCase addLayers(ShaderLayer... addedLayers)
	{
		return addLayers(getLayerInsertionIndex(), addedLayers);
	}
	public ShaderCase addLayers(int index, ShaderLayer... addedLayers)
	{
		ShaderLayer[] newLayers = new ShaderLayer[layers.length+addedLayers.length];
		System.arraycopy(layers, 0, newLayers, 0, index);
		System.arraycopy(addedLayers, 0, newLayers, index, addedLayers.length);
		System.arraycopy(layers, index, newLayers, index+addedLayers.length, layers.length-index);
		layers = newLayers;
		return this;
	}
	public int getLayerInsertionIndex()
	{
		return layers.length-1;
	}

	/** Whether a part of the model has the layer */
	public abstract boolean shouldRenderGroupForPass(String modelPart, int pass);
	public abstract ResourceLocation getShaderType();
	/** Whether the textures go to the sheet of the blocks */
	public boolean stitchIntoSheet()
	{
		return true;
	}
	public ResourceLocation getTextureReplacement(String modelPart, int pass)
	{
		return layers[pass].getTexture();
	}
	/** @return ARGB */
	public int getRenderColour(String modelPart, int pass, int original)
	{
		return layers[pass].getColour();
	}
}
