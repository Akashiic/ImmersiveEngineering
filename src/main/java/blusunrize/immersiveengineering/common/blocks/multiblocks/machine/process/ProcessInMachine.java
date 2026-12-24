package blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;

/** The inputs stay in slots and tanks until it is done */
public class ProcessInMachine<R extends MultiblockRecipe> extends MachineProcess<R>
{
	public final int[] inputSlots;
	/** How much to take from each slot, or null to find that out */
	private int[] inputAmounts;
	private int[] inputTanks = {};

	public ProcessInMachine(R recipe, int... inputSlots)
	{
		super(recipe);
		this.inputSlots = inputSlots;
	}
	public ProcessInMachine(Function<String, R> recipes, NBTTagCompound nbt)
	{
		super(recipes, nbt);
		this.inputSlots = nbt.getIntArray("inputSlots");
		if(nbt.hasKey("inputAmounts"))
			this.inputAmounts = nbt.getIntArray("inputAmounts");
		this.inputTanks = nbt.getIntArray("inputTanks");
	}
	public ProcessInMachine<R> inputTanks(int... inputTanks)
	{
		this.inputTanks = inputTanks;
		return this;
	}
	public ProcessInMachine<R> inputAmounts(int... inputAmounts)
	{
		this.inputAmounts = inputAmounts;
		return this;
	}
	/** @return how much of each slot it takes, or null for as much as the recipe says */
	public int[] getInputAmounts()
	{
		return inputAmounts;
	}

	@Override
	public void save(NBTTagCompound nbt)
	{
		super.save(nbt);
		nbt.setIntArray("inputSlots", inputSlots);
		if(inputAmounts!=null)
			nbt.setIntArray("inputAmounts", inputAmounts);
		nbt.setIntArray("inputTanks", inputTanks);
	}

	@Override
	public void doProcessTick(ProcessContext<R> context)
	{
		if(recipe!=null&&context.getInventory()!=null&&recipe.shouldCheckItemAvailability()&&!areInputsThere(context.getInventory()))
		{
			finished = true;
			return;
		}
		super.doProcessTick(context);
	}
	/** What it takes at the end */
	protected List<FluidStack> getFluidInputs()
	{
		return recipe.getFluidInputs();
	}
	private boolean areInputsThere(SlotInventory inventory)
	{
		List<ItemStack> there = new ArrayList<ItemStack>();
		for(int slot : inputSlots)
			if(slot>=0&&slot<inventory.stacks.length&&inventory.stacks[slot]!=null)
				there.add(inventory.stacks[slot].copy());
		for(IngredientStack input : recipe.getItemInputs())
		{
			int missing = input.inputSize;
			for(ItemStack stack : there)
				if(missing>0&&stack.stackSize>0&&input.matchesItemStackIgnoringSize(stack))
				{
					int taken = Math.min(missing, stack.stackSize);
					stack.stackSize -= taken;
					missing -= taken;
				}
			if(missing>0)
				return false;
		}
		return true;
	}

	@Override
	protected void finish(ProcessContext<R> context)
	{
		super.finish(context);
		SlotInventory inventory = context.getInventory();
		if(inventory!=null)
			if(inputAmounts!=null&&inputAmounts.length==inputSlots.length)
			{
				for(int i=0; i<inputSlots.length; i++)
					if(inputAmounts[i]>0)
						inventory.decrStackSize(inputSlots[i], inputAmounts[i]);
			}
			else
				for(IngredientStack input : recipe.getItemInputs())
				{
					int missing = input.inputSize;
					for(int slot : inputSlots)
						if(missing>0&&inventory.stacks[slot]!=null&&input.matchesItemStackIgnoringSize(inventory.stacks[slot]))
						{
							int taken = Math.min(missing, inventory.stacks[slot].stackSize);
							inventory.decrStackSize(slot, taken);
							missing -= taken;
						}
				}
		for(FluidStack input : getFluidInputs())
		{
			int missing = input.amount;
			for(int tank : inputTanks)
				if(missing>0&&input.isFluidEqual(context.getInternalTanks()[tank].getFluid()))
				{
					int taken = Math.min(missing, context.getInternalTanks()[tank].getFluidAmount());
					context.getInternalTanks()[tank].drain(taken, true);
					missing -= taken;
				}
		}
	}

	@Override
	protected boolean canOutputItem(ProcessContext<R> context, ItemStack output)
	{
		return findSlot(context, output)>=0;
	}
	@Override
	protected void outputItem(ProcessContext<R> context, ItemStack output)
	{
		int slot = findSlot(context, output);
		if(slot<0)
			return;
		ItemStack here = context.getInventory().stacks[slot];
		ItemStack now = output.copy();
		if(here!=null)
			now.stackSize += here.stackSize;
		context.getInventory().setInventorySlotContents(slot, now);
	}
	private static int findSlot(ProcessContext<?> context, ItemStack output)
	{
		for(int slot : context.getOutputSlots())
		{
			ItemStack here = context.getInventory().stacks[slot];
			if(here==null||ItemPort.areSame(here, output)&&here.stackSize+output.stackSize<=Math.min(here.getMaxStackSize(), context.getInventory().getInventoryStackLimit()))
				return slot;
		}
		return -1;
	}

	@Override
	protected boolean canOutputFluid(ProcessContext<R> context, FluidStack output)
	{
		return findTank(context, output)!=null;
	}
	@Override
	protected void outputFluid(ProcessContext<R> context, FluidStack output)
	{
		FluidTank tank = findTank(context, output);
		if(tank!=null)
			tank.fill(output, true);
	}
	private static FluidTank findTank(ProcessContext<?> context, FluidStack output)
	{
		for(int tank : context.getOutputTanks())
			if(context.getInternalTanks()[tank].fill(output, false)==output.amount)
				return context.getInternalTanks()[tank];
		return null;
	}
}
