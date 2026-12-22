package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.IEnergyWire;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.LimitingEnergyConnector;

/** Joins a wire of a higher voltage with one of a lower. Active is mirrored. */
public abstract class TileEntityAbstractTransformer extends TileEntityWired implements LimitingEnergyConnector
{
	protected static final int RIGHT = 0;
	protected static final int LEFT = 1;

	/** By the numbers of the points */
	protected final WireType[] types = new WireType[2];

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	protected String getHigherCategory()
	{
		return WireType.MV_CATEGORY;
	}
	protected boolean isAcceptableLower(String category)
	{
		return WireType.LV_CATEGORY.equals(category);
	}
	@Override
	public double getPowerLimit()
	{
		if(types[LEFT]==null || types[RIGHT]==null)
			return 0;
		return Math.min(((IEnergyWire)types[LEFT]).getTransferRate(), ((IEnergyWire)types[RIGHT]).getTransferRate());
	}
	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		if(types[target.index]!=null)
			return false;
		WireType other = types[1-target.index];
		String category = cableType.getCategory();
		boolean higher = getHigherCategory().equals(category);
		if(other==null)
			return higher || isAcceptableLower(category);
		return higher!=getHigherCategory().equals(other.getCategory()) && (higher || isAcceptableLower(category));
	}
	@Override
	public void connectCable(WireType cableType, ConnectionPoint target, IImmersiveConnectable other, ConnectionPoint otherTarget)
	{
		types[target.index] = cableType;
		markDirty();
		updateMirrored();
	}
	@Override
	public void removeCable(Connection connection, ConnectionPoint attachedPoint)
	{
		if(connection==null)
			types[LEFT] = types[RIGHT] = null;
		else
			types[attachedPoint.index] = null;
		markDirty();
		if(isInvalid())
			return;
		updateMirrored();
		sendUpdate();
	}
	protected void updateMirrored()
	{
	}
	@Override
	public Collection<ConnectionPoint> getConnectionPoints()
	{
		return dummy!=0?Collections.<ConnectionPoint>emptyList(): Arrays.asList(getPoint(RIGHT), getPoint(LEFT));
	}
	@Override
	public Collection<Connection> getInternalConnections()
	{
		return dummy!=0?Collections.<Connection>emptyList(): Collections.singletonList(new Connection(getPosition(), LEFT, RIGHT));
	}
	@Override
	public Collection<ResourceLocation> getRequestedHandlers()
	{
		return Collections.singleton(EnergyTransferHandler.ID);
	}
	@Override
	public boolean isSource(ConnectionPoint point)
	{
		return false;
	}
	@Override
	public boolean isSink(ConnectionPoint point)
	{
		return false;
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		types[LEFT] = nbt.hasKey("leftType")?WireType.getValue(nbt.getString("leftType")): null;
		types[RIGHT] = nbt.hasKey("rightType")?WireType.getValue(nbt.getString("rightType")): null;
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		if(types[LEFT]!=null)
			nbt.setString("leftType", types[LEFT].getUniqueName());
		if(types[RIGHT]!=null)
			nbt.setString("rightType", types[RIGHT].getUniqueName());
	}
}
