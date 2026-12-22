package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidTank;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FluidPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.MachineProcessor;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessInMachine;
import blusunrize.immersiveengineering.common.util.Utils;

/** What the squeezer and the fermenter have in common */
public abstract class TileEntityExtractor<R extends DieselHandler.ExtractionRecipe> extends TileEntityMachine implements ProcessContext<R>
{
	public static final int NUM_INPUT_SLOTS = 8;
	public static final int OUTPUT_SLOT = 8;
	public static final int EMPTY_CONTAINER_SLOT = 9;
	public static final int FILLED_CONTAINER_SLOT = 10;
	protected static final Cell REDSTONE = new Cell(2, 1, 2);
	private static final Cell ENERGY = new Cell(0, 1, 2);
	private static final Cell ITEM_INPUT = new Cell(0, 1, 0);
	private static final Cell ITEM_OUTPUT = new Cell(1, 1, 1);
	private static final Cell FLUID_OUTPUT = new Cell(2, 0, 1);

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(16000);
	public final FluidTank tank = new FluidTank(24000);
	public final SlotInventory inventory = new SlotInventory(this, 11)
			.filter(OUTPUT_SLOT, OUTPUT_SLOT, stack -> false)
			.filter(EMPTY_CONTAINER_SLOT, EMPTY_CONTAINER_SLOT, MachineFluids::isContainer)
			.filter(FILLED_CONTAINER_SLOT, FILLED_CONTAINER_SLOT, stack -> false);
	public final MachineProcessor<R, ProcessInMachine<R>> processor = new MachineProcessor<R, ProcessInMachine<R>>(
			this, 8, 0, 8, ProcessInMachine::new, id -> MultiblockRecipe.findById(getRecipes(), id));
	private final ItemPort itemInput = ItemPort.Slots.input(inventory, 0, NUM_INPUT_SLOTS);
	private final ItemPort itemOutput = ItemPort.Slots.output(inventory, OUTPUT_SLOT, 1);
	private final FluidPort fluidOutput = FluidPort.output(tank);
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	public boolean active;

	protected abstract List<R> getRecipes();

	protected void work(boolean enabled)
	{
		boolean wasActive = active;
		active = processor.tick(this, enabled);
		if(wasActive!=active)
			sync();
	}
	protected void startProcesses()
	{
		if(energyStorage.getEnergyStored()<=0||processor.getQueueSize()>=processor.getMaxQueueSize())
			return;
		int[] used = new int[NUM_INPUT_SLOTS];
		for(ProcessInMachine<R> process : processor.getQueue())
			if(process.recipe!=null)
				for(int slot : process.inputSlots)
					used[slot] += process.recipe.getItemInputs().get(0).inputSize;
		Integer[] slots = new Integer[NUM_INPUT_SLOTS];
		for(int i=0; i<slots.length; i++)
			slots[i] = i;
		Arrays.sort(slots, Comparator.comparingInt(slot -> used[slot]));
		for(int slot : slots)
		{
			ItemStack stack = inventory.stacks[slot];
			if(stack==null||stack.stackSize<=used[slot])
				continue;
			ItemStack left = Utils.copyStackWithAmount(stack, stack.stackSize-used[slot]);
			for(R recipe : getRecipes())
				if(recipe.matches(left))
				{
					processor.add(new ProcessInMachine<R>(recipe, slot), false, false);
					break;
				}
		}
	}
	protected void outputItem()
	{
		ItemStack stack = inventory.stacks[OUTPUT_SLOT];
		if(stack!=null&&isTurn(8)&&insertInto(Utils.copyStackWithAmount(stack, 1), new Cell(2, 1, 1), Face.RIGHT)==null)
			inventory.decrStackSize(OUTPUT_SLOT, 1);
	}
	protected void outputFluid()
	{
		if(output(tank, new Cell(3, 0, 1), Face.RIGHT, inventory, EMPTY_CONTAINER_SLOT, FILLED_CONTAINER_SLOT))
			markDirty();
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.equals(ENERGY)&&(side==null||side==Face.UP)?energyStorage: null;
	}
	@Override
	protected FluidPort getFluidPort(Cell cell, Face side)
	{
		return cell.equals(FLUID_OUTPUT)&&(side==null||side==Face.LEFT)?fluidOutput: null;
	}
	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		return cell.equals(ITEM_INPUT)?itemInput: cell.equals(ITEM_OUTPUT)?itemOutput: null;
	}
	@Override
	protected MachineCheck<?>[] getChecks()
	{
		return MachineChecks.of(
				MachineChecks.active(() -> active),
				MachineChecks.items(MachineInterfaceHandler.ITEM_INPUT, inventory, 0, 8),
				MachineChecks.items(MachineInterfaceHandler.ITEM_OUTPUT, inventory, 8, 1),
				MachineChecks.tank(MachineInterfaceHandler.FLUID_OUTPUT, tank),
				MachineChecks.energy(energyStorage));
	}
	@Override
	protected RedstoneControl getRedstoneControl()
	{
		return redstone;
	}
	@Override
	protected Cell[] getComparatorCells()
	{
		return new Cell[]{REDSTONE};
	}
	@Override
	protected int getComparatorValue(Cell cell)
	{
		return inventory.getComparatorValue(0, NUM_INPUT_SLOTS);
	}

	@Override
	public AveragingEnergyStorage getEnergy()
	{
		return energyStorage;
	}
	@Override
	public SlotInventory getInventory()
	{
		return inventory;
	}
	@Override
	public int[] getOutputSlots()
	{
		return new int[]{OUTPUT_SLOT};
	}
	@Override
	public FluidTank[] getInternalTanks()
	{
		return new FluidTank[]{tank};
	}
	@Override
	public int[] getOutputTanks()
	{
		return new int[]{0};
	}
	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		inventory.addDrops(drops);
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("energy", energyStorage.save());
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setTag("inventory", inventory.save());
		nbt.setTag("processor", processor.save());
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		energyStorage.load(nbt.getCompoundTag("energy"));
		MachineFluids.load(tank, nbt.getCompoundTag("tank"));
		inventory.load(nbt.getTagList("inventory", 10));
		processor.load(nbt.getTagList("processor", 10));
		redstone.load(nbt);
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		nbt.setBoolean("active", active);
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		active = nbt.getBoolean("active");
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		nbt.setTag("energy", energyStorage.save());
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		energyStorage.load(nbt.getCompoundTag("energy"));
		MachineFluids.load(tank, nbt.getCompoundTag("tank"));
	}
}
