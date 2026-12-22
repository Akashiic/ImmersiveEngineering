package blusunrize.immersiveengineering.common.util;

/** Remembers for each side of a block whether its signals changed */
public class DirtySides
{
	private int dirty = 63;

	public void markAll()
	{
		dirty = 63;
	}
	public boolean poll(int side)
	{
		boolean was = (dirty>>side&1)!=0;
		dirty &= ~(1<<side);
		return was;
	}
}
