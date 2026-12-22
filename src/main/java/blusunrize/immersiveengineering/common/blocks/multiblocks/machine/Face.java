package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

/** A side of a multiblock, seen from its front */
public enum Face
{
	FRONT(0, 0, -1),
	LEFT(1, 0, 0),
	BACK(0, 0, 1),
	RIGHT(-1, 0, 0),
	UP(0, 1, 0),
	DOWN(0, -1, 0);

	/** The way to the next block on this side */
	public final Cell step;

	Face(int x, int y, int z)
	{
		this.step = new Cell(x, y, z);
	}

	public Face opposite()
	{
		switch(this)
		{
			case FRONT:
				return BACK;
			case BACK:
				return FRONT;
			case LEFT:
				return RIGHT;
			case RIGHT:
				return LEFT;
			case UP:
				return DOWN;
			default:
				return UP;
		}
	}
}
