package blusunrize.immersiveengineering.api.shader.impl;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;

public class ShaderCaseMinecart extends ShaderCase
{
	public static final ResourceLocation TYPE = new ResourceLocation("immersiveengineering", "minecart");
	/** Carts that can't wear shaders */
	public static Set<Class<? extends EntityMinecart>> invalidMinecartClasses = new HashSet<>();

	/** Whether a layer shows on each side of the cart: bottom, front, back, right, left, and twice the load */
	public boolean[][] renderSides = new boolean[0][];
	/** Whether a layer is mirrored on the opposite side */
	public boolean[] mirrorSideForPass = new boolean[0];

	public ShaderCaseMinecart(ShaderLayer... layers)
	{
		super(layers);
		insertBooleans(0, this.layers.length);
	}
	public ShaderCaseMinecart(Collection<ShaderLayer> layers)
	{
		super(layers);
		insertBooleans(0, this.layers.length);
	}

	@Override
	public ShaderCase addLayers(int index, ShaderLayer... addedLayers)
	{
		insertBooleans(index, addedLayers.length);
		return super.addLayers(index, addedLayers);
	}
	private void insertBooleans(int index, int count)
	{
		boolean[][] sides = new boolean[renderSides.length+count][];
		boolean[] mirror = new boolean[sides.length];
		for(int i = 0; i < sides.length; i++)
			if(i >= index&&i < index+count)
			{
				Arrays.fill(sides[i] = new boolean[7], true);
				mirror[i] = true;
			}
			else
			{
				sides[i] = renderSides[i < index?i: i-count];
				mirror[i] = mirrorSideForPass[i < index?i: i-count];
			}
		renderSides = sides;
		mirrorSideForPass = mirror;
	}

	@Override
	public ResourceLocation getShaderType()
	{
		return TYPE;
	}
	@Override
	public boolean stitchIntoSheet()
	{
		return false;
	}
	/** @param modelPart the number of the side */
	@Override
	public boolean shouldRenderGroupForPass(String modelPart, int pass)
	{
		return renderSides[pass][Integer.parseInt(modelPart)];
	}
}
