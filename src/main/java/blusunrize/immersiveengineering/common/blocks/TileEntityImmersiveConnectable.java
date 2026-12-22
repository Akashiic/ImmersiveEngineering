package blusunrize.immersiveengineering.common.blocks;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;

/** A tile that wires end at. By default, it has one point for them. */
public abstract class TileEntityImmersiveConnectable extends TileEntityDevice implements IImmersiveConnectable
{
	public GlobalWireNetwork getNet()
	{
		return GlobalWireNetwork.getNetwork(worldObj);
	}
	protected LocalWireNetwork getLocalNet(int index)
	{
		return getNet().getLocalNet(getPoint(index));
	}
	protected ConnectionPoint getPoint(int index)
	{
		return new ConnectionPoint(xCoord, yCoord, zCoord, index);
	}
	protected boolean isFree(int index)
	{
		for(Connection connection : getLocalNet(index).getConnections(getPoint(index)))
			if(!connection.isInternal())
				return false;
		return true;
	}
	/** To be called when the points moved */
	protected void updateWireEnds()
	{
		for(ConnectionPoint point : getConnectionPoints())
			for(Connection connection : new ArrayList<Connection>(getNet().getLocalNet(point).getConnections(point)))
				if(!connection.isInternal())
					getNet().updateCatenaryData(connection);
	}

	@Override
	public void validate()
	{
		super.validate();
		getNet().onConnectorLoad(this);
	}
	@Override
	public void onChunkUnload()
	{
		super.onChunkUnload();
		getNet().onConnectorUnload(this);
	}
	@Override
	public void invalidate()
	{
		boolean wasRemoved = isInvalid();
		super.invalidate();
		if(wasRemoved || worldObj==null)
			return;
		GlobalWireNetwork net = getNet();
		if(!worldObj.isRemote)
		{
			net.removeAllConnectionsAt(this, connection -> net.drop(connection, xCoord+.5, yCoord+.5, zCoord+.5));
			net.removeConnector(this);
		}
		//The server tells about the end of the wires
		else if(WireUtils.hasAnyConnections(net, this))
			net.onConnectorUnload(this);
		else
			net.removeConnector(this);
	}
	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z)
	{
		return oldBlock!=newBlock;
	}

	@Override
	public boolean canConnect()
	{
		return true;
	}
	@Override
	public ChunkCoordinates getConnectionMaster(WireType cableType, TargetingInfo target)
	{
		return getPosition();
	}
	@Override
	public void connectCable(WireType cableType, ConnectionPoint target, IImmersiveConnectable other, ConnectionPoint otherTarget)
	{
	}
	@Override
	public void removeCable(Connection connection, ConnectionPoint attachedPoint)
	{
		this.markDirty();
	}
	@Override
	public ConnectionPoint getTargetedPoint(TargetingInfo info, ChunkCoordinates offset)
	{
		return getPoint(0);
	}
	@Override
	public Collection<ChunkCoordinates> getIgnored(IImmersiveConnectable other)
	{
		return Collections.singleton(getPosition());
	}
	@Override
	public Collection<ConnectionPoint> getConnectionPoints()
	{
		return Collections.singletonList(getPoint(0));
	}
	@Override
	public Collection<Connection> getInternalConnections()
	{
		return Collections.emptyList();
	}
	@Override
	public Collection<ResourceLocation> getRequestedHandlers()
	{
		return Collections.emptyList();
	}
	@Override
	public boolean isProxy()
	{
		return false;
	}
	@Override
	public ChunkCoordinates getPosition()
	{
		return new ChunkCoordinates(xCoord, yCoord, zCoord);
	}

	@Override
	public boolean receiveClientEvent(int id, int arg)
	{
		if(id==-1 || id>=254)
		{
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
			return true;
		}
		return false;
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox()
	{
		//The wires are drawn with their ends
		int reach = Config.getBoolean("increasedRenderboxes")?33: 1;
		return AxisAlignedBB.getBoundingBox(xCoord-reach, yCoord-reach, zCoord-reach, xCoord+1+reach, yCoord+1+reach, zCoord+1+reach);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public double getMaxRenderDistanceSquared()
	{
		return 256*256;
	}
}
