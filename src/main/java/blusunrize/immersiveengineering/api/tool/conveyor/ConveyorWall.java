package blusunrize.immersiveengineering.api.tool.conveyor;

import net.minecraftforge.common.util.ForgeDirection;

public enum ConveyorWall
{
	LEFT,
	RIGHT;

	/** @return the side of a conveyor that this wall is on */
	public ForgeDirection getSide(ForgeDirection facing)
	{
		return facing.getRotation(this==LEFT?ForgeDirection.DOWN: ForgeDirection.UP);
	}
}
