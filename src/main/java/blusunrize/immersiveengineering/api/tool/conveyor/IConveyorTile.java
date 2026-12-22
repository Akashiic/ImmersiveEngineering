package blusunrize.immersiveengineering.api.tool.conveyor;

import net.minecraftforge.common.util.ForgeDirection;

/** The tile entity of a conveyor */
public interface IConveyorTile extends IConveyorAttachable
{
	/** @return null if its type is unknown */
	IConveyorBelt getConveyor();
	@Override
	default ForgeDirection[] getOutputDirections()
	{
		IConveyorBelt belt = getConveyor();
		return belt==null?new ForgeDirection[0]: belt.getTransportDirections();
	}
}
