package blusunrize.immersiveengineering.common.blocks.cloth;

import net.minecraft.util.ChunkCoordinates;
import blusunrize.immersiveengineering.common.blocks.TileEntityImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;

public class TileEntityBalloon extends TileEntityImmersiveConnectable
{
	public int style = 0;
	public byte colour0 = 15;
	public byte colour1 = 15;
	public ItemStack shader;

	@Override
	public boolean canUpdate()
	{
		return false;
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt,descPacket);
		style = nbt.getInteger("style");
		colour0 = nbt.getByte("colour0");
		colour1 = nbt.getByte("colour1");
		shader = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("shader"));
	}

	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt,descPacket);
		nbt.setInteger("style",style);
		nbt.setByte("colour0",colour0);
		nbt.setByte("colour1",colour1);
		if(shader!=null)
		{
			NBTTagCompound shaderTag = shader.writeToNBT(new NBTTagCompound());
			nbt.setTag("shader", shaderTag);
		}
	}
	
	@Override
	public boolean receiveClientEvent(int id, int arg)
	{
		if(id==0)
		{
			this.worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
			return true;
		}
		return super.receiveClientEvent(id, arg);
	}
	
	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return WireType.STRUCTURE_CATEGORY.equals(cableType.getCategory());
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		int dx = other.getX()-xCoord, dy = other.getY()-yCoord, dz = other.getZ()-zCoord;
		if(dy<0 && Math.sqrt(dx*dx+dz*dz)/-dy<2.5)
			return Vec3.createVectorHelper(.5, .09375, .5);
		if(Math.abs(dz)>Math.abs(dx))
			return Vec3.createVectorHelper(.5, .09375, dz>0?.78125: .21875);
		return Vec3.createVectorHelper(dx>0?.78125: .21875, .09375, .5);
	}
}
