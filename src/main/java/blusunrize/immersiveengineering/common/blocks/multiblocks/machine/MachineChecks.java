package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.IFluidTank;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import cofh.api.energy.IEnergyStorage;

/** What machine interfaces can ask the machines of this mod */
public class MachineChecks
{
	public static MachineCheck<?>[] of(MachineCheck<?>... checks)
	{
		return checks;
	}
	public static MachineCheck<?> active(BooleanSupplier active)
	{
		return new MachineCheck<BooleanSupplier>(active, MachineInterfaceHandler.ACTIVE);
	}
	public static MachineCheck<?> fill(String key, DoubleSupplier fill)
	{
		return new MachineCheck<DoubleSupplier>(fill, key, MachineInterfaceHandler.buildComparativeOptions(DoubleSupplier::getAsDouble));
	}
	public static MachineCheck<?> tank(String key, IFluidTank tank)
	{
		return fill(key, () -> tank.getFluidAmount()/(double)tank.getCapacity());
	}
	public static MachineCheck<?> energy(IEnergyStorage energy)
	{
		return fill(MachineInterfaceHandler.ENERGY, () -> energy.getEnergyStored()/(double)energy.getMaxEnergyStored());
	}
	/** How full the slots are together */
	public static MachineCheck<?> items(String key, SlotInventory inventory, int first, int amount)
	{
		return fill(key, () -> {
			double fill = 0;
			for(int i=first; i<first+amount; i++)
			{
				ItemStack stack = inventory.stacks[i];
				if(stack!=null)
					fill += stack.stackSize/(double)Math.min(inventory.getInventoryStackLimit(), stack.getMaxStackSize());
			}
			return fill/amount;
		});
	}
}
