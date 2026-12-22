package blusunrize.immersiveengineering.api.wires.proxy;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import java.util.Collection;

public class DefaultProxyProvider implements IICProxyProvider
{
	private final World world;

	public DefaultProxyProvider(World world)
	{
		this.world = world;
	}

	@Override
	public NBTTagCompound toNBT(IImmersiveConnectable proxy)
	{
		return ((IICProxy)proxy).writeToNBT();
	}
	@Override
	public IImmersiveConnectable fromNBT(NBTTagCompound nbt)
	{
		return new IICProxy(world, nbt);
	}
	@Override
	public IImmersiveConnectable create(ChunkCoordinates pos, Collection<Connection> internal, Collection<ConnectionPoint> points)
	{
		return new IICProxy(world, pos, internal, points);
	}
	@Override
	public IImmersiveConnectable createFor(IImmersiveConnectable connector)
	{
		return create(connector.getPosition(), connector.getInternalConnections(), connector.getConnectionPoints());
	}
}
