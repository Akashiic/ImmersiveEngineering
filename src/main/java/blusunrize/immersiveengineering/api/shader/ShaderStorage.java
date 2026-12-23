package blusunrize.immersiveengineering.api.shader;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

/** Items keep only the name of their shader */
class ShaderStorage
{
	private static final String KEY = "shader";

	static void setShader(ItemStack stack, ResourceLocation shader)
	{
		if(shader!=null)
		{
			if(!stack.hasTagCompound())
				stack.setTagCompound(new NBTTagCompound());
			stack.getTagCompound().setString(KEY, shader.toString());
		}
		else if(stack.hasTagCompound())
		{
			stack.getTagCompound().removeTag(KEY);
			if(stack.getTagCompound().hasNoTags())
				stack.setTagCompound(null);
		}
	}
	static ResourceLocation getShader(ItemStack stack)
	{
		String name = stack.hasTagCompound()?stack.getTagCompound().getString(KEY): "";
		return name.isEmpty()?null: new ResourceLocation(name);
	}
}
