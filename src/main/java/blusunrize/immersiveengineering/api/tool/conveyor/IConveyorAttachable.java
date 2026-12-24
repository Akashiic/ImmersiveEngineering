package blusunrize.immersiveengineering.api.tool.conveyor;

import net.minecraftforge.common.util.ForgeDirection;

/** A tile entity that conveyors open their walls for */
public interface IConveyorAttachable
{
	ForgeDirection getConveyorFacing();
	/** @return the sides that things leave this at. With UP or DOWN beside a horizontal one, they leave it one block higher or lower. */
	ForgeDirection[] getOutputDirections();
}
