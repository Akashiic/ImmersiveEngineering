package blusunrize.immersiveengineering.api.shader;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/** Shaders can have a special effect when the thing that wears them does something */
public interface IShaderEffectFunction
{
	/**
	 * Called on the server
	 *
	 * @param item       that wears the shader, or null for blocks
	 * @param shaderType the kind of case
	 * @param dir        that the effect goes to, or null
	 */
	void execute(World world, ItemStack item, ResourceLocation shaderType, Vec3 pos, Vec3 dir, float scale);
}
