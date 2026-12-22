package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import java.util.ArrayList;
import java.util.List;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fluids.FluidTank;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FluidPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.gui.ContainerAssembler;
import blusunrize.immersiveengineering.common.gui.ContainerMachine;
import blusunrize.immersiveengineering.common.util.Lib;

public class TileEntityAssembler extends TileEntityMachine
{
	public static final int NUM_PATTERNS = 3;
	public static final int NUM_TANKS = 3;
	private static final int NUM_INPUT_SLOTS = 18;
	private static final Cell ITEM_INPUT = new Cell(1, 1, 2);
	private static final Cell FLUID_INPUT = new Cell(1, 0, 2);
	private static final Cell ENERGY = new Cell(1, 2, 1);
	private static final Cell[] REDSTONE = {new Cell(0, 0, 1), new Cell(2, 0, 1)};

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(32000);
	public final FluidTank[] tanks = {new FluidTank(8000), new FluidTank(8000), new FluidTank(8000)};
	/** The results wait in the last slots, one for each pattern */
	public final SlotInventory inventory = new SlotInventory(this, NUM_INPUT_SLOTS+NUM_PATTERNS);
	public final CrafterPatternInventory[] patterns = {new CrafterPatternInventory(this), new CrafterPatternInventory(this), new CrafterPatternInventory(this)};
	private final ItemPort itemInput = ItemPort.Slots.input(inventory, 0, NUM_INPUT_SLOTS+NUM_PATTERNS);
	private final FluidPort fluidInput = new FluidPort(true, false, tanks)
	{
		@Override
		protected void changed()
		{
			markDirty();
		}
	};
	public final RedstoneControl redstone = new RedstoneControl(this, false, false, REDSTONE);
	/** Whether results can also be used by the patterns before them */
	public boolean recursiveIngredients;
	public boolean playsSound;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.ASSEMBLER;
	}

	/** What one pattern made, first its result, then the containers that are left */
	private static class Crafted
	{
		private final int pattern;
		private final List<ItemStack> stacks = new ArrayList<ItemStack>();

		private Crafted(int pattern)
		{
			this.pattern = pattern;
		}
	}

	@Override
	protected void tickClient()
	{
		ImmersiveEngineering.proxy.handleMachineSound("assembler", this, playsSound, .625f, 1.5, 1.5, 1.5);
	}
	@Override
	protected void tickServer()
	{
		boolean enabled = redstone.isEnabled();
		if(!enabled)
			setPlaysSound(false);
		if(!isTurn(16)||!enabled)
			return;
		List<Crafted> crafted = craft();
		for(int i=0; i<inventory.stacks.length; i++)
			if(inventory.stacks[i]!=null&&inventory.stacks[i].stackSize<=0)
				inventory.stacks[i] = null;
		for(Crafted made : crafted)
			for(int i=0; i<made.stacks.size(); i++)
				if(made.stacks.get(i).stackSize>0)
					store(made.stacks.get(i), made.pattern, i==0);
		for(int i=0; i<NUM_PATTERNS; i++)
		{
			ItemStack waiting = inventory.stacks[NUM_INPUT_SLOTS+i];
			if(waiting!=null&&!isIngredient(waiting, i))
			{
				inventory.stacks[NUM_INPUT_SLOTS+i] = pushOut(waiting);
				markDirty();
			}
		}
		setPlaysSound(!crafted.isEmpty());
	}
	private void setPlaysSound(boolean playsSound)
	{
		if(this.playsSound==playsSound)
			return;
		this.playsSound = playsSound;
		sync();
	}
	private ItemStack pushOut(ItemStack stack)
	{
		return insertInto(stack, new Cell(1, 1, -1), Face.FRONT);
	}

	private List<Crafted> craft()
	{
		List<Crafted> done = new ArrayList<Crafted>();
		int consumption = Config.getInt("assembler_consumption");
		for(int p=0; p<NUM_PATTERNS; p++)
		{
			List<CrafterPatternInventory.Query> queries = patterns[p].getQueries();
			ItemStack output = patterns[p].getOutput();
			if(queries==null||output==null||!canPut(NUM_INPUT_SLOTS+p, output))
				continue;
			List<ItemStack> available = new ArrayList<ItemStack>();
			for(Crafted made : done)
				available.addAll(made.stacks);
			for(ItemStack stack : inventory.stacks)
				if(stack!=null)
					available.add(stack);
			if(energyStorage.extractEnergy(consumption, true)<consumption||!consume(queries, available, true, null))
				continue;
			energyStorage.extractEnergy(consumption, false);
			Crafted made = new Crafted(p);
			made.stacks.add(output.copy());
			consume(queries, available, false, made.stacks);
			done.add(made);
			markDirty();
		}
		return done;
	}
	/** @param remains is filled with the containers that are left */
	private boolean consume(List<CrafterPatternInventory.Query> queries, List<ItemStack> available, boolean simulate, List<ItemStack> remains)
	{
		int[] items = new int[available.size()];
		for(int i=0; i<items.length; i++)
			items[i] = available.get(i).stackSize;
		int[] fluids = new int[NUM_TANKS];
		for(int i=0; i<NUM_TANKS; i++)
			fluids[i] = tanks[i].getFluidAmount();
		for(CrafterPatternInventory.Query query : queries)
		{
			boolean found = false;
			if(query.fluid!=null)
				for(int i=0; i<NUM_TANKS&&!found; i++)
					if(fluids[i]>=query.fluid.amount&&query.fluid.isFluidEqual(tanks[i].getFluid()))
					{
						fluids[i] -= query.fluid.amount;
						if(!simulate)
							tanks[i].drain(query.fluid.amount, true);
						found = true;
					}
			for(int i=0; i<items.length&&!found; i++)
				if(items[i]>0&&query.matches(available.get(i)))
				{
					items[i]--;
					if(!simulate)
					{
						ItemStack rest = getRest(available.get(i).splitStack(1));
						if(rest!=null)
							remains.add(rest);
					}
					found = true;
				}
			if(!found)
				return false;
		}
		return true;
	}
	private static ItemStack getRest(ItemStack used)
	{
		ItemStack rest = used.getItem().hasContainerItem(used)?used.getItem().getContainerItem(used): null;
		return rest==null||rest.isItemStackDamageable()&&rest.getItemDamage()>rest.getMaxDamage()?null: rest;
	}

	private void store(ItemStack stack, int pattern, boolean isResult)
	{
		if(!isIngredient(stack, pattern))
			stack = pushOut(stack);
		if(stack==null||stack.stackSize<=0)
			return;
		if(isResult)
		{
			put(NUM_INPUT_SLOTS+pattern, stack);
			return;
		}
		for(int i=0; i<inventory.stacks.length; i++)
			if(canPut(i, stack))
			{
				put(i, stack);
				return;
			}
		drop(stack, new Cell(1, 1, -1), Face.FRONT);
	}
	private boolean canPut(int slot, ItemStack stack)
	{
		ItemStack here = inventory.stacks[slot];
		return here==null||ItemPort.areSame(here, stack)&&here.stackSize+stack.stackSize<=here.getMaxStackSize();
	}
	private void put(int slot, ItemStack stack)
	{
		if(inventory.stacks[slot]==null)
			inventory.stacks[slot] = stack.copy();
		else
			inventory.stacks[slot].stackSize += stack.stackSize;
		markDirty();
	}
	/** @return whether another pattern needs what one made */
	private boolean isIngredient(ItemStack stack, int pattern)
	{
		for(int p=recursiveIngredients?0: pattern; p<NUM_PATTERNS; p++)
			for(int i=0; i<9; i++)
			{
				ItemStack shown = patterns[p].inv[i];
				if(shown!=null&&shown.getItem()==stack.getItem()&&(!stack.getHasSubtypes()||shown.getItemDamage()==stack.getItemDamage()))
					return true;
			}
		return false;
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.equals(ENERGY)&&(side==null||side==Face.UP)?energyStorage: null;
	}
	@Override
	protected FluidPort getFluidPort(Cell cell, Face side)
	{
		return cell.equals(FLUID_INPUT)&&(side==null||side==Face.BACK)?fluidInput: null;
	}
	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		return cell.equals(ITEM_INPUT)&&side==Face.BACK?itemInput: null;
	}
	@Override
	protected MachineCheck<?>[] getChecks()
	{
		return MachineChecks.of(
				MachineChecks.items(MachineInterfaceHandler.ITEM_INPUT, inventory, 0, NUM_INPUT_SLOTS),
				MachineChecks.tank("assembler/tank_0", tanks[0]),
				MachineChecks.tank("assembler/tank_1", tanks[1]),
				MachineChecks.tank("assembler/tank_2", tanks[2]),
				MachineChecks.items(MachineInterfaceHandler.ITEM_OUTPUT, inventory, NUM_INPUT_SLOTS, NUM_PATTERNS),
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
		return REDSTONE;
	}
	@Override
	protected int getComparatorValue(Cell cell)
	{
		return inventory.getComparatorValue(0, NUM_INPUT_SLOTS);
	}

	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_Assembler;
	}
	@Override
	public ContainerMachine<?> createContainer(InventoryPlayer player)
	{
		return new ContainerAssembler(player, this);
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(message.hasKey("buttonID"))
		{
			int id = message.getInteger("buttonID");
			if(id>=0&&id<NUM_PATTERNS)
				patterns[id].clear();
			else if(id==NUM_PATTERNS)
				recursiveIngredients = !recursiveIngredients;
		}
		else if(message.hasKey("patternSync"))
		{
			int id = message.getInteger("recipe");
			if(id<0||id>=NUM_PATTERNS)
				return;
			NBTTagList list = message.getTagList("patternSync", 10);
			for(int i=0; i<Math.min(9, list.tagCount()); i++)
			{
				NBTTagCompound tag = list.getCompoundTagAt(i);
				int slot = tag.getInteger("slot");
				if(slot>=0&&slot<9)
					patterns[id].setInventorySlotContents(slot, ItemStack.loadItemStackFromNBT(tag));
			}
		}
		markDirty();
	}
	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		inventory.addDrops(drops);
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("inventory", inventory.save());
		for(int i=0; i<NUM_PATTERNS; i++)
			nbt.setTag("pattern"+i, patterns[i].save());
		redstone.save(nbt);
		writeGui(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		inventory.load(nbt.getTagList("inventory", 10));
		for(int i=0; i<NUM_PATTERNS; i++)
			patterns[i].load(nbt.getTagList("pattern"+i, 10));
		redstone.load(nbt);
		readGui(nbt);
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		nbt.setBoolean("playsSound", playsSound);
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		playsSound = nbt.getBoolean("playsSound");
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		nbt.setTag("energy", energyStorage.save());
		for(int i=0; i<NUM_TANKS; i++)
			nbt.setTag("tank"+i, tanks[i].writeToNBT(new NBTTagCompound()));
		nbt.setBoolean("recursiveIngredients", recursiveIngredients);
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		energyStorage.load(nbt.getCompoundTag("energy"));
		for(int i=0; i<NUM_TANKS; i++)
			MachineFluids.load(tanks[i], nbt.getCompoundTag("tank"+i));
		recursiveIngredients = nbt.getBoolean("recursiveIngredients");
	}
}
