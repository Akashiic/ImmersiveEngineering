package blusunrize.immersiveengineering.api.wires.proxy;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;

import java.util.Collection;

/** Makes what stands in the network for connectors in chunks that are not loaded */
public interface IICProxyProvider
{
	NBTTagCompound toNBT(IImmersiveConnectable proxy);
	IImmersiveConnectable fromNBT(NBTTagCompound nbt);
	IImmersiveConnectable create(ChunkCoordinates pos, Collection<Connection> internal, Collection<ConnectionPoint> points);
	IImmersiveConnectable createFor(IImmersiveConnectable connector);
}
