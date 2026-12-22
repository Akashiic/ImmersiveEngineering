package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.redstone.RedstoneNetworkHandler;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;

/** Remembers a signal until another channel resets it */
public class TileEntityRedstoneStateCell extends TileEntityConnectorRedstone
{
	public int setChannel = 0;
	public int resetChannel = 0;
	private boolean wasToggled = false;

	@Override
	public void updateEntity()
	{
		super.updateEntity();
		if(!worldObj.isRemote && output>0 && (worldObj.getTotalWorldTime()&31)==((xCoord^zCoord)&31))
		{
			ForgeDirection dir = getDirection();
			((WorldServer)worldObj).func_147487_a("reddust", xCoord+.5+dir.offsetX*.25, yCoord+.5+dir.offsetY*.25, zCoord+.5+dir.offsetZ*.25, 4, .05, .05, .05, 0);
		}
	}
	@Override
	protected boolean isRSInput()
	{
		return false;
	}
	@Override
	protected boolean isRSOutput()
	{
		return false;
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return false;
	}
	@Override
	public void onChange(ConnectionPoint point, RedstoneNetworkHandler handler)
	{
		if(worldObj.isRemote)
			return;
		int set = handler.getValue(setChannel), reset = handler.getValue(resetChannel);
		int oldOutput = output;
		if(setChannel==resetChannel)
		{
			if(set<=0)
				wasToggled = false;
			else if(!wasToggled)
			{
				output = output>0?0: set;
				wasToggled = true;
			}
		}
		else if(set>0)
			output = set;
		else if(reset>0)
			output = 0;
		if(!isInvalid() && output!=oldOutput)
			rsDirty = true;
	}
	@Override
	public void updateInput(byte[] signals, ConnectionPoint point)
	{
		signals[channel] = (byte)output;
		rsDirty = false;
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(message.hasKey("setChannel"))
			setChannel = message.getInteger("setChannel")&15;
		if(message.hasKey("resetChannel"))
			resetChannel = message.getInteger("resetChannel")&15;
		super.receiveMessageFromClient(message);
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		return getOffset(.25-type.getRenderDiameter()/2);
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(getConnectorBox(getFacing(), .875));
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]+"]";
	}
	@Override
	protected String[] describe()
	{
		return new String[]{RedstoneChannels.describe("_set", setChannel), RedstoneChannels.describe("_reset", resetChannel), RedstoneChannels.describe("_output", channel)};
	}
	@Override
	public int[][] overrideVoltmeterRead()
	{
		return new int[][]{{channel, output}};
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		setChannel = nbt.getInteger("setChannel")&15;
		resetChannel = nbt.getInteger("resetChannel")&15;
		wasToggled = nbt.getBoolean("wasToggled");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setInteger("setChannel", setChannel);
		nbt.setInteger("resetChannel", resetChannel);
		nbt.setBoolean("wasToggled", wasToggled);
	}
}
