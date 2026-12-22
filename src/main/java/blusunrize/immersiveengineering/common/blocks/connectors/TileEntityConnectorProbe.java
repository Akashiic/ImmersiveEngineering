package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;

/** Reads like a comparator into one channel and writes another as a redstone signal */
public class TileEntityConnectorProbe extends TileEntityConnectorRedstone
{
	public int sendingChannel = 0;
	public int threshold = 0;
	private int lastOutput = 0;

	@Override
	public void updateEntity()
	{
		super.updateEntity();
		if(worldObj.isRemote || (worldObj.getTotalWorldTime()&7)!=((xCoord^zCoord)&7))
			return;
		int read = readComparator();
		if(read<threshold)
			read = 0;
		if(read!=lastOutput)
		{
			lastOutput = read;
			rsDirty = true;
		}
	}
	@Override
	protected boolean isRSInput()
	{
		return true;
	}
	@Override
	protected boolean isRSOutput()
	{
		return true;
	}
	private int readComparator()
	{
		ForgeDirection dir = getDirection();
		int x = xCoord+dir.offsetX, y = yCoord+dir.offsetY, z = zCoord+dir.offsetZ;
		if(!worldObj.blockExists(x, y, z))
			return 0;
		Block block = worldObj.getBlock(x, y, z);
		int side = getFacing()^1;
		if(block.hasComparatorInputOverride())
			return block.getComparatorInputOverride(worldObj, x, y, z, side);
		x += dir.offsetX;
		y += dir.offsetY;
		z += dir.offsetZ;
		if(!block.isNormalCube() || !worldObj.blockExists(x, y, z))
			return 0;
		block = worldObj.getBlock(x, y, z);
		if(block.hasComparatorInputOverride())
			return block.getComparatorInputOverride(worldObj, x, y, z, side);
		if(!block.isAir(worldObj, x, y, z))
			return 0;
		//Item frames do not have a signal on this version, so take the one of later ones: 1 and how far the item is turned
		List<?> frames = worldObj.getEntitiesWithinAABB(EntityItemFrame.class, AxisAlignedBB.getBoundingBox(x, y, z, x+1, y+1, z+1));
		EntityItemFrame frame = frames.size()==1?(EntityItemFrame)frames.get(0): null;
		return frame==null || frame.getDisplayedItem()==null?0: 1+frame.getRotation()*2;
	}
	@Override
	public void updateInput(byte[] signals, ConnectionPoint point)
	{
		signals[sendingChannel] = (byte)lastOutput;
		rsDirty = false;
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(message.hasKey("sendingChannel"))
			sendingChannel = message.getInteger("sendingChannel")&15;
		if(message.hasKey("threshold"))
			threshold = MathHelper.clamp_int(message.getInteger("threshold"), 0, 15);
		super.receiveMessageFromClient(message);
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		return getOffset(.375-type.getRenderDiameter()/2);
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(getConnectorBox(getFacing(), 1, .28125));
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]+"]";
	}
	@Override
	public int getTint(String part)
	{
		return "colour_in".equals(part)?RedstoneChannels.getColour(channel): "colour_out".equals(part)?RedstoneChannels.getColour(sendingChannel): 0xffffff;
	}
	@Override
	protected String[] describe()
	{
		return new String[]{RedstoneChannels.describe("_receiving", channel), RedstoneChannels.describe("_sending", sendingChannel)};
	}
	@Override
	public int[][] overrideVoltmeterRead()
	{
		return new int[][]{{channel, output}, {sendingChannel, lastOutput}};
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		sendingChannel = nbt.getInteger("sendingChannel")&15;
		threshold = nbt.getInteger("threshold");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setInteger("sendingChannel", sendingChannel);
		nbt.setInteger("threshold", threshold);
	}
}
