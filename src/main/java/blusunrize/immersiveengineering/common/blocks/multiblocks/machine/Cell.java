package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

/** The place of a block in a multiblock, or the way from one to another, as if the front was in the north. X goes to the east, which is the left of the machine. */
public final class Cell
{
	public final int x;
	public final int y;
	public final int z;

	public Cell(int x, int y, int z)
	{
		this.x = x;
		this.y = y;
		this.z = z;
	}

	public Cell plus(Cell other)
	{
		return new Cell(x+other.x, y+other.y, z+other.z);
	}
	public Cell minus(Cell other)
	{
		return new Cell(x-other.x, y-other.y, z-other.z);
	}
	public boolean is(int x, int y, int z)
	{
		return this.x==x&&this.y==y&&this.z==z;
	}
	public boolean isAnyOf(Cell... cells)
	{
		for(Cell cell : cells)
			if(equals(cell))
				return true;
		return false;
	}
	/** Whether it lies in the box between two corners, both of which belong to it */
	public boolean isBetween(int minX, int minY, int minZ, int maxX, int maxY, int maxZ)
	{
		return x>=minX&&x<=maxX&&y>=minY&&y<=maxY&&z>=minZ&&z<=maxZ;
	}

	@Override
	public boolean equals(Object other)
	{
		return other instanceof Cell&&((Cell)other).is(x, y, z);
	}
	@Override
	public int hashCode()
	{
		return (y*31+z)*31+x;
	}
	@Override
	public String toString()
	{
		return x+","+y+","+z;
	}
}
