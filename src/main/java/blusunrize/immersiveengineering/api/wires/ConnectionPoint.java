package blusunrize.immersiveengineering.api.wires;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;

/** One of the points of a block that wires can be attached to. The position is never to be changed */
public final class ConnectionPoint implements Comparable<ConnectionPoint>
{
	public final ChunkCoordinates position;
	public final int index;

	public ConnectionPoint(ChunkCoordinates position, int index)
	{
		this.position = position;
		this.index = index;
	}
	public ConnectionPoint(int x, int y, int z, int index)
	{
		this(new ChunkCoordinates(x, y, z), index);
	}
	public ConnectionPoint(NBTTagCompound nbt)
	{
		this(nbt.getInteger("x"), nbt.getInteger("y"), nbt.getInteger("z"), nbt.getInteger("index"));
	}

	public NBTTagCompound createTag()
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("x", position.posX);
		nbt.setInteger("y", position.posY);
		nbt.setInteger("z", position.posZ);
		nbt.setInteger("index", index);
		return nbt;
	}

	public int getX()
	{
		return position.posX;
	}
	public int getY()
	{
		return position.posY;
	}
	public int getZ()
	{
		return position.posZ;
	}

	@Override
	public int compareTo(ConnectionPoint o)
	{
		int block = position.compareTo(o.position);
		return block!=0?block: Integer.compare(index, o.index);
	}
	@Override
	public boolean equals(Object o)
	{
		return o instanceof ConnectionPoint && ((ConnectionPoint)o).index==index && ((ConnectionPoint)o).position.equals(position);
	}
	@Override
	public int hashCode()
	{
		return 31*(31*(31*position.posX+position.posY)+position.posZ)+index;
	}
	@Override
	public String toString()
	{
		return "["+position.posX+", "+position.posY+", "+position.posZ+"; "+index+"]";
	}
}
