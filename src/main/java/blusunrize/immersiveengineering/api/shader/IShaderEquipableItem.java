package blusunrize.immersiveengineering.api.shader;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * @author BluSunrize - 29.10.2015
 *
 * To be implemented by items can accept shaders
 */
public interface IShaderEquipableItem
{
	/**
	 * @return which kind of ShaderCase this item will accept
	 */
	ResourceLocation getShaderType();
	/**
	 * @param shader the name of the shader, or null to take it off
	 */
	default void setShader(ItemStack stack, ResourceLocation shader)
	{
		ShaderStorage.setShader(stack, shader);
	}
	/**
	 * @return the name of the shader, or null
	 */
	default ResourceLocation getShader(ItemStack stack)
	{
		return ShaderStorage.getShader(stack);
	}
}
