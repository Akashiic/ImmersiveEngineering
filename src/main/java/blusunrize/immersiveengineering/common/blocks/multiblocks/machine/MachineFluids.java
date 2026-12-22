package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidContainerItem;
import net.minecraftforge.fluids.IFluidHandler;
import net.minecraftforge.fluids.IFluidTank;
import blusunrize.immersiveengineering.common.util.Utils;

/** What machines do with tanks and buckets */
public class MachineFluids
{
	public static boolean isContainer(ItemStack stack)
	{
		return stack!=null&&(stack.getItem() instanceof IFluidContainerItem||FluidContainerRegistry.isContainer(stack));
	}

	/** Forge keeps the old content if there is nothing in the saved tank */
	public static void load(FluidTank tank, NBTTagCompound nbt)
	{
		tank.setFluid(FluidStack.loadFluidStackFromNBT(nbt));
	}

	public static boolean isFull(ItemStack stack)
	{
		if(stack.getItem() instanceof IFluidContainerItem)
		{
			IFluidContainerItem container = (IFluidContainerItem)stack.getItem();
			FluidStack content = container.getFluid(stack);
			return content!=null&&content.amount>=container.getCapacity(stack);
		}
		return FluidContainerRegistry.isFilledContainer(stack);
	}
	/** @return the single container with as much of the fluid as goes in */
	public static ItemStack fill(FluidTank tank, ItemStack single)
	{
		if(tank.getFluidAmount()<=0)
			return single;
		if(single.getItem() instanceof IFluidContainerItem)
		{
			ItemStack filled = single.copy();
			tank.drain(((IFluidContainerItem)filled.getItem()).fill(filled, tank.getFluid(), true), true);
			return filled;
		}
		ItemStack filled = FluidContainerRegistry.fillFluidContainer(tank.getFluid(), single);
		FluidStack content = filled==null?null: FluidContainerRegistry.getFluidForFilledItem(filled);
		if(content==null||content.amount>tank.getFluidAmount())
			return single;
		tank.drain(content.amount, true);
		return filled;
	}

	/** Fills one of the empty containers in a slot and puts it into the other slot
	 * @return whether something was filled */
	public static boolean fillContainer(FluidTank tank, SlotInventory inventory, int slotIn, int slotOut)
	{
		ItemStack empty = inventory.stacks[slotIn];
		if(tank.getFluidAmount()<=0||empty==null)
			return false;
		ItemStack one = Utils.copyStackWithAmount(empty, 1);
		int used;
		boolean full = true;
		if(one.getItem() instanceof IFluidContainerItem)
		{
			IFluidContainerItem container = (IFluidContainerItem)one.getItem();
			used = container.fill(one, tank.getFluid(), true);
			FluidStack content = container.getFluid(one);
			full = content!=null&&content.amount>=container.getCapacity(one);
		}
		else
		{
			one = FluidContainerRegistry.fillFluidContainer(tank.getFluid(), one);
			FluidStack content = one==null?null: FluidContainerRegistry.getFluidForFilledItem(one);
			used = content==null?0: content.amount;
		}
		if(used<=0||used>tank.getFluidAmount())
			return false;
		if(!moveContainer(inventory, slotIn, slotOut, one, full))
			return false;
		tank.drain(used, true);
		return true;
	}
	/** Empties one of the filled containers in a slot into the first tank that takes all of it and puts it into the other slot
	 * @return whether something was emptied */
	public static boolean drainContainer(IFluidTank tank, SlotInventory inventory, int slotIn, int slotOut)
	{
		ItemStack filled = inventory.stacks[slotIn];
		if(filled==null)
			return false;
		ItemStack one = Utils.copyStackWithAmount(filled, 1);
		FluidStack moved;
		boolean done = true;
		if(one.getItem() instanceof IFluidContainerItem)
		{
			IFluidContainerItem container = (IFluidContainerItem)one.getItem();
			FluidStack content = container.getFluid(one);
			int amount = content==null?0: tank.fill(content, false);
			moved = amount<=0?null: container.drain(one, amount, true);
			content = container.getFluid(one);
			done = content==null||content.amount<=0;
		}
		else
		{
			moved = FluidContainerRegistry.getFluidForFilledItem(one);
			one = FluidContainerRegistry.drainFluidContainer(one);
		}
		if(moved==null||moved.amount<=0||tank.fill(moved, false)<moved.amount)
			return false;
		if(!moveContainer(inventory, slotIn, slotOut, one, done))
			return false;
		tank.fill(moved, true);
		return true;
	}
	/** @param done whether it goes on; otherwise it stays if it is alone */
	private static boolean moveContainer(SlotInventory inventory, int slotIn, int slotOut, ItemStack changed, boolean done)
	{
		ItemStack here = inventory.stacks[slotOut];
		if(changed!=null&&!done&&inventory.stacks[slotIn].stackSize==1)
		{
			inventory.setInventorySlotContents(slotIn, changed);
			return true;
		}
		if(changed!=null)
		{
			if(here!=null&&(!ItemPort.areSame(here, changed)||here.stackSize+changed.stackSize>here.getMaxStackSize()))
				return false;
			if(here!=null)
				changed.stackSize += here.stackSize;
			inventory.setInventorySlotContents(slotOut, changed);
		}
		inventory.decrStackSize(slotIn, 1);
		return true;
	}

	/** Moves fluid between a tank and what the player holds */
	public static void interact(EntityPlayer player, FluidTank tank)
	{
		IFluidHandler handler = new IFluidHandler()
		{
			@Override
			public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
			{
				return tank.fill(resource, doFill);
			}
			@Override
			public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
			{
				return resource==null||!resource.isFluidEqual(tank.getFluid())?null: tank.drain(resource.amount, doDrain);
			}
			@Override
			public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
			{
				return tank.drain(maxDrain, doDrain);
			}
			@Override
			public boolean canFill(ForgeDirection from, Fluid fluid)
			{
				return true;
			}
			@Override
			public boolean canDrain(ForgeDirection from, Fluid fluid)
			{
				return true;
			}
			@Override
			public FluidTankInfo[] getTankInfo(ForgeDirection from)
			{
				return new FluidTankInfo[]{tank.getInfo()};
			}
		};
		if(!Utils.fillFluidHandlerWithPlayerItem(player.worldObj, handler, player))
			Utils.fillPlayerItemFromFluidHandler(player.worldObj, handler, player, tank.getFluid());
	}
}
