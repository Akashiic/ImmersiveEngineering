package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import java.util.List;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.DirectIntake;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.MachineProcessor;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessInWorld;
import blusunrize.immersiveengineering.common.crafting.MetalPressPackingRecipes;
import blusunrize.immersiveengineering.common.util.Utils;

public class TileEntityMetalPress extends TileEntityMachine implements ProcessContext<MetalPressRecipe>
{
	public static final float TRANSLATION_DISTANCE = 2.5f;
	private static final float STANDARD_TRANSPORT_TIME = 16f*(TRANSLATION_DISTANCE/2);
	private static final float STANDARD_PRESS_TIME = 3.75f;
	private static final float MIN_CYCLE_TIME = 60f;
	private static final Cell REDSTONE = new Cell(1, 0, 0);
	private static final Cell INPUT = new Cell(0, 1, 0);
	private static final Cell ENERGY = new Cell(1, 2, 0);

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(16000);
	public final MachineProcessor<MetalPressRecipe, ProcessInWorld<MetalPressRecipe>> processor = new MachineProcessor<MetalPressRecipe, ProcessInWorld<MetalPressRecipe>>(
			this, 3, ticks -> 1-(getTransportTime(ticks)+getPressTime(ticks))/ticks, 3, ProcessInWorld::new, MetalPressPackingRecipes::findById).onQueueChange(this::sync);
	private final DirectIntake<MetalPressRecipe> intake = new DirectIntake<MetalPressRecipe>(processor, stack -> MetalPressRecipe.findRecipe(this.mold, stack, true), false);
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	public ItemStack mold;
	public boolean active;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.METAL_PRESS;
	}
	public static float getTransportTime(float processMaxTicks)
	{
		return processMaxTicks>=MIN_CYCLE_TIME?STANDARD_TRANSPORT_TIME: processMaxTicks*STANDARD_TRANSPORT_TIME/MIN_CYCLE_TIME;
	}
	public static float getPressTime(float processMaxTicks)
	{
		return processMaxTicks>=MIN_CYCLE_TIME?STANDARD_PRESS_TIME: processMaxTicks*STANDARD_PRESS_TIME/MIN_CYCLE_TIME;
	}

	@Override
	protected void tickServer()
	{
		boolean wasActive = active;
		intake.update();
		active = processor.tick(this, redstone.isEnabled());
		if(active!=wasActive)
			sync();
	}
	@Override
	protected void tickClient()
	{
		if(!active)
			return;
		for(ProcessInWorld<MetalPressRecipe> process : processor.getQueue())
		{
			float transportTime = getTransportTime(process.maxTicks);
			float pressTime = getPressTime(process.maxTicks);
			playAt("metal_press_piston", process.processTick, transportTime);
			playAt("metal_press_smash", process.processTick, transportTime+pressTime);
			playAt("metal_press_piston", process.processTick, process.maxTicks-transportTime);
			process.processTick++;
		}
	}
	private void playAt(String sound, int tick, float time)
	{
		if(tick>=time&&tick<time+1)
			playSound(sound, REDSTONE, .3f, 1);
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
				MachineChecks.active(() -> active),
				MachineChecks.fill(MachineInterfaceHandler.ITEM_INPUT, () -> processor.getQueueFill(false)),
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
		ItemStack held = player.getCurrentEquippedItem();
		boolean remove = player.isSneaking()&&mold!=null;
		if(!remove&&!MetalPressRecipe.isValidMold(held))
			return false;
		if(worldObj.isRemote)
			return true;
		ItemStack old = mold;
		mold = null;
		if(!remove)
		{
			mold = Utils.copyStackWithAmount(held, 1);
			if(--held.stackSize<=0)
			{
				player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
				held = null;
			}
		}
		if(old!=null)
			if(held==null)
				player.inventory.setInventorySlotContents(player.inventory.currentItem, old);
			else
				player.entityDropItem(old, 0);
		player.inventoryContainer.detectAndSendChanges();
		markDirty();
		sync();
		return true;
	}
	@Override
	protected void onEntityInside(Cell cell, Entity entity)
	{
		if(worldObj.isRemote||!cell.equals(INPUT)||!(entity instanceof EntityItem)||entity.isDead)
			return;
		ItemStack stack = ((EntityItem)entity).getEntityItem();
		ItemStack rest = stack==null?null: intake.insertInto(stack, false);
		if(rest==null)
			entity.setDead();
		else if(rest!=stack)
			((EntityItem)entity).setEntityItemStack(rest);
	}

	@Override
	public AveragingEnergyStorage getEnergy()
	{
		return energyStorage;
	}
	@Override
	public void outputItem(ItemStack stack)
	{
		output(stack, new Cell(3, 1, 0), Face.RIGHT);
	}
	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		if(mold!=null)
			drops.add(mold.copy());
		if(intake.getWaiting()!=null)
			drops.add(intake.getWaiting());
	}

	private void saveCommon(NBTTagCompound nbt)
	{
		if(mold!=null)
			nbt.setTag("mold", mold.writeToNBT(new NBTTagCompound()));
		nbt.setTag("processor", processor.save());
	}
	private void loadCommon(NBTTagCompound nbt)
	{
		mold = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("mold"));
		processor.load(nbt.getTagList("processor", 10));
	}
	@Override
	protected void save(NBTTagCompound nbt)
	{
		saveCommon(nbt);
		nbt.setTag("energy", energyStorage.save());
		intake.save(nbt, "waiting");
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		loadCommon(nbt);
		energyStorage.load(nbt.getCompoundTag("energy"));
		intake.load(nbt, "waiting");
		redstone.load(nbt);
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		saveCommon(nbt);
		nbt.setBoolean("active", active);
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		loadCommon(nbt);
		active = nbt.getBoolean("active");
	}
}
