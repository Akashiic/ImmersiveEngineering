package blusunrize.immersiveengineering.api.energy;

import net.minecraftforge.common.util.ForgeDirection;

/** Something that a wheel turns, like the dynamo */
public interface IRotationAcceptor
{
	/** @param side the side of this that the wheel is at */
	boolean canAcceptRotation(ForgeDirection side);
	/** To be called every tick */
	void inputRotation(double rotation, ForgeDirection side);
}
