package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.energy.IVoltmeterOverride;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.redstone.IRedstoneConnector;
import blusunrize.immersiveengineering.api.wires.redstone.RedstoneNetworkHandler;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;
import blusunrize.immersiveengineering.common.util.Utils;

/** Reads a redstone signal into one channel of its wires, or writes it from there */
public class TileEntityConnectorRedstone extends TileEntityWired implements IRedstoneConnector, IBlockOverlayText, IVoltmeterOverride
{
	public boolean isOutput = false;
	public int channel = 0;
	protected boolean rsDirty = false;
	protected int output;

	protected RedstoneNetworkHandler getHandler()
	{
		return getLocalNet(0).getHandler(RedstoneNetworkHandler.ID, RedstoneNetworkHandler.class);
	}
	@Override
	public void updateEntity()
	{
		if(!worldObj.isRemote && rsDirty)
			getHandler().updateValues();
	}
	protected boolean isRSInput()
	{
		return !isOutput;
	}
	protected boolean isRSOutput()
	{
		return isOutput;
	}

	@Override
	public int getStrongPower(int side)
	{
		return side==(getFacing()^1)?getWeakPower(side): 0;
	}
	@Override
	public int getWeakPower(int side)
	{
		return !isRSOutput() || side==getFacing()?0: output;
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return side!=(getFacing()^1);
	}
	@Override
	public void onChange(ConnectionPoint point, RedstoneNetworkHandler handler)
	{
		if(worldObj.isRemote)
			return;
		output = handler.getValue(channel);
		if(!isInvalid() && isRSOutput())
		{
			markDirty();
			sendUpdate();
			notifyNeighbours();
		}
	}
	private void notifyNeighbours()
	{
		worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
		ForgeDirection dir = getDirection();
		if(worldObj.blockExists(xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ))
			worldObj.notifyBlocksOfNeighborChange(xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ, getBlockType());
	}
	@Override
	public void updateInput(byte[] signals, ConnectionPoint point)
	{
		if(isRSInput())
			signals[channel] = (byte)getMaxRedstoneInput();
		rsDirty = false;
	}
	@Override
	protected int getRedstoneInput(int side)
	{
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		int x = xCoord+dir.offsetX, y = yCoord+dir.offsetY, z = zCoord+dir.offsetZ;
		TileEntity tile = worldObj.blockExists(x, y, z)?worldObj.getTileEntity(x, y, z): null;
		if(tile instanceof TileEntityConnectorRedstone && ((TileEntityConnectorRedstone)tile).channel==channel
				&& getLocalNet(0).getConnectors().contains(new ChunkCoordinates(x, y, z)))
			return 0;
		return super.getRedstoneInput(side);
	}
	@Override
	public void onNeighbourChange()
	{
		if(isRSInput())
			rsDirty = true;
	}

	@Override
	public boolean useScrewdriver(EntityPlayer player, int side)
	{
		if(worldObj.isRemote)
			ImmersiveEngineering.proxy.openTileScreen(this);
		return true;
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(message.hasKey("isOutput"))
			isOutput = message.getBoolean("isOutput");
		if(message.hasKey("channel"))
			channel = message.getInteger("channel")&15;
		updateAfterConfigure();
	}
	protected void updateAfterConfigure()
	{
		markDirty();
		getHandler().updateValues();
		sendUpdate();
		notifyNeighbours();
	}
	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return WireType.REDSTONE_CATEGORY.equals(cableType.getCategory());
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		return getOffset(-type.getRenderDiameter()/2);
	}
	@Override
	public Collection<ResourceLocation> getRequestedHandlers()
	{
		return Collections.singleton(RedstoneNetworkHandler.ID);
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(getConnectorBox(getFacing(), .625));
	}
	@Override
	public String getLook(String canonId)
	{
		return super.getLook(canonId)+"{cube,coloured,"+(isOutput?"io_out": "io_in")+"}";
	}
	@Override
	public int getTint(String part)
	{
		return "coloured".equals(part)?RedstoneChannels.getColour(channel): 0xffffff;
	}
	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		if(!Utils.isScrewdriver(player.getCurrentEquippedItem()))
			return null;
		return describe();
	}
	protected String[] describe()
	{
		return new String[]{RedstoneChannels.describe("", channel), StatCollector.translateToLocal(Lib.CANON_DESC+"info.blockSide.io."+(isOutput?"output": "input"))};
	}
	@Override
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}
	/** What a voltmeter shows instead of the whole net: pairs of channels and values, or null */
	public int[][] overrideVoltmeterRead()
	{
		return null;
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		isOutput = nbt.getBoolean("isOutput");
		channel = nbt.getInteger("channel")&15;
		output = nbt.getInteger("output");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setBoolean("isOutput", isOutput);
		nbt.setInteger("channel", channel);
		nbt.setInteger("output", output);
	}
}
