package blusunrize.immersiveengineering.api;

import net.minecraft.util.ChunkCoordinates;

/**
 * Block coordinates that also carry their dimension, so caches shared by every loaded world never mix two blocks at
 * the same position in different dimensions. Never equal to a plain {@link ChunkCoordinates} used as a key.
 */
public class DimensionChunkCoordinates extends ChunkCoordinates
{
	public final int dimension;

	public DimensionChunkCoordinates(int dimension, ChunkCoordinates pos)
	{
		super(pos);
		this.dimension = dimension;
	}

	@Override
	public boolean equals(Object o)
	{
		return o instanceof DimensionChunkCoordinates && ((DimensionChunkCoordinates)o).dimension==dimension && super.equals(o);
	}

	@Override
	public int hashCode()
	{
		return 31*super.hashCode()+dimension;
	}
}
