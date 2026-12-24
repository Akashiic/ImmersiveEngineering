package blusunrize.immersiveengineering.common.util;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry.ShaderRegistryEntry;

/** Lets shaders show what is special about them */
public class ShaderEffects
{
	/** @param dir that something flies to, or null */
	public static void show(World world, ItemStack stack, Vec3 pos, Vec3 dir, float scale)
	{
		ShaderRegistryEntry shader = ShaderRegistry.getStoredShader(stack);
		if(shader!=null)
			shader.getEffectFunction().execute(world, stack, ((IShaderEquipableItem)stack.getItem()).getShaderType(), pos, dir, scale);
	}
	/** The same for blocks */
	public static void show(World world, ResourceLocation name, ResourceLocation type, Vec3 pos, Vec3 dir, float scale)
	{
		ShaderRegistryEntry shader = name==null?null: ShaderRegistry.shaderRegistry.get(name);
		if(shader!=null)
			shader.getEffectFunction().execute(world, null, type, pos, dir, scale);
	}
}
