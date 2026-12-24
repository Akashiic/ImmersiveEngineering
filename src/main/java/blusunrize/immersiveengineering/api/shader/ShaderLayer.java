package blusunrize.immersiveengineering.api.shader;

import com.google.common.base.Preconditions;
import net.minecraft.util.ResourceLocation;

/** One pass of a {@link ShaderCase} */
public class ShaderLayer
{
	private final ResourceLocation texture;
	private final int colour;
	private double[] textureBounds;
	private double[] cutoutBounds;

	/**
	 * @param texture name of an icon on the sheet of the blocks, a whole path if the case isn't stitched, or null for the texture of the model
	 * @param colour  ARGB
	 */
	public ShaderLayer(ResourceLocation texture, int colour)
	{
		this.texture = texture;
		this.colour = colour;
		setTextureBounds(ShaderRegistry.defaultLayerBounds.get(texture));
	}

	/** Shows this layer only on a part of the texture sheet of the model: from u, v to u, v, between 0 and 1 */
	public ShaderLayer setTextureBounds(double... bounds)
	{
		if(bounds==null)
			return this;
		Preconditions.checkArgument(bounds.length==4);
		textureBounds = bounds;
		return this;
	}
	public double[] getTextureBounds()
	{
		return textureBounds;
	}
	/** Takes only a part of the texture for the bounds, for when they aren't square */
	public ShaderLayer setCutoutBounds(double... bounds)
	{
		if(bounds==null)
			return this;
		Preconditions.checkArgument(bounds.length==4);
		cutoutBounds = bounds;
		return this;
	}
	public double[] getCutoutBounds()
	{
		return cutoutBounds;
	}

	public ResourceLocation getTexture()
	{
		return texture;
	}
	/** @return ARGB */
	public int getColour()
	{
		return colour;
	}
	/** Whether the colour changes with time */
	public boolean isDynamicLayer()
	{
		return false;
	}
	public boolean isTranslucent()
	{
		return false;
	}
}
