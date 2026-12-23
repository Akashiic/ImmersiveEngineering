package blusunrize.immersiveengineering.common.blocks.cloth;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;

/** The banner that wears a shader */
public class TileEntityShaderBanner extends TileEntityIEBase
{
	private ResourceLocation shader;

	/** @return the name of the shader, or null */
	public ResourceLocation getShader()
	{
		return shader;
	}
	public void setShader(ResourceLocation shader)
	{
		this.shader = shader;
		markDirty();
		worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		shader = nbt.hasKey("shader")?new ResourceLocation(nbt.getString("shader")): null;
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		if(shader!=null)
			nbt.setString("shader", shader.toString());
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox()
	{
		return AxisAlignedBB.getBoundingBox(xCoord, yCoord-1, zCoord, xCoord+1, yCoord+2, zCoord+1);
	}
}
