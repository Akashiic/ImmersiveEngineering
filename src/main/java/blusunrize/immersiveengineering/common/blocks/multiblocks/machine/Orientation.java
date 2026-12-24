package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

/** How a multiblock lies in the world: it is mirrored from left to right first and then turned */
public final class Orientation
{
	/** The side of the world that the front points to, from 2 to 5 */
	public final int front;
	public final boolean mirrored;

	private Orientation(int front, boolean mirrored)
	{
		this.front = front;
		this.mirrored = mirrored;
	}

	private static final Orientation[] ALL = new Orientation[8];
	static
	{
		for(int i=0; i<8; i++)
			ALL[i] = new Orientation((i&3)+2, (i&4)!=0);
	}
	public static Orientation of(int front, boolean mirrored)
	{
		return ALL[(front-2&3)|(mirrored?4: 0)];
	}

	/** A number from 0 to 7 */
	public int index()
	{
		return front-2|(mirrored?4: 0);
	}

	/** The way in the world */
	public Cell toWorld(Cell offset)
	{
		int x = mirrored?-offset.x: offset.x;
		switch(front)
		{
			case 3:
				return new Cell(-x, offset.y, -offset.z);
			case 4:
				return new Cell(offset.z, offset.y, -x);
			case 5:
				return new Cell(-offset.z, offset.y, x);
			default:
				return new Cell(x, offset.y, offset.z);
		}
	}
	/** The opposite of {@link #toWorld(Cell)} */
	public Cell fromWorld(Cell offset)
	{
		int x, z;
		switch(front)
		{
			case 3:
				x = -offset.x;
				z = -offset.z;
				break;
			case 4:
				x = -offset.z;
				z = offset.x;
				break;
			case 5:
				x = offset.z;
				z = -offset.x;
				break;
			default:
				x = offset.x;
				z = offset.z;
		}
		return new Cell(mirrored?-x: x, offset.y, z);
	}

	/** A point, counted from the low corner of the first block, where blocks reach from 0 to 1 */
	public Vec3 toWorld(double x, double y, double z)
	{
		if(mirrored)
			x = 1-x;
		switch(front)
		{
			case 3:
				return Vec3.createVectorHelper(1-x, y, 1-z);
			case 4:
				return Vec3.createVectorHelper(z, y, 1-x);
			case 5:
				return Vec3.createVectorHelper(1-z, y, x);
			default:
				return Vec3.createVectorHelper(x, y, z);
		}
	}
	public AxisAlignedBB toWorld(AxisAlignedBB box)
	{
		Vec3 a = toWorld(box.minX, box.minY, box.minZ), b = toWorld(box.maxX, box.maxY, box.maxZ);
		return AxisAlignedBB.getBoundingBox(Math.min(a.xCoord, b.xCoord), a.yCoord, Math.min(a.zCoord, b.zCoord),
				Math.max(a.xCoord, b.xCoord), b.yCoord, Math.max(a.zCoord, b.zCoord));
	}

	/** @return the side of the world, from 0 to 5 */
	public int toWorld(Face face)
	{
		return sideOf(toWorld(face.step));
	}
	/** @return null if the side is not one from 0 to 5 */
	public Face faceAt(int side)
	{
		if(side<0||side>5)
			return null;
		for(Face face : Face.values())
			if(toWorld(face)==side)
				return face;
		return null;
	}
	/** Turns a side that is meant for a machine with its front in the north */
	public int turn(int side)
	{
		return sideOf(toWorld(stepOf(side)));
	}

	public static Cell stepOf(int side)
	{
		return new Cell(side==4?-1: side==5?1: 0, side==0?-1: side==1?1: 0, side==2?-1: side==3?1: 0);
	}
	private static int sideOf(Cell step)
	{
		return step.y<0?0: step.y>0?1: step.z<0?2: step.z>0?3: step.x<0?4: 5;
	}
}
