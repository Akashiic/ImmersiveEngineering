package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

import cofh.api.energy.IEnergyStorage;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.MachineProcess;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.MachineProcessor;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessInMachine;
import blusunrize.immersiveengineering.common.gui.ContainerArcFurnace;
import blusunrize.immersiveengineering.common.items.ItemGraphiteElectrode;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

public class TileEntityArcFurnace extends TileEntityMachine implements ProcessContext<ArcFurnaceRecipe>
{
	public static final int INPUTS = 12;
	public static final int FIRST_ADDITIVE = 12;
	public static final int ADDITIVES = 4;
	public static final int FIRST_OUTPUT = 16;
	public static final int SLAG = 22;
	public static final int FIRST_ELECTRODE = 23;
	private static final int[] OUTPUTS = {16, 17, 18, 19, 20, 21};
	private static final Cell REDSTONE = new Cell(0, 1, 4);
	private static final Cell ELECTRODES_COMPARATOR = new Cell(2, 4, 2);
	private static final Cell INPUT_HOLE = new Cell(1, 3, 2);
	private static final Cell ADDITIVE_HOLE = new Cell(3, 3, 2);
	private static final Cell MAIN_OUTPUT = new Cell(2, 0, 4);
	private static final Cell SLAG_OUTPUT = new Cell(2, 0, 0);
	private static final Cell[] COMPARATORS = {REDSTONE, ELECTRODES_COMPARATOR};
	private static final double[][] ELECTRODE_TIPS = {{2.5, 3.9, 2.75}, {2.125, 3.9, 2.25}, {2.875, 3.9, 2.25}};

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(64000);
	public final SlotInventory inventory = new SlotInventory(this, 26);
	public final MachineProcessor<ArcFurnaceRecipe, Process> processor = new MachineProcessor<ArcFurnaceRecipe, Process>(
			this, 12, 0, 12, Process::new, id -> MultiblockRecipe.findById(ArcFurnaceRecipe.recipeList, id)).onQueueChange(this::sync);
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	private final ItemPort inputPort = new InputPort(inventory);
	private final ItemPort additivePort = ItemPort.Slots.input(inventory, FIRST_ADDITIVE, ADDITIVES);
	private final ItemPort outputPort = ItemPort.Slots.output(inventory, FIRST_OUTPUT, OUTPUTS.length);
	private final ItemPort slagPort = ItemPort.Slots.output(inventory, SLAG, 1);
	public boolean active;
	/** One bit for each */
	public int electrodes;
	private int queueSize;
	/** For how many ticks something still runs out */
	public int pouringMetal;
	/** For the GUI: slot and height of the bar, in turns */
	public int[] progress = {};
	/** For the GUI: how far each of the processes is, in thousandths */
	public int[] progressInDetail = {};

	/** Remembers what the random parts of its outputs are */
	public static class Process extends ProcessInMachine<ArcFurnaceRecipe>
	{
		private final long seed;

		public Process(ArcFurnaceRecipe recipe, long seed, int... inputSlots)
		{
			super(recipe, inputSlots);
			this.seed = seed;
		}
		public Process(Function<String, ArcFurnaceRecipe> recipes, NBTTagCompound nbt)
		{
			super(recipes, nbt);
			this.seed = nbt.getLong("seed");
		}
		@Override
		public void save(NBTTagCompound nbt)
		{
			super.save(nbt);
			nbt.setLong("seed", seed);
		}
		@Override
		protected List<ItemStack> getItemOutputs(ProcessContext<ArcFurnaceRecipe> context)
		{
			ItemStack[] stacks = context.getInventory().stacks;
			ItemStack[] additives = new ItemStack[ADDITIVES];
			for(int i=0; i<ADDITIVES; i++)
				additives[i] = stacks[FIRST_ADDITIVE+i];
			return recipe.generateActualOutput(stacks[inputSlots[0]], additives, seed);
		}
	}
	/** Spreads items over all slots first, so that more of them melt at once */
	private static class InputPort extends ItemPort.Slots
	{
		private InputPort(SlotInventory inventory)
		{
			super(inventory, 0, INPUTS, true, false);
		}
		private int findSlot(ItemStack stack)
		{
			int best = -1;
			for(int i=0; i<size(); i++)
			{
				ItemStack here = get(i);
				if(here==null)
					return i;
				if(areSame(here, stack)&&here.stackSize<here.getMaxStackSize()&&(best<0||here.stackSize<get(best).stackSize))
					best = i;
			}
			return best;
		}
		@Override
		public ItemStack insert(int slot, ItemStack stack, boolean simulate)
		{
			return stack==null||slot!=findSlot(stack)?stack: super.insert(slot, stack, simulate);
		}
		@Override
		public ItemStack insert(ItemStack stack, boolean simulate)
		{
			if(stack==null)
				return null;
			if(simulate)
				return super.insert(stack, true);
			int slot;
			while(stack!=null&&(slot = findSlot(stack))>=0)
				stack = super.insert(slot, stack, false);
			return stack;
		}
	}

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.ARC_FURNACE;
	}

	@Override
	protected void tickServer()
	{
		if(pouringMetal>0)
			pouringMetal--;
		boolean canWork = redstone.isEnabled();
		boolean ticked = processor.tick(this, canWork);
		int electrodesNow = 0;
		for(int i=0; i<3; i++)
			if(inventory.stacks[FIRST_ELECTRODE+i]!=null)
				electrodesNow |= 1<<i;
		if(ticked!=active||electrodesNow!=electrodes)
		{
			active = ticked;
			electrodes = electrodesNow;
			sync();
		}
		if(!canWork||energyStorage.getEnergyStored()<=0)
			return;
		if(ticked)
			for(int i=FIRST_ELECTRODE; i<FIRST_ELECTRODE+3; i++)
				if(inventory.stacks[i]!=null&&inventory.stacks[i].getItem() instanceof ItemGraphiteElectrode&&((ItemGraphiteElectrode)inventory.stacks[i].getItem()).damage(inventory.stacks[i], 1))
					inventory.stacks[i] = null;
		if(processor.getQueueSize()<processor.getMaxQueueSize())
			startProcesses();
		if(isTurn(8))
			putOut();
		if(ticked&&worldObj.rand.nextInt(10)==0)
		{
			Vec3 place = toWorld(1.5, 1.5, 1.5);
			worldObj.playSoundEffect(place.xCoord, place.yCoord, place.zCoord, "ambient.weather.thunder", .6f+worldObj.rand.nextFloat()*.4f, 1);
		}
	}
	private void startProcesses()
	{
		int[] used = new int[FIRST_ADDITIVE+ADDITIVES];
		for(Process process : processor.getQueue())
		{
			int[] amounts = process.getInputAmounts();
			if(amounts!=null)
				for(int i=0; i<process.inputSlots.length; i++)
					used[process.inputSlots[i]] += amounts[i];
		}
		ItemStack[] additives = new ItemStack[ADDITIVES];
		for(int i=0; i<ADDITIVES; i++)
			if(inventory.stacks[FIRST_ADDITIVE+i]!=null&&inventory.stacks[FIRST_ADDITIVE+i].stackSize>used[FIRST_ADDITIVE+i])
			{
				additives[i] = inventory.stacks[FIRST_ADDITIVE+i].copy();
				additives[i].stackSize -= used[FIRST_ADDITIVE+i];
			}
		for(int slot=0; slot<INPUTS; slot++)
		{
			if(used[slot]>0||inventory.stacks[slot]==null)
				continue;
			ArcFurnaceRecipe recipe = ArcFurnaceRecipe.findRecipe(inventory.stacks[slot], additives);
			if(recipe==null)
				continue;
			Process process = new Process(recipe, worldObj.rand.nextLong(), slot, FIRST_ADDITIVE, FIRST_ADDITIVE+1, FIRST_ADDITIVE+2, FIRST_ADDITIVE+3);
			if(processor.add(process, false, false))
			{
				int[] taken = recipe.getConsumedAdditives(additives, true);
				process.inputAmounts(recipe.getItemInputs().get(0).inputSize, taken[0], taken[1], taken[2], taken[3]);
			}
		}
	}
	private void putOut()
	{
		for(int slot : OUTPUTS)
			putOut(slot, 1, new Cell(2, 0, 5), Face.FRONT);
		putOut(SLAG, 16, new Cell(2, 0, -1), Face.BACK);
	}
	private void putOut(int slot, int amount, Cell target, Face side)
	{
		ItemStack stack = inventory.stacks[slot];
		if(stack==null||!(getTile(target) instanceof IInventory))
			return;
		int out = Math.min(stack.stackSize, amount);
		ItemStack rest = insertInto(Utils.copyStackWithAmount(stack, out), target, side);
		inventory.decrStackSize(slot, out-(rest==null?0: rest.stackSize));
		if(inventory.stacks[slot]!=null&&inventory.stacks[slot].stackSize<=0)
			inventory.stacks[slot] = null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	protected void tickClient()
	{
		if(pouringMetal>0)
			pouringMetal--;
		ImmersiveEngineering.proxy.handleMachineSound("arc_furnace", this, active, .375f, 2.5, 3, 2.5);
		if(!active)
			return;
		Random random = worldObj.rand;
		for(int i=0; i<Math.max(1, queueSize*.51); i++)
		{
			if(random.nextInt(6)==0)
				for(double[] tip : ELECTRODE_TIPS)
				{
					Vec3 place = toWorld(tip[0], tip[1], tip[2]);
					for(int j=1; j<3; j++)
						ImmersiveEngineering.proxy.spawnSparkFX(worldObj, place.xCoord, place.yCoord, place.zCoord, spread(.025), .025*j, spread(.025));
				}
			Vec3 place = toWorld(2.5, 3.9, 2.5);
			ImmersiveEngineering.proxy.spawnChimneySmoke(worldObj, place.xCoord, place.yCoord, place.zCoord, spread(.009375), .0625, spread(.009375));
		}
	}
	private double spread(double max)
	{
		return (worldObj.rand.nextDouble()*2-1)*max;
	}

	//Processes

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
		return OUTPUTS;
	}
	@Override
	public boolean additionalCanProcessCheck(MachineProcess<ArcFurnaceRecipe> process)
	{
		for(int i=0; i<3; i++)
			if(inventory.stacks[FIRST_ELECTRODE+i]==null)
				return false;
		ItemStack slag = process.recipe.slag;
		ItemStack here = inventory.stacks[SLAG];
		return slag==null||here==null||ItemPort.areSame(slag, here)&&slag.stackSize+here.stackSize<=64;
	}
	@Override
	public void onProcessFinish(MachineProcess<ArcFurnaceRecipe> process)
	{
		pouringMetal = 40;
		ItemStack slag = process.recipe.slag;
		if(slag==null)
			return;
		slag = slag.copy();
		if(inventory.stacks[SLAG]!=null)
			slag.stackSize += inventory.stacks[SLAG].stackSize;
		inventory.stacks[SLAG] = slag;
	}

	//What is at which block

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.isBetween(1, 1, 0, 3, 1, 0)&&(side==null||side==Face.FRONT)?energyStorage: null;
	}
	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		if(cell.equals(INPUT_HOLE))
			return inputPort;
		if(cell.equals(ADDITIVE_HOLE))
			return additivePort;
		if(cell.equals(MAIN_OUTPUT)&&side==Face.BACK)
			return outputPort;
		return cell.equals(SLAG_OUTPUT)&&side==Face.FRONT?slagPort: null;
	}
	@Override
	protected MachineCheck<?>[] getChecks()
	{
		return MachineChecks.of(
				MachineChecks.active(() -> active),
				MachineChecks.items(MachineInterfaceHandler.ITEM_INPUT, inventory, 0, INPUTS),
				MachineChecks.items("arc_furnace/additives", inventory, FIRST_ADDITIVE, ADDITIVES),
				MachineChecks.items(MachineInterfaceHandler.ITEM_OUTPUT, inventory, FIRST_OUTPUT, OUTPUTS.length),
				MachineChecks.items("arc_furnace/slag", inventory, SLAG, 1),
				MachineChecks.energy(energyStorage),
				MachineChecks.fill("arc_furnace/electrodes", this::getElectrodeIntegrity));
	}
	@Override
	protected RedstoneControl getRedstoneControl()
	{
		return redstone;
	}
	@Override
	protected Cell[] getComparatorCells()
	{
		return COMPARATORS;
	}
	@Override
	protected int getComparatorValue(Cell cell)
	{
		if(cell.equals(REDSTONE))
			return inventory.getComparatorValue(0, INPUTS);
		return MathHelper.ceiling_double_int(Math.max(getElectrodeIntegrity(), 0)*15);
	}
	/** What is left of the most used electrode, from 0 to 1 */
	private double getElectrodeIntegrity()
	{
		double least = 1;
		for(int i=0; i<3; i++)
		{
			ItemStack electrode = inventory.stacks[FIRST_ELECTRODE+i];
			least = Math.min(least, electrode==null?0: 1-electrode.getItem().getDurabilityForDisplay(electrode));
		}
		return least;
	}
	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_ArcFurnace;
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerArcFurnace(player, this);
	}
	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		inventory.addDrops(drops);
	}

	//Saving

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("energy", energyStorage.save());
		nbt.setTag("inventory", inventory.save());
		nbt.setTag("processor", processor.save());
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		energyStorage.load(nbt.getCompoundTag("energy"));
		inventory.load(nbt.getTagList("inventory", 10));
		processor.load(nbt.getTagList("processor", 10));
		redstone.load(nbt);
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		nbt.setByte("electrodes", (byte)electrodes);
		nbt.setBoolean("active", active);
		nbt.setInteger("pouringMetal", pouringMetal);
		nbt.setInteger("queueSize", processor.getQueueSize());
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		electrodes = nbt.getByte("electrodes");
		active = nbt.getBoolean("active");
		pouringMetal = nbt.getInteger("pouringMetal");
		queueSize = nbt.getInteger("queueSize");
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		nbt.setInteger("energy", energyStorage.getEnergyStored());
		int[] bars = new int[processor.getQueueSize()*2];
		int[] details = new int[processor.getQueueSize()];
		for(int i=0; i<details.length; i++)
		{
			Process process = processor.getQueue().get(i);
			float done = process.processTick/(float)process.maxTicks;
			bars[i*2] = process.inputSlots[0];
			bars[i*2+1] = (int)Math.max(1, done*16);
			details[i] = (int)(done*1000);
		}
		nbt.setIntArray("progress", bars);
		nbt.setIntArray("details", details);
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		energyStorage.setEnergyStored(nbt.getInteger("energy"));
		progress = nbt.getIntArray("progress");
		progressInDetail = nbt.getIntArray("details");
	}
}
