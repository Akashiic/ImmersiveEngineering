package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import java.util.ArrayList;
import java.util.List;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.fluids.FluidTank;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FluidPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.MachineProcessor;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessInWorld;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

public class TileEntityBottlingMachine extends TileEntityMachine implements ProcessContext<BottlingMachineRecipe>
{
	public static final float TRANSLATION_DISTANCE = 2.5f;
	private static final float STANDARD_TRANSPORT_TIME = 16f*(TRANSLATION_DISTANCE/2);
	private static final float STANDARD_LIFT_TIME = 3.75f;
	private static final float MIN_CYCLE_TIME = 60f;
	private static final Cell REDSTONE = new Cell(1, 0, 1);
	private static final Cell ITEM_INPUT = new Cell(0, 1, 1);
	private static final Cell FLUID_INPUT = new Cell(0, 0, 0);
	private static final Cell ENERGY = new Cell(2, 1, 0);

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(16000);
	public final FluidTank tank = new FluidTank(8000);
	private final FluidPort fluidInput = new FluidPort(true, false, tank)
	{
		@Override
		protected void changed()
		{
			markDirty();
			tankChanged = true;
		}
	};
	public final MachineProcessor<BottlingMachineRecipe, ProcessInWorld<BottlingMachineRecipe>> processor = new MachineProcessor<BottlingMachineRecipe, ProcessInWorld<BottlingMachineRecipe>>(
			this, 2, ticks -> 1-(getTransportTime(ticks)+getLiftTime(ticks))/ticks, 2, (recipes, nbt) -> new BottlingProcess(this, recipes, nbt),
			id -> MultiblockRecipe.findById(BottlingMachineRecipe.recipeList, id)).onQueueChange(this::sync);
	private final ItemPort.Intake intake = new ItemPort.Intake()
	{
		@Override
		public ItemStack insertInto(ItemStack stack, boolean simulate)
		{
			BottlingProcess process = createProcess(stack);
			if(process==null||!processor.add(process, simulate, false))
				return stack;
			int taken = process.inputItems.get(0).stackSize;
			return stack.stackSize<=taken?null: Utils.copyStackWithAmount(stack, stack.stackSize-taken);
		}
	};
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	public boolean allowPartialFill;
	public boolean active;
	private boolean tankChanged;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.BOTTLING_MACHINE;
	}
	public static float getTransportTime(float processMaxTicks)
	{
		return processMaxTicks>=MIN_CYCLE_TIME?STANDARD_TRANSPORT_TIME: processMaxTicks*STANDARD_TRANSPORT_TIME/MIN_CYCLE_TIME;
	}
	public static float getLiftTime(float processMaxTicks)
	{
		return processMaxTicks>=MIN_CYCLE_TIME?STANDARD_LIFT_TIME: processMaxTicks*STANDARD_LIFT_TIME/MIN_CYCLE_TIME;
	}
	/** What happens to the items when they come in, or null */
	private BottlingProcess createProcess(ItemStack... stacks)
	{
		BottlingMachineRecipe recipe = BottlingMachineRecipe.findRecipe(tank.getFluid(), stacks);
		if(recipe!=null)
			return new BottlingProcess(this, recipe, recipe.getTakenStacks(stacks));
		return MachineFluids.isContainer(stacks[0])?new BottlingProcess(this, Utils.copyStackWithAmount(stacks[0], 1)): null;
	}

	@Override
	protected void tickServer()
	{
		boolean wasActive = active;
		intake.update();
		active = processor.tick(this, redstone.isEnabled());
		if(active||wasActive||tankChanged)
			sync();
		tankChanged = false;
	}
	@Override
	protected void tickClient()
	{
		if(!active)
			return;
		for(ProcessInWorld<BottlingMachineRecipe> process : processor.getQueue())
			if(process.processTick==STANDARD_TRANSPORT_TIME-12)
			{
				playSound("bottling", new Cell(1, 1, 1), .125f, .8f);
				break;
			}
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.equals(ENERGY)&&(side==null||side==Face.UP)?energyStorage: null;
	}
	@Override
	protected FluidPort getFluidPort(Cell cell, Face side)
	{
		return cell.equals(FLUID_INPUT)&&(side==null||side==Face.FRONT||side==Face.RIGHT)?fluidInput: null;
	}
	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		return cell.equals(ITEM_INPUT)&&side==Face.RIGHT?intake: null;
	}
	@Override
	protected MachineCheck<?>[] getChecks()
	{
		return MachineChecks.of(
				MachineChecks.active(() -> active),
				MachineChecks.tank(MachineInterfaceHandler.FLUID_INPUT, tank),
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
		if(!Utils.isHammer(player.getCurrentEquippedItem()))
			return false;
		if(!worldObj.isRemote)
		{
			allowPartialFill = !allowPartialFill;
			markDirty();
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CHAT_INFO+"bottling_machine."+(allowPartialFill?"partialFill": "completeFill")));
		}
		return true;
	}
	@Override
	@SuppressWarnings("unchecked")
	protected void onEntityInside(Cell cell, Entity entity)
	{
		if(worldObj.isRemote||!cell.equals(ITEM_INPUT)||!(entity instanceof EntityItem)||entity.isDead)
			return;
		Cell place = toWorld(cell);
		List<EntityItem> items = new ArrayList<EntityItem>();
		List<ItemStack> stacks = new ArrayList<ItemStack>();
		for(EntityItem item : (List<EntityItem>)worldObj.getEntitiesWithinAABB(EntityItem.class, AxisAlignedBB.getBoundingBox(place.x, place.y, place.z, place.x+1, place.y+1, place.z+1)))
			if(!item.isDead&&item.getEntityItem()!=null)
			{
				items.add(item);
				stacks.add(item.getEntityItem());
			}
		BottlingProcess process = stacks.isEmpty()?null: createProcess(stacks.toArray(new ItemStack[stacks.size()]));
		if(process==null||!processor.add(process, false, false))
			return;
		for(ItemStack taken : process.inputItems)
		{
			int left = taken.stackSize;
			for(EntityItem item : items)
			{
				ItemStack stack = item.getEntityItem();
				if(left<=0||item.isDead||!ItemPort.areSame(stack, taken))
					continue;
				int here = Math.min(left, stack.stackSize);
				left -= here;
				if(here>=stack.stackSize)
					item.setDead();
				else
					item.setEntityItemStack(Utils.copyStackWithAmount(stack, stack.stackSize-here));
			}
		}
	}

	@Override
	public AveragingEnergyStorage getEnergy()
	{
		return energyStorage;
	}
	@Override
	public void outputItem(ItemStack stack)
	{
		output(stack, new Cell(3, 1, 1), Face.RIGHT);
	}
	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		for(ProcessInWorld<BottlingMachineRecipe> process : processor.getQueue())
			for(ItemStack stack : process.inputItems)
				drops.add(stack.copy());
		if(intake.getWaiting()!=null)
			drops.add(intake.getWaiting());
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("processor", processor.save());
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setTag("energy", energyStorage.save());
		nbt.setBoolean("allowPartialFill", allowPartialFill);
		intake.save(nbt, "waiting");
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		processor.load(nbt.getTagList("processor", 10));
		MachineFluids.load(tank, nbt.getCompoundTag("tank"));
		energyStorage.load(nbt.getCompoundTag("energy"));
		allowPartialFill = nbt.getBoolean("allowPartialFill");
		intake.load(nbt, "waiting");
		redstone.load(nbt);
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		nbt.setTag("processor", processor.save());
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setBoolean("active", active);
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		processor.load(nbt.getTagList("processor", 10));
		MachineFluids.load(tank, nbt.getCompoundTag("tank"));
		active = nbt.getBoolean("active");
	}
}
