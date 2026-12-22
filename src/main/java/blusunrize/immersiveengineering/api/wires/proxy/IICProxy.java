package blusunrize.immersiveengineering.api.wires.proxy;

import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.WireType;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/** Stands in the network for a connector in a chunk that is not loaded */
public class IICProxy implements IImmersiveConnectable
{
	private final World world;
	private final ChunkCoordinates pos;
	private final List<Connection> internal;
	private final List<ConnectionPoint> points;

	public IICProxy(World world, ChunkCoordinates pos, Collection<Connection> internal, Collection<ConnectionPoint> points)
	{
		this.world = world;
		this.pos = pos;
		this.internal = new ArrayList<Connection>(internal);
		this.points = new ArrayList<ConnectionPoint>(points);
	}
	public IICProxy(World world, NBTTagCompound nbt)
	{
		this(world, new ChunkCoordinates(nbt.getInteger("x"), nbt.getInteger("y"), nbt.getInteger("z")),
				Collections.<Connection>emptyList(), Collections.<ConnectionPoint>emptyList());
		NBTTagList list = nbt.getTagList("internal", 10);
		for(int i=0; i<list.tagCount(); i++)
			internal.add(new Connection(list.getCompoundTagAt(i)));
		list = nbt.getTagList("points", 10);
		for(int i=0; i<list.tagCount(); i++)
			points.add(new ConnectionPoint(list.getCompoundTagAt(i)));
	}
	public NBTTagCompound writeToNBT()
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("x", pos.posX);
		nbt.setInteger("y", pos.posY);
		nbt.setInteger("z", pos.posZ);
		NBTTagList list = new NBTTagList();
		for(Connection connection : internal)
			list.appendTag(connection.toNBT());
		nbt.setTag("internal", list);
		list = new NBTTagList();
		for(ConnectionPoint point : points)
			list.appendTag(point.createTag());
		nbt.setTag("points", list);
		return nbt;
	}

	/** Loads the chunk of the tile for a moment, because the tile has to know that it lost a wire */
	@Override
	public void removeCable(Connection connection, ConnectionPoint attachedPoint)
	{
		if(world==null || world.isRemote)
			return;
		TileEntity tile = world.getTileEntity(pos.posX, pos.posY, pos.posZ);
		if(tile instanceof IImmersiveConnectable)
			((IImmersiveConnectable)tile).removeCable(connection, attachedPoint);
	}

	@Override
	public boolean canConnect()
	{
		return false;
	}
	@Override
	public ChunkCoordinates getConnectionMaster(WireType cableType, TargetingInfo target)
	{
		return pos;
	}
	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return false;
	}
	@Override
	public void connectCable(WireType cableType, ConnectionPoint target, IImmersiveConnectable other, ConnectionPoint otherTarget)
	{
	}
	@Override
	public ConnectionPoint getTargetedPoint(TargetingInfo info, ChunkCoordinates offset)
	{
		return null;
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		return Vec3.createVectorHelper(.5, .5, .5);
	}
	@Override
	public Collection<ChunkCoordinates> getIgnored(IImmersiveConnectable other)
	{
		return Collections.singleton(pos);
	}
	@Override
	public Collection<ConnectionPoint> getConnectionPoints()
	{
		return points;
	}
	@Override
	public Collection<Connection> getInternalConnections()
	{
		return internal;
	}
	@Override
	public Collection<ResourceLocation> getRequestedHandlers()
	{
		return Collections.emptyList();
	}
	@Override
	public boolean isProxy()
	{
		return true;
	}
	@Override
	public ChunkCoordinates getPosition()
	{
		return pos;
	}
}
