package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.SawmillProcess;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import blusunrize.immersiveengineering.common.util.Utils;

public class TileEntitySawmill extends TileEntityMachine
{
	private static final int MAX_PROCESSES = 6;
	private static final int COMBINED_LOGS = 3;
	private static final int ENERGY_TO_HURT = 80;
	private static final Cell REDSTONE = new Cell(0, 1, 2);
	private static final Cell ENERGY = new Cell(2, 1, 0);
	private static final Cell INPUT = new Cell(0, 1, 1);

	public enum State
	{
		NOT_RUNNING,
		RUNNING_NO_BLADE,
		IDLE_WITH_BLADE,
		SAWING
	}

	public final EnergyStorage energyStorage = new EnergyStorage(32000);
	public ItemStack sawblade;
	public final List<SawmillProcess> processes = new ArrayList<SawmillProcess>();
	/** How many of the same kind came right after each other */
	private int combinedLogs;
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	private final ItemPort.Intake intake = new ItemPort.Intake()
	{
		@Override
		public ItemStack insertInto(ItemStack stack, boolean simulate)
		{
			return addProcess(stack, simulate);
		}
	};
	public State state = State.NOT_RUNNING;
	/** For the client: in degrees */
	public float bladeRotation;
	private State lastState = State.NOT_RUNNING;
	private int sawingTicks;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.SAWMILL;
	}

	@Override
	protected void tickServer()
	{
		boolean enabled = redstone.isEnabled();
		boolean changed = false;
		if(enabled)
		{
			intake.update();
			List<ItemStack> secondaries = new ArrayList<ItemStack>();
			Iterator<SawmillProcess> it = processes.iterator();
			while(it.hasNext())
			{
				SawmillProcess process = it.next();
				if(process.tick(energyStorage, sawblade!=null, secondaries))
					markDirty();
				if(process.isFinished())
				{
					output(process.getCurrentStack(sawblade!=null), new Cell(5, 1, 1), Face.RIGHT);
					it.remove();
					if(sawblade!=null&&sawblade.attemptDamageItem(Config.getInt("sawmill_bladeDamage"), worldObj.rand))
						sawblade = null;
					changed = true;
				}
			}
			for(ItemStack secondary : secondaries)
				output(secondary, new Cell(3, 0, 3), Face.FRONT);
		}
		State now;
		if(energyStorage.getEnergyStored()<=0||!enabled||processes.isEmpty()&&sawblade==null)
			now = State.NOT_RUNNING;
		else if(processes.isEmpty())
			now = State.IDLE_WITH_BLADE;
		else
			now = sawblade==null?State.RUNNING_NO_BLADE: State.SAWING;
		if(changed||state!=now)
		{
			state = now;
			markDirty();
			sync();
		}
	}
	/** @return what does not fit */
	private ItemStack addProcess(ItemStack stack, boolean simulate)
	{
		if(processes.size()>=MAX_PROCESSES)
			return stack;
		boolean combined = false;
		if(!processes.isEmpty())
		{
			SawmillProcess last = processes.get(processes.size()-1);
			combined = last.input.getItem()==stack.getItem()&&last.input.getItemDamage()==stack.getItemDamage()&&combinedLogs<COMBINED_LOGS;
			if(last.getProgress()<(combined?.1f: .5f))
				return stack;
		}
		if(!simulate)
		{
			combinedLogs = combined?combinedLogs+1: 1;
			processes.add(new SawmillProcess(Utils.copyStackWithAmount(stack, 1)));
			markDirty();
			sync();
		}
		return stack.stackSize<=1?null: Utils.copyStackWithAmount(stack, stack.stackSize-1);
	}

	@Override
	protected void tickClient()
	{
		for(State possible : State.values())
			if(possible==State.IDLE_WITH_BLADE||possible==State.SAWING)
				ImmersiveEngineering.proxy.handleMachineSound(possible==State.SAWING?"saw_full": "saw_empty", this, state==possible, .4f, 2.5, 1, 1.5);
		if(state==State.NOT_RUNNING&&lastState!=State.NOT_RUNNING)
			playSound("saw_shutdown", new Cell(2, 1, 1), .4f, 1);
		lastState = state;
		if(state==State.NOT_RUNNING)
			return;
		bladeRotation = (bladeRotation+36)%360;
		SawmillProcess sawing = null;
		for(SawmillProcess process : processes)
		{
			process.tickClient();
			if(sawing==null&&process.isSawing())
				sawing = process;
		}
		if(sawing==null)
		{
			sawingTicks = -1;
			return;
		}
		spawnChips(sawing.getCurrentStack(true));
		if(++sawingTicks%21==0)
			playSound("saw_full", new Cell(2, 1, 1), .4f, 1);
	}
	private void spawnChips(ItemStack stack)
	{
		AxisAlignedBB blade = getBlade();
		Cell direction = getOrientation().toWorld(Face.RIGHT.step);
		String name = stack.getItemSpriteNumber()==0?"blockcrack_"+Block.getIdFromBlock(Block.getBlockFromItem(stack.getItem())): "iconcrack_"+Item.getIdFromItem(stack.getItem());
		Random rand = worldObj.rand;
		worldObj.spawnParticle(name+"_"+stack.getItemDamage(),
				blade.minX+rand.nextDouble()*(blade.maxX-blade.minX), blade.minY+rand.nextDouble()*(blade.maxY-blade.minY), blade.minZ+rand.nextDouble()*(blade.maxZ-blade.minZ),
				rand.nextDouble()*direction.x*.3, rand.nextDouble()*.3, rand.nextDouble()*direction.z*.3);
	}
	private AxisAlignedBB getBlade()
	{
		return toWorld(AxisAlignedBB.getBoundingBox(2.6875, 1, 1.375, 4.3125, 2, 1.625));
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.equals(ENERGY)&&(side==null||side==Face.UP)?energyStorage: null;
	}
	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		return cell.equals(INPUT)&&side==Face.RIGHT?intake: null;
	}
	@Override
	protected MachineCheck<?>[] getChecks()
	{
		return MachineChecks.of(
				MachineChecks.active(() -> state==State.SAWING),
				MachineChecks.fill(MachineInterfaceHandler.ITEM_INPUT, () -> processes.size()/(double)MAX_PROCESSES),
				MachineChecks.energy(energyStorage),
				MachineChecks.fill("sawmill/blade", () -> sawblade==null?0: 1-sawblade.getItemDamage()/(double)sawblade.getMaxDamage()));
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
		return sawblade==null?0: MathHelper.ceiling_float_int((1-sawblade.getItemDamage()/(float)sawblade.getMaxDamage())*15);
	}

	@Override
	protected void onEntityInside(Cell cell, Entity entity)
	{
		if(worldObj.isRemote||entity.isDead||!redstone.isEnabled())
			return;
		if(cell.equals(INPUT)&&entity instanceof EntityItem)
		{
			ItemStack stack = ((EntityItem)entity).getEntityItem();
			ItemStack rest = stack==null?null: intake.insert(0, stack, false);
			if(rest==null)
				entity.setDead();
			else if(rest!=stack)
				((EntityItem)entity).setEntityItemStack(rest);
		}
		else if(entity instanceof EntityLivingBase&&sawblade!=null&&getBlade().intersectsWith(entity.boundingBox))
			hurt(entity);
	}
	private void hurt(Entity entity)
	{
		if(entity instanceof EntityPlayer&&((EntityPlayer)entity).capabilities.disableDamage)
			return;
		if(energyStorage.extractEnergy(ENERGY_TO_HURT, false)>0)
		{
			entity.attackEntityFrom(IEDamageSources.causeSawmillDamage(), 7);
			markDirty();
		}
	}
	@Override
	protected boolean onClick(EntityPlayer player, Cell cell, Face side, float hitX, float hitY, float hitZ)
	{
		ItemStack held = player.getCurrentEquippedItem();
		if(redstone.isEnabled()&&sawblade!=null)
		{
			if(!worldObj.isRemote&&player.isSneaking()&&held==null)
				hurt(player);
			return true;
		}
		int slot = player.inventory.currentItem;
		if(player.isSneaking()&&sawblade!=null&&held==null)
		{
			if(!worldObj.isRemote)
			{
				player.inventory.setInventorySlotContents(slot, sawblade);
				sawblade = null;
				markDirty();
				sync();
			}
			return true;
		}
		if(held==null||held.getItem()!=IEContent.itemSawblade)
			return false;
		if(!worldObj.isRemote)
		{
			ItemStack before = sawblade;
			sawblade = Utils.copyStackWithAmount(held, 1);
			player.inventory.decrStackSize(slot, 1);
			if(before!=null)
				if(player.inventory.getStackInSlot(slot)==null)
					player.inventory.setInventorySlotContents(slot, before);
				else
					player.entityDropItem(before, 0);
			markDirty();
			sync();
		}
		return true;
	}

	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		if(sawblade!=null)
			drops.add(sawblade);
	}

	private void writeProcesses(NBTTagCompound nbt)
	{
		if(sawblade!=null)
			nbt.setTag("sawblade", sawblade.writeToNBT(new NBTTagCompound()));
		NBTTagList list = new NBTTagList();
		for(SawmillProcess process : processes)
			list.appendTag(process.save());
		nbt.setTag("processes", list);
	}
	private void readProcesses(NBTTagCompound nbt)
	{
		sawblade = nbt.hasKey("sawblade")?ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("sawblade")): null;
		processes.clear();
		NBTTagList list = nbt.getTagList("processes", 10);
		for(int i=0; i<list.tagCount(); i++)
		{
			SawmillProcess process = SawmillProcess.load(list.getCompoundTagAt(i));
			if(process!=null)
				processes.add(process);
		}
	}
	@Override
	protected void save(NBTTagCompound nbt)
	{
		writeProcesses(nbt);
		energyStorage.writeToNBT(nbt);
		nbt.setInteger("combinedLogs", combinedLogs);
		intake.save(nbt, "waiting");
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		readProcesses(nbt);
		energyStorage.readFromNBT(nbt);
		combinedLogs = nbt.getInteger("combinedLogs");
		intake.load(nbt, "waiting");
		redstone.load(nbt);
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		writeProcesses(nbt);
		nbt.setByte("active", (byte)state.ordinal());
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		readProcesses(nbt);
		state = State.values()[nbt.getByte("active")];
	}
}
