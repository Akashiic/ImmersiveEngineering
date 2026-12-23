package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import java.util.List;

import cofh.api.energy.IEnergyStorage;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.ForgeEventFactory;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.api.excavator.MineralVein;
import blusunrize.immersiveengineering.api.excavator.MineralWorldInfo;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.util.FakePlayerUtil;

public class TileEntityExcavator extends TileEntityMachine
{
	public static final Cell WHEEL_CENTER = new Cell(1, 1, 1);
	private static final Cell REDSTONE = new Cell(0, 1, 5);
	private static final Cell[] COMPARATORS = {REDSTONE};
	/** Where blocks have to go, from the center of the wheel on; in the order in which they are dug up */
	private static final Cell[] IN_THE_WAY = {
			new Cell(0, -4, 0), new Cell(0, -4, 1), new Cell(0, -4, 2), new Cell(0, -4, -1), new Cell(0, -4, -2),
			new Cell(1, -4, 1), new Cell(-1, -4, 1), new Cell(1, -4, 0), new Cell(-1, -4, 0), new Cell(1, -4, -1), new Cell(-1, -4, -1)
	};
	/** From north to west, south and east */
	private static final int[] COUNTER_CLOCKWISE = {-1, -1, 4, 5, 3, 2};

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(64000);
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	public boolean active;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.EXCAVATOR;
	}
	public static int turnCounterClockwise(int side)
	{
		return COUNTER_CLOCKWISE[side];
	}

	/** @return the wheel if it is there and complete, or null */
	public TileEntityBucketWheel getWheel()
	{
		TileEntity tile = getTile(WHEEL_CENTER);
		return tile instanceof TileEntityBucketWheel&&((TileEntityBucketWheel)tile).isMaster()?(TileEntityBucketWheel)tile: null;
	}

	@Override
	protected void tickServer()
	{
		TileEntityBucketWheel wheel = getWheel();
		if(wheel==null)
			return;
		wheel.reverseRotation = turnCounterClockwise(wheel.facing)!=facing;
		if(wheel.active!=active)
		{
			wheel.active = active;
			wheel.markDirty();
			wheel.sync();
			sync();
		}
		int target = wheel.rotation%45>40?Math.round(wheel.rotation/360*8)%8: -1;

		int consumption = Config.getInt("excavator_consumption");
		active = redstone.isEnabled()&&energyStorage.extractEnergy(consumption, true)>=consumption;
		if(!active)
			return;
		energyStorage.extractEnergy(consumption, false);
		markDirty();
		if(target<0)
			return;

		boolean changed = false;
		int down = (target+4)%8;
		if(wheel.digStacks[down]==null)
		{
			ItemStack dug = digBlocksInTheWay();
			if(dug==null)
				dug = digOre();
			wheel.digStacks[down] = dug;
			changed = dug!=null;
		}
		ItemStack top = wheel.digStacks[target];
		if(top!=null)
		{
			wheel.digStacks[target] = null;
			changed = true;
			output(top, new Cell(1, 1, 6), Face.FRONT);
			if(Block.getBlockFromItem(top.getItem())!=Blocks.air)
			{
				spawnParticles(top);
				Vec3 hopper = toWorld(.5, 2.5, 1.5);
				worldObj.playSoundEffect(hopper.xCoord, hopper.yCoord, hopper.zCoord, "immersiveengineering:ore_dump", .875f, 1);
			}
		}
		if(changed)
		{
			wheel.markDirty();
			wheel.sync();
		}
	}
	@Override
	@SideOnly(Side.CLIENT)
	protected void tickClient()
	{
		ImmersiveEngineering.proxy.handleMachineSound("ore_conveyor", this, active, .125f, .5, 1.5, 1.5);
	}

	private void spawnParticles(ItemStack stack)
	{
		if(!Config.getBoolean("excavator_particles")||!(worldObj instanceof WorldServer))
			return;
		Vec3 top = toWorld(1.5, 3.5, 1.5);
		Cell way = getOrientation().toWorld(Face.RIGHT.step);
		((WorldServer)worldObj).func_147487_a("iconcrack_"+Item.getIdFromItem(stack.getItem())+"_"+stack.getItemDamage(),
				top.xCoord+.375*way.x, top.yCoord-1, top.zCoord+.375*way.z, 128, .375*way.x, -.5, .375*way.z, .075);
	}

	private ItemStack digBlocksInTheWay()
	{
		if(!(worldObj instanceof WorldServer))
			return null;
		for(Cell way : IN_THE_WAY)
		{
			ItemStack dug = digBlock(toWorld(WHEEL_CENTER.plus(way)));
			if(dug!=null)
				return dug;
		}
		return null;
	}
	/** @return the first thing that comes out of the block, or null */
	private ItemStack digBlock(Cell place)
	{
		int x = place.x, y = place.y, z = place.z;
		Block block = worldObj.getBlock(x, y, z);
		int meta = worldObj.getBlockMetadata(x, y, z);
		if(block.isAir(worldObj, x, y, z)||block.getMaterial().isLiquid()||block.getBlockHardness(worldObj, x, y, z)<0)
			return null;
		FakePlayer player = FakePlayerUtil.getFakePlayer((WorldServer)worldObj);
		if(!block.canHarvestBlock(player, meta))
			return null;
		List<ItemStack> drops = new ArrayList<ItemStack>();
		boolean silkTouch = block.canSilkHarvest(worldObj, player, x, y, z, meta);
		if(silkTouch)
		{
			Item item = Item.getItemFromBlock(block);
			if(item!=null)
				drops.add(new ItemStack(item, 1, item.getHasSubtypes()?meta: 0));
		}
		else
			drops.addAll(block.getDrops(worldObj, x, y, z, meta, 0));
		block.onBlockHarvested(worldObj, x, y, z, meta, player);
		if(!block.removedByPlayer(worldObj, player, x, y, z, true))
			return null;
		block.onBlockDestroyedByPlayer(worldObj, x, y, z, meta);
		ArrayList<ItemStack> items = new ArrayList<ItemStack>(drops);
		ForgeEventFactory.fireBlockHarvesting(items, worldObj, block, x, y, z, meta, 0, 1, silkTouch, player);
		for(int i=1; i<items.size(); i++)
			worldObj.spawnEntityInWorld(new EntityItem(worldObj, x+.5, y+.5, z+.5, items.get(i).copy()));
		worldObj.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(block)+(meta<<12));
		return items.isEmpty()?null: items.get(0);
	}
	private ItemStack digOre()
	{
		Cell wheel = toWorld(WHEEL_CENTER);
		MineralVein vein = ExcavatorHandler.getRandomMineral(worldObj, wheel.x, wheel.z);
		if(vein==null || vein.isDepleted())
			return null;
		MineralMix mineral = vein.getMineral();
		ItemStack ore = mineral.getRandomOre(worldObj.rand);
		vein.deplete();
		if(ore==null)
			return null;
		if(worldObj.rand.nextFloat()<mineral.failChance || worldObj.rand.nextFloat()<vein.getFailChance(wheel.x, wheel.z))
			ore = mineral.getRandomSpoil(worldObj.rand);
		if(ore==null)
			return null;
		Block block = Block.getBlockFromItem(ore.getItem());
		if(block!=Blocks.air)
		{
			Vec3 place = toWorld(1.5, -1.5, 1.5);
			worldObj.playSoundEffect(place.xCoord, place.yCoord, place.zCoord, block.stepSound.getBreakSound(), 1, 1);
		}
		return ore;
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.isBetween(2, 0, 4, 2, 2, 4)&&(side==null||side==Face.LEFT)?energyStorage: null;
	}
	@Override
	protected MachineCheck<?>[] getChecks()
	{
		return MachineChecks.of(
				MachineChecks.active(() -> active));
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
		if(getWheel()==null)
			return 0;
		Cell wheel = toWorld(WHEEL_CENTER);
		MineralWorldInfo info = ExcavatorHandler.getMineralWorldInfo(worldObj, wheel.x, wheel.z);
		if(info==null || info.veins.isEmpty())
			return 0;
		if(ExcavatorHandler.mineralVeinYield<=0)
			return 15;
		long depletion = 0;
		for(MineralVein vein : info.veins)
			depletion += vein.getDepletion();
		depletion /= info.veins.size();
		return MathHelper.ceiling_float_int(Math.max(ExcavatorHandler.mineralVeinYield-depletion, 0)/(float)ExcavatorHandler.mineralVeinYield*15);
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("energy", energyStorage.save());
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		energyStorage.load(nbt.getCompoundTag("energy"));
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
