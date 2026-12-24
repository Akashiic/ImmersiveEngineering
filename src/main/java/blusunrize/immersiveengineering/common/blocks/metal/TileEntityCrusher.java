package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import java.util.List;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.crafting.CrusherRecipe;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.common.EventHandler;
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
import blusunrize.immersiveengineering.common.util.IEDamageSources;

public class TileEntityCrusher extends TileEntityMachine implements ProcessContext<CrusherRecipe>
{
	private static final Cell REDSTONE = new Cell(0, 1, 2);
	private static final Cell ENERGY = new Cell(4, 1, 1);
	private static final double[] PARTICLES = {2, 2.5, 3};

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(32000);
	public final MachineProcessor<CrusherRecipe, ProcessInWorld<CrusherRecipe>> processor = new MachineProcessor<CrusherRecipe, ProcessInWorld<CrusherRecipe>>(
			this, 2048, 0, 1, ProcessInWorld::new, id -> MultiblockRecipe.findById(CrusherRecipe.recipeList, id));
	private final DirectIntake<CrusherRecipe> intake = new DirectIntake<CrusherRecipe>(processor, CrusherRecipe::findRecipe, true);
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	public boolean active;
	public float barrelAngle;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.CRUSHER;
	}

	@Override
	protected void tickServer()
	{
		boolean wasActive = active;
		intake.update();
		active = processor.tick(this, redstone.isEnabled());
		if(active!=wasActive)
			sync();
		if(active&&processor.getQueueSize()>0)
		{
			ItemStack stack = processor.getQueue().get(0).inputItems.get(0);
			String particle = "iconcrack_"+Item.getIdFromItem(stack.getItem())+"_"+stack.getItemDamage();
			for(double x : PARTICLES)
			{
				Vec3 place = toWorld(x, 2.125, 1.5);
				((WorldServer)worldObj).func_147487_a(particle, place.xCoord, place.yCoord, place.zCoord, 8, .125, .75, .125, .0625);
			}
		}
	}
	@Override
	protected void tickClient()
	{
		if(active)
			barrelAngle = (barrelAngle+18)%360;
		ImmersiveEngineering.proxy.handleMachineSound("crusher", this, active, .5f, 2.5, 1.5, 1.5);
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.equals(ENERGY)&&(side==null||side==Face.UP)?energyStorage: null;
	}
	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		return cell.y==2&&cell.x>0&&cell.x<4?intake: null;
	}
	@Override
	protected MachineCheck<?>[] getChecks()
	{
		return MachineChecks.of(
				MachineChecks.active(() -> active),
				MachineChecks.fill(MachineInterfaceHandler.ITEM_INPUT, () -> processor.getQueueFill(true)),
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
		return redstone.cells;
	}
	@Override
	protected int getComparatorValue(Cell cell)
	{
		float fill = processor.getQueueFill(false);
		return MathHelper.ceiling_float_int(fill*14)+(fill>0?1: 0);
	}

	@Override
	protected void onEntityInside(Cell cell, Entity entity)
	{
		if(worldObj.isRemote||cell.y<1||cell.x<1||cell.x>3||entity.isDead||!redstone.isEnabled())
			return;
		if(!entity.boundingBox.intersectsWith(toWorld(AxisAlignedBB.getBoundingBox(1.4375, 1.25, .4375, 3.5625, 2.5, 2.5625))))
			return;
		if(entity instanceof EntityItem)
		{
			ItemStack stack = ((EntityItem)entity).getEntityItem();
			ItemStack rest = stack==null?null: intake.insert(stack, false);
			if(rest==null)
				entity.setDead();
			else if(rest!=stack)
				((EntityItem)entity).setEntityItemStack(rest);
		}
		else if(entity instanceof EntityLivingBase&&!(entity instanceof EntityPlayer&&((EntityPlayer)entity).capabilities.disableDamage))
		{
			int consumed = energyStorage.extractEnergy(80, false);
			if(consumed>0)
			{
				EventHandler.crusherMap.put(entity.getUniqueID(), this::outputItem);
				entity.attackEntityFrom(IEDamageSources.causeCrusherDamage(), consumed/20f);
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
		output(stack, new Cell(2, 0, 3), Face.FRONT);
	}
	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		for(ProcessInWorld<CrusherRecipe> process : processor.getQueue())
			for(ItemStack stack : process.inputItems)
				drops.add(stack.copy());
		if(intake.getWaiting()!=null)
			drops.add(intake.getWaiting());
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("energy", energyStorage.save());
		nbt.setTag("processor", processor.save());
		intake.save(nbt, "waiting");
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		energyStorage.load(nbt.getCompoundTag("energy"));
		processor.load(nbt.getTagList("processor", 10));
		intake.load(nbt, "waiting");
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
}
