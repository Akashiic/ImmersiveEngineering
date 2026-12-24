package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;

public class TileEntityStructuralArm extends TileEntityIEBase
{
	public int facing = 2;
	public boolean inverted = false;

	/** A slope can be as long as anyone builds it, within what stays loaded */
	public static final int MAX_LENGTH = 128;

	/** How many blocks of the same slope follow, towards its lower or its higher end */
	public int getBlocksTo(boolean lowerEnd)
	{
		ForgeDirection fd = ForgeDirection.getOrientation(facing);
		int step = lowerEnd?1: -1;
		int length = 0;
		while(length<MAX_LENGTH)
		{
			TileEntity tile = worldObj.getTileEntity(xCoord+fd.offsetX*step*(length+1), yCoord, zCoord+fd.offsetZ*step*(length+1));
			if(!(tile instanceof TileEntityStructuralArm) || tile.getBlockMetadata()!=getBlockMetadata()
					|| ((TileEntityStructuralArm)tile).facing!=facing || ((TileEntityStructuralArm)tile).inverted!=inverted)
				break;
			length++;
		}
		return length;
	}
	/** The two steps that one block of the slope is made of */
	public AxisAlignedBB[] getSteps()
	{
		int position = getBlocksTo(true);
		double length = position+1+getBlocksTo(false);
		double lower = (position+.5)/length, upper = (position+1)/length;
		double minX = facing==4?.5: 0, maxX = facing==5?.5: 1;
		double minZ = facing==2?.5: 0, maxZ = facing==3?.5: 1;
		return inverted?
				new AxisAlignedBB[]{AxisAlignedBB.getBoundingBox(0, 1-lower, 0, 1, 1, 1), AxisAlignedBB.getBoundingBox(minX, 1-upper, minZ, maxX, 1-lower, maxZ)}:
				new AxisAlignedBB[]{AxisAlignedBB.getBoundingBox(0, 0, 0, 1, lower, 1), AxisAlignedBB.getBoundingBox(minX, lower, minZ, maxX, upper, maxZ)};
	}
	/** All blocks of a slope look different when its length changes */
	public void updateSlope()
	{
		ForgeDirection fd = ForgeDirection.getOrientation(facing);
		for(int i=-getBlocksTo(false); i<=getBlocksTo(true); i++)
			worldObj.markBlockForUpdate(xCoord+fd.offsetX*i, yCoord, zCoord+fd.offsetZ*i);
	}

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		facing = nbt.getInteger("facing");
		inverted = nbt.getBoolean("inverted");
	}

	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		nbt.setInteger("facing", facing);
		nbt.setBoolean("inverted", inverted);
	}

}
