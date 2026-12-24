package blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;

/** What a machine offers to the things it processes */
public interface ProcessContext<R extends MultiblockRecipe>
{
	int[] NONE = {};
	FluidTank[] NO_TANKS = {};

	AveragingEnergyStorage getEnergy();

	/** For processes with slots; null without any */
	default SlotInventory getInventory()
	{
		return null;
	}
	default int[] getOutputSlots()
	{
		return NONE;
	}
	default FluidTank[] getInternalTanks()
	{
		return NO_TANKS;
	}
	default int[] getOutputTanks()
	{
		return NONE;
	}

	default boolean additionalCanProcessCheck(MachineProcess<R> process)
	{
		return true;
	}
	default void onProcessFinish(MachineProcess<R> process)
	{
	}
	/** For processes without slots */
	default void outputItem(ItemStack stack)
	{
		throw new UnsupportedOperationException();
	}
	default void outputFluid(FluidStack stack)
	{
		throw new UnsupportedOperationException();
	}
}
