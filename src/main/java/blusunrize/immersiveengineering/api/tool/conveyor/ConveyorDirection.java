package blusunrize.immersiveengineering.api.tool.conveyor;

public enum ConveyorDirection
{
	HORIZONTAL,
	UP,
	DOWN;

	/** How many blocks further up the other end is */
	public int getRise()
	{
		return this==UP?1: this==DOWN?-1: 0;
	}
}
