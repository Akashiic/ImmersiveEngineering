package blusunrize.immersiveengineering.api.fluid;

/** Something that moves fluid along, some of it under pressure */
public interface IFluidPipe
{
	int AMOUNT_PRESSURIZED = 1000;
	int AMOUNT_UNPRESSURIZED = 50;
	/** On the fluid that a pump moves */
	String NBT_PRESSURIZED = "pressurized";

	/** @return how much can move in one tick */
	static int getTransferableAmount(boolean pressurized)
	{
		return pressurized?AMOUNT_PRESSURIZED: AMOUNT_UNPRESSURIZED;
	}
	/** @return whether the mark for the pressure ends here */
	default boolean stripPressureTag()
	{
		return false;
	}
	/** @return whether fluid that leaves through this gets under pressure */
	default boolean canOutputPressurized(boolean consumePower)
	{
		return false;
	}
}
