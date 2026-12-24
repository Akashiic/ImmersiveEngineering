package blusunrize.immersiveengineering.common.entities;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

/** Lets minecarts wear shaders */
public class EntityPropertiesShaderCart implements IExtendedEntityProperties
{
	public static final String PROPERTY_NAME = "IEShaderMinecart";
	private static final String KEY = "ie:shader";
	private ResourceLocation shader;

	/** @return null for things that can't wear a shader */
	public static EntityPropertiesShaderCart get(Entity entity)
	{
		return entity==null?null: (EntityPropertiesShaderCart)entity.getExtendedProperties(PROPERTY_NAME);
	}

	/** @return the name of the shader, or null */
	public ResourceLocation getShader()
	{
		return shader;
	}
	public void setShader(ResourceLocation shader)
	{
		this.shader = shader;
	}

	@Override
	public void init(Entity entity, World world)
	{
	}
	@Override
	public void saveNBTData(NBTTagCompound compound)
	{
		if(shader!=null)
			compound.setString(KEY, shader.toString());
	}
	@Override
	public void loadNBTData(NBTTagCompound compound)
	{
		shader = compound.hasKey(KEY)?new ResourceLocation(compound.getString(KEY)): null;
	}
}
