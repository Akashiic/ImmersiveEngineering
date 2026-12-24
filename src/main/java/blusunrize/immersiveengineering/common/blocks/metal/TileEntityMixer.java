package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import java.util.List;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FluidPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.MachineProcessor;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.MixingProcess;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessContext;
import blusunrize.immersiveengineering.common.gui.ContainerMixer;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;

public class TileEntityMixer extends TileEntityMachine implements ProcessContext<MixerRecipe>
{
	public static final int SLOTS = 8;
	private static final int BUCKET = 1000;
	private static final Cell REDSTONE = new Cell(2, 1, 2);
	private static final Cell ENERGY = new Cell(0, 1, 2);
	private static final Cell FLUID_INPUT = new Cell(0, 0, 1);
	private static final Cell FLUID_OUTPUT = new Cell(1, 0, 2);
	private static final Cell ITEMS = new Cell(1, 1, 0);

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(16000);
	public final MultiFluidTank tank = new MultiFluidTank(8000);
	public final SlotInventory inventory = new SlotInventory(this, SLOTS);
	/** Whether everything comes out, and not only the lowest fluid when it is done */
	public boolean outputAll;
	public final MachineProcessor<MixerRecipe, MixingProcess> processor = new MachineProcessor<MixerRecipe, MixingProcess>(
			this, 8, 0, 8, (recipes, nbt) -> new MixingProcess(recipes, nbt, tank), id -> MultiblockRecipe.findById(MixerRecipe.recipeList, id));
	private final FluidPort fluidInput = FluidPort.input(tank);
	private final FluidPort fluidOutput = new FluidPort(false, true, tank)
	{
		@Override
		public FluidStack drain(FluidStack fluid, boolean doDrain)
		{
			return tank.drain(fluid, doDrain);
		}
		@Override
		public FluidTankInfo[] getInfo()
		{
			FluidTankInfo[] info = new FluidTankInfo[Math.max(1, tank.getFluidTypes())];
			info[0] = tank.getInfo();
			for(int i=1; i<info.length; i++)
				info[i] = new FluidTankInfo(tank.getFluidAt(info.length-1-i).copy(), tank.getCapacity());
			return info;
		}
	};
	private final ItemPort items = new ItemPort.Slots(inventory, 0, SLOTS, true, true);
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	public boolean active;
	/** For the client: in degrees */
	public float agitator;
	/** For the GUI: slot and ticks out of 1000 of each process, one after the other */
	public int[] progress = {};
	private int syncedAmount;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.MIXER;
	}

	@Override
	protected void tickServer()
	{
		boolean wasActive = active;
		active = processor.tick(this, redstone.isEnabled());
		boolean foundRecipe = false;
		boolean changed = wasActive!=active;
		if(energyStorage.getEnergyStored()>0&&processor.getQueueSize()<processor.getMaxQueueSize()&&tank.getFluidAmount()>0)
		{
			ItemStack[] components = inventory.stacks.clone();
			for(MixingProcess process : processor.getQueue())
				for(int slot : process.inputSlots)
					components[slot] = null;
			for(FluidStack fluid : tank.getFluids())
			{
				MixerRecipe recipe = MixerRecipe.findRecipe(fluid, components);
				if(recipe==null)
					continue;
				foundRecipe = true;
				int[] slots = recipe.getUsedSlots(components);
				int[] consumption = recipe.getItemConsumption(components);
				int[] amounts = new int[slots.length];
				for(int i=0; i<slots.length; i++)
					amounts[i] = consumption[slots[i]];
				MixingProcess process = new MixingProcess(recipe, tank, slots);
				process.inputAmounts(amounts);
				changed |= processor.add(process, false, false);
			}
		}
		if(outputFluids(foundRecipe))
		{
			changed = true;
			markDirty();
		}
		if(changed||tank.getFluidAmount()!=syncedAmount&&isTurn(20))
		{
			syncedAmount = tank.getFluidAmount();
			sync();
		}
	}
	private boolean outputFluids(boolean foundRecipe)
	{
		int types = tank.getFluidTypes();
		if(types<=0||types==1&&foundRecipe&&!outputAll)
			return false;
		TileEntity tile = getTile(new Cell(1, 0, 3));
		if(!(tile instanceof IFluidHandler))
			return false;
		ForgeDirection side = ForgeDirection.getOrientation(getOrientation().toWorld(Face.FRONT));
		int total = 0;
		for(int i=outputAll?0: types-1; i<tank.getFluidTypes()&&total<BUCKET; )
		{
			FluidStack out = tank.drainAt(i, BUCKET-total, false);
			int accepted = ((IFluidHandler)tile).fill(side, out, true);
			int before = tank.getFluidTypes();
			tank.drainAt(i, accepted, true);
			total += accepted;
			if(before==tank.getFluidTypes())
				i++;
			else if(!outputAll)
				break;
		}
		return total>0;
	}
	@Override
	protected void tickClient()
	{
		ImmersiveEngineering.proxy.handleMachineSound("mixer", this, active, .075f, 1.5, 1.5, 1.5);
		if(!active)
			return;
		agitator = (agitator+9)%360;
		FluidStack fluid = tank.getFluidAt(0);
		if(fluid==null)
			return;
		Vec3 center = toWorld(2, .9375+fluid.amount/(double)tank.getCapacity()*1.125, 1);
		double radius = worldObj.rand.nextFloat()*.8125;
		double x = center.xCoord+radius*Math.cos(Math.toRadians(agitator));
		double z = center.zCoord+radius*Math.sin(Math.toRadians(agitator));
		for(int i=0; i<2; i++)
			if(worldObj.rand.nextBoolean())
				ImmersiveEngineering.proxy.spawnBubbleFX(worldObj, x, center.yCoord, z);
			else
				ImmersiveEngineering.proxy.spawnFluidSplashFX(worldObj, fluid, x, center.yCoord, z);
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.equals(ENERGY)&&(side==null||side==Face.UP)?energyStorage: null;
	}
	@Override
	protected FluidPort getFluidPort(Cell cell, Face side)
	{
		if(cell.equals(FLUID_INPUT)&&(side==null||side==Face.RIGHT))
			return fluidInput;
		return cell.equals(FLUID_OUTPUT)&&side==Face.BACK?fluidOutput: null;
	}
	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		return cell.equals(ITEMS)?items: null;
	}
	@Override
	protected MachineCheck<?>[] getChecks()
	{
		return MachineChecks.of(
				MachineChecks.active(() -> active),
				MachineChecks.items(MachineInterfaceHandler.ITEM_INPUT, inventory, 0, SLOTS),
				MachineChecks.fill("mixer/tank", () -> tank.getFluidAmount()/(double)tank.getCapacity()),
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
		return inventory.getComparatorValue(0, SLOTS);
	}
	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_Mixer;
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerMixer(player, this);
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
	protected void addDrops(List<ItemStack> drops)
	{
		inventory.addDrops(drops);
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setTag("energy", energyStorage.save());
		nbt.setTag("inventory", inventory.save());
		nbt.setTag("processor", processor.save());
		nbt.setBoolean("outputAll", outputAll);
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		tank.readFromNBT(nbt.getCompoundTag("tank"));
		energyStorage.load(nbt.getCompoundTag("energy"));
		inventory.load(nbt.getTagList("inventory", 10));
		processor.load(nbt.getTagList("processor", 10));
		outputAll = nbt.getBoolean("outputAll");
		redstone.load(nbt);
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setBoolean("active", active);
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		tank.readFromNBT(nbt.getCompoundTag("tank"));
		active = nbt.getBoolean("active");
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setTag("energy", energyStorage.save());
		nbt.setBoolean("outputAll", outputAll);
		int amount = 0;
		for(MixingProcess process : processor.getQueue())
			amount += process.inputSlots.length;
		int[] progress = new int[2*amount];
		int i = 0;
		for(MixingProcess process : processor.getQueue())
			for(int slot : process.inputSlots)
			{
				progress[i++] = slot;
				progress[i++] = 1000*process.processTick/process.maxTicks;
			}
		nbt.setIntArray("progress", progress);
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		tank.readFromNBT(nbt.getCompoundTag("tank"));
		energyStorage.load(nbt.getCompoundTag("energy"));
		outputAll = nbt.getBoolean("outputAll");
		progress = nbt.getIntArray("progress");
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(message.hasKey("outputAll"))
		{
			outputAll = message.getBoolean("outputAll");
			markDirty();
		}
	}
	/** Whether a process needs what is in there; works on both sides */
	public boolean isUsed(int slot)
	{
		if(worldObj.isRemote)
		{
			for(int i=0; i<progress.length; i += 2)
				if(progress[i]==slot)
					return true;
			return false;
		}
		for(MixingProcess process : processor.getQueue())
			for(int used : process.inputSlots)
				if(used==slot)
					return true;
		return false;
	}
}
