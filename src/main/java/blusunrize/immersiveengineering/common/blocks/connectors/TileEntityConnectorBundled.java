package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.redstone.IRedstoneBundle;
import blusunrize.immersiveengineering.api.wires.redstone.IRedstoneConnector;
import blusunrize.immersiveengineering.api.wires.redstone.RedstoneNetworkHandler;

/** Joins the wires with everything that knows all 16 channels at once */
public class TileEntityConnectorBundled extends TileEntityWired implements IRedstoneConnector
{
	/** Where bundled cables of other mods tell what they carry */
	public static final List<IBundledProvider> EXTRA_SOURCES = new ArrayList<IBundledProvider>();

	private boolean dirtyExtraSource = false;

	private RedstoneNetworkHandler getHandler()
	{
		return getLocalNet(0).getHandler(RedstoneNetworkHandler.ID, RedstoneNetworkHandler.class);
	}
	private ChunkCoordinates getAttachedPosition()
	{
		ForgeDirection dir = getDirection();
		return new ChunkCoordinates(xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ);
	}
	private IRedstoneBundle getAttached()
	{
		ChunkCoordinates pos = getAttachedPosition();
		TileEntity tile = worldObj.blockExists(pos.posX, pos.posY, pos.posZ)?worldObj.getTileEntity(pos.posX, pos.posY, pos.posZ): null;
		return tile instanceof IRedstoneBundle && ((IRedstoneBundle)tile).canConnectBundle(getFacing()^1)?(IRedstoneBundle)tile: null;
	}
	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
			return;
		IRedstoneBundle bundle = getAttached();
		if(bundle!=null && bundle.pollBundleDirty(getFacing()^1) || dirtyExtraSource)
		{
			getHandler().updateValues();
			dirtyExtraSource = false;
		}
	}
	public byte getValue(int channel)
	{
		return getHandler().getValue(channel);
	}
	@Override
	public void onChange(ConnectionPoint point, RedstoneNetworkHandler handler)
	{
		if(worldObj.isRemote)
			return;
		IRedstoneBundle bundle = getAttached();
		if(bundle!=null)
			bundle.onBundleChange(handler.getValuesExcluding(point), getFacing()^1);
		worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
		sendUpdate();
	}
	private byte[] readExtraSource()
	{
		byte[] values = null;
		ChunkCoordinates pos = getAttachedPosition();
		for(IBundledProvider source : EXTRA_SOURCES)
		{
			byte[] provided = source.getEmittedState(worldObj, pos.posX, pos.posY, pos.posZ, getFacing()^1);
			if(provided!=null)
				if(values==null)
					values = provided.clone();
				else
					RedstoneNetworkHandler.addMax(provided, values);
		}
		return values;
	}
	@Override
	public void updateInput(byte[] signals, ConnectionPoint point)
	{
		IRedstoneBundle bundle = getAttached();
		if(bundle!=null)
			bundle.updateBundleInput(signals, getFacing()^1);
		byte[] extra = readExtraSource();
		if(extra!=null)
			RedstoneNetworkHandler.addMax(extra, signals);
	}
	@Override
	public void onNeighbourChange()
	{
		if(worldObj.isRemote || EXTRA_SOURCES.isEmpty() || getAttached()!=null)
			return;
		byte[] extra = readExtraSource();
		RedstoneNetworkHandler handler = getHandler();
		for(int i=0; i<RedstoneNetworkHandler.CHANNELS; i++)
			dirtyExtraSource |= handler.getValue(i)!=(extra==null?0: extra[i]);
	}
	@Override
	public void invalidate()
	{
		super.invalidate();
		IRedstoneBundle bundle = worldObj.isRemote?null: getAttached();
		if(bundle!=null)
			bundle.onBundleChange(new byte[RedstoneNetworkHandler.CHANNELS], getFacing()^1);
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

	public interface IBundledProvider
	{
		/** @return the values of all channels, or null if there is no such cable */
		byte[] getEmittedState(World world, int x, int y, int z, int side);
	}
}
