package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import java.util.List;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidTank;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.energy.DieselHandler.RefineryRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FluidPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.MachineProcessor;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessInMachine;
import blusunrize.immersiveengineering.common.gui.ContainerRefinery;
import blusunrize.immersiveengineering.common.util.Lib;

public class TileEntityRefinery extends TileEntityMachine implements ProcessContext<RefineryRecipe>
{
	public static final int CATALYST_SLOT = 0;
	public static final int EMPTY_CONTAINER_SLOT = 1;
	public static final int FILLED_CONTAINER_SLOT = 2;
	private static final Cell REDSTONE = new Cell(4, 1, 2);
	private static final Cell ENERGY = new Cell(2, 1, 0);
	private static final Cell RIGHT_INPUT = new Cell(0, 0, 1);
	private static final Cell LEFT_INPUT = new Cell(4, 0, 1);
	private static final Cell FLUID_OUTPUT = new Cell(2, 0, 2);

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(16000);
	/** Two for the inputs, one for the output */
	public final FluidTank[] tanks = {new FluidTank(24000), new FluidTank(24000), new FluidTank(24000)};
	public final SlotInventory inventory = new SlotInventory(this, 3);
	public final MachineProcessor<RefineryRecipe, ProcessInMachine<RefineryRecipe>> processor = new MachineProcessor<RefineryRecipe, ProcessInMachine<RefineryRecipe>>(
			this, 1, 0, 1, ProcessInMachine::new, id -> MultiblockRecipe.findById(DieselHandler.refineryList, id));
	private final FluidPort fluidInput = FluidPort.input(tanks[0], tanks[1]);
	private final FluidPort fluidOutput = FluidPort.output(tanks[2]);
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	public boolean active;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.REFINERY;
	}

	@Override
	protected void tickServer()
	{
		boolean wasActive = active;
		active = processor.tick(this, redstone.isEnabled());
		if(wasActive!=active)
			sync();
		if(energyStorage.getEnergyStored()>0&&processor.getQueueSize()<processor.getMaxQueueSize())
		{
			RefineryRecipe recipe = DieselHandler.findRefineryRecipe(tanks[0].getFluid(), tanks[1].getFluid(), inventory.stacks[CATALYST_SLOT]);
			if(recipe!=null)
				processor.add(new ProcessInMachine<RefineryRecipe>(recipe).inputTanks(0, 1), false, false);
		}
		if(output(tanks[2], new Cell(2, 0, 3), Face.FRONT, inventory, EMPTY_CONTAINER_SLOT, FILLED_CONTAINER_SLOT))
			markDirty();
	}
	@Override
	protected void tickClient()
	{
		ImmersiveEngineering.proxy.handleMachineSound("refinery", this, active, .25f, 1.5, 1.5, 1.5);
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.equals(ENERGY)&&(side==null||side==Face.UP)?energyStorage: null;
	}
	@Override
	protected FluidPort getFluidPort(Cell cell, Face side)
	{
		if(cell.equals(RIGHT_INPUT)&&side==Face.RIGHT||cell.equals(LEFT_INPUT)&&side==Face.LEFT)
			return fluidInput;
		return cell.equals(FLUID_OUTPUT)&&side==Face.BACK?fluidOutput: null;
	}
	@Override
	protected MachineCheck<?>[] getChecks()
	{
		return MachineChecks.of(
				MachineChecks.active(() -> active),
				MachineChecks.tank("refinery/tank_left", tanks[0]),
				MachineChecks.tank("refinery/tank_right", tanks[1]),
				MachineChecks.tank(MachineInterfaceHandler.FLUID_OUTPUT, tanks[2]),
				MachineChecks.energy(energyStorage));
	}
	@Override
	protected RedstoneControl getRedstoneControl()
	{
		return redstone;
	}

	@Override
	protected boolean onClick(EntityPlayer player, Cell cell, Face side, float hitX, float hitY, float hitZ)
	{
		int tank = cell.equals(RIGHT_INPUT)?0: cell.equals(LEFT_INPUT)?1: cell.equals(FLUID_OUTPUT)?2: -1;
		if(tank<0)
			return false;
		if(!worldObj.isRemote)
		{
			MachineFluids.interact(player, tanks[tank]);
			markDirty();
		}
		return true;
	}
	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_Refinery;
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerRefinery(player, this);
	}

	@Override
	public AveragingEnergyStorage getEnergy()
	{
		return energyStorage;
	}
	@Override
	public FluidTank[] getInternalTanks()
	{
		return tanks;
	}
	@Override
	public int[] getOutputTanks()
	{
		return new int[]{2};
	}
	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		inventory.addDrops(drops);
	}

	private void writeTanks(NBTTagCompound nbt)
	{
		for(int i=0; i<tanks.length; i++)
			nbt.setTag("tank"+i, tanks[i].writeToNBT(new NBTTagCompound()));
	}
	private void readTanks(NBTTagCompound nbt)
	{
		for(int i=0; i<tanks.length; i++)
			MachineFluids.load(tanks[i], nbt.getCompoundTag("tank"+i));
	}
	@Override
	protected void save(NBTTagCompound nbt)
	{
		writeTanks(nbt);
		nbt.setTag("energy", energyStorage.save());
		nbt.setTag("inventory", inventory.save());
		nbt.setTag("processor", processor.save());
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		readTanks(nbt);
		energyStorage.load(nbt.getCompoundTag("energy"));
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
		writeTanks(nbt);
		nbt.setTag("energy", energyStorage.save());
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		readTanks(nbt);
		energyStorage.load(nbt.getCompoundTag("energy"));
	}
}
