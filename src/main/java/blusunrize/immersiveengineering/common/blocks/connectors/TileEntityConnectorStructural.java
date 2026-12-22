package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;

public class TileEntityConnectorStructural extends TileEntityWired
{
	private float rotation = 0;

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public boolean useHammer(EntityPlayer player, int side)
	{
		if(!worldObj.isRemote)
		{
			rotation = (rotation+(player.isSneaking()?-22.5f: 22.5f))%360;
			markDirty();
			sendUpdate();
		}
		return true;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(getConnectorBox(getFacing(), .5));
	}
	@Override
	public String getLook(String canonId)
	{
		return super.getLook(canonId)+"^"+rotation;
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		return getOffset(-.125-.03125);
	}
	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return WireType.STRUCTURE_CATEGORY.equals(cableType.getCategory());
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		rotation = nbt.getFloat("rotation");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setFloat("rotation", rotation);
	}
}
