package blusunrize.immersiveengineering.api.shader;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public interface IShaderItem
{
	/** @return the name of the shader that the stack holds, or null */
	ResourceLocation getShaderName(ItemStack shader);
}
