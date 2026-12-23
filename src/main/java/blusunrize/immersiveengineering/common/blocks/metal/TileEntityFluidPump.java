package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.api.fluid.IFluidPipe;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.devices.ISideConfig;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

/** Moves fluids out of tanks and out of the world into pipes, with pressure if it has energy */
public class TileEntityFluidPump extends TileEntityDevice implements IFluidHandler, IEnergyReceiver, ISideConfig, IFluidPipe, IBlockOverlayText
{
	private static final int MAX_BLOCKS = 2048;

	public final int[] sideConfig = {INPUT, NONE, NONE, NONE, NONE, NONE};
	public final FluidTank tank = new FluidTank(4000);
	public final EnergyStorage energyStorage = new EnergyStorage(8000);
	private boolean placeCobble = true;
	private boolean redstoneInverted = false;

	private boolean searching = false;
	private Fluid searchedFluid = null;
	private final Queue<ChunkCoordinates> next = new ArrayDeque<ChunkCoordinates>();
	private final Set<ChunkCoordinates> checked = new HashSet<ChunkCoordinates>();
	/** The sources that were found, taken from the end */
	private final List<ChunkCoordinates> sources = new ArrayList<ChunkCoordinates>();

	@Override
	public void updateEntity()
	{
		if(dummy!=0 || worldObj.isRemote)
			return;
		if(tank.getFluidAmount()>0)
		{
			int moved = output(tank.getFluid(), true);
			if(moved>0)
			{
				tank.drain(moved, true);
				markDirty();
			}
		}
		if(canRun())
		{
			for(ForgeDirection side : ForgeDirection.VALID_DIRECTIONS)
				if(sideConfig[side.ordinal()]==INPUT)
					takeFrom(side);
			long time = worldObj.getTotalWorldTime();
			if(time%40==(((xCoord^zCoord)%40+40)%40))
			{
				if(sources.isEmpty())
					startSearch();
				else
					takeSource();
			}
		}
		if(searching)
			search();
	}
	private boolean canRun()
	{
		TileEntityFluidPump top = getPart(1);
		return (isPowered() || top!=null && top.isPowered())!=redstoneInverted;
	}
	private void takeFrom(ForgeDirection side)
	{
		IFluidHandler handler = getHandler(side);
		if(handler==null)
		{
			takeInfinite(side);
			return;
		}
		FluidStack fluid = handler.drain(side.getOpposite(), IFluidPipe.getTransferableAmount(canOutputPressurized(false)), false);
		if(fluid==null || fluid.amount<=0)
			return;
		int moved = output(fluid, true);
		if(moved>0)
			handler.drain(side.getOpposite(), moved, true);
	}
	@SuppressWarnings("unchecked")
	private IFluidHandler getHandler(ForgeDirection side)
	{
		IFluidHandler handler = TileEntityFluidPipe.getHandler(getNeighbour(side.ordinal()), side.getOpposite());
		if(handler!=null)
			return handler;
		int x = xCoord+side.offsetX, y = yCoord+side.offsetY, z = zCoord+side.offsetZ;
		for(Entity entity : (List<Entity>)worldObj.getEntitiesWithinAABB(Entity.class, AxisAlignedBB.getBoundingBox(x, y, z, x+1, y+1, z+1)))
			if(entity instanceof IFluidHandler)
				return (IFluidHandler)entity;
		return null;
	}
	private boolean usePower(String key, boolean consume)
	{
		int amount = Config.getInt(key);
		if(energyStorage.extractEnergy(amount, true)<amount)
			return false;
		if(consume)
			energyStorage.extractEnergy(amount, false);
		return true;
	}

	/** @return whether new sources of it come up between others */
	private static boolean isInfinite(Fluid fluid)
	{
		return fluid==FluidRegistry.WATER && Config.getBoolean("pump_infiniteWater");
	}
	private boolean isSource(int x, int y, int z, Fluid fluid)
	{
		FluidStack here = Utils.drainFluidBlock(worldObj, x, y, z, false);
		return here!=null && here.getFluid()==fluid;
	}
	private void takeInfinite(ForgeDirection side)
	{
		if(worldObj.getTotalWorldTime()%20!=(((xCoord^zCoord)%20+20)%20) || !usePower("pump_consumption", false))
			return;
		int x = xCoord+side.offsetX, y = yCoord+side.offsetY, z = zCoord+side.offsetZ;
		FluidStack fluid = Utils.drainFluidBlock(worldObj, x, y, z, false);
		if(fluid==null || !isInfinite(fluid.getFluid()) || tank.fill(new FluidStack(fluid.getFluid(), 1000), false)!=1000)
			return;
		int connected = 0;
		for(int i=2; i<6; i++)
		{
			ForgeDirection dir = ForgeDirection.getOrientation(i);
			if(isSource(x+dir.offsetX, y, z+dir.offsetZ, fluid.getFluid()))
				connected++;
		}
		if(connected<2)
			return;
		usePower("pump_consumption", true);
		tank.fill(new FluidStack(fluid.getFluid(), 1000), true);
		markDirty();
	}
	private void takeSource()
	{
		int last = sources.size()-1;
		ChunkCoordinates pos = sources.get(last);
		FluidStack fluid = Utils.drainFluidBlock(worldObj, pos.posX, pos.posY, pos.posZ, false);
		if(fluid==null)
			sources.remove(last);
		else if(tank.fill(fluid, false)==fluid.amount && usePower("pump_consumption", true))
		{
			fluid = Utils.drainFluidBlock(worldObj, pos.posX, pos.posY, pos.posZ, true);
			if(Config.getBoolean("pump_placeCobble") && placeCobble)
				worldObj.setBlock(pos.posX, pos.posY, pos.posZ, Blocks.cobblestone);
			tank.fill(fluid, true);
			sources.remove(last);
			markDirty();
		}
	}
	private void startSearch()
	{
		next.clear();
		sources.clear();
		checked.clear();
		searchedFluid = null;
		for(ForgeDirection side : ForgeDirection.VALID_DIRECTIONS)
			if(sideConfig[side.ordinal()]==INPUT)
			{
				next.add(new ChunkCoordinates(xCoord+side.offsetX, yCoord+side.offsetY, zCoord+side.offsetZ));
				searching = true;
			}
	}
	private void search()
	{
		for(int i=0; i<64 && sources.size()<MAX_BLOCKS && !next.isEmpty(); i++)
		{
			ChunkCoordinates pos = next.poll();
			if(!checked.add(pos))
				continue;
			Fluid fluid = getFluid(pos);
			if(fluid==null || isInfinite(fluid) || searchedFluid!=null && fluid!=searchedFluid)
				continue;
			searchedFluid = fluid;
			if(Utils.drainFluidBlock(worldObj, pos.posX, pos.posY, pos.posZ, false)!=null)
				sources.add(pos);
			for(ForgeDirection side : ForgeDirection.VALID_DIRECTIONS)
			{
				ChunkCoordinates neighbour = new ChunkCoordinates(pos.posX+side.offsetX, pos.posY+side.offsetY, pos.posZ+side.offsetZ);
				if(!checked.contains(neighbour) && getFluid(neighbour)==searchedFluid)
					next.add(neighbour);
			}
		}
		if(sources.size()>=MAX_BLOCKS || next.isEmpty())
			searching = false;
	}
	private Fluid getFluid(ChunkCoordinates pos)
	{
		return worldObj.blockExists(pos.posX, pos.posY, pos.posZ)?Utils.getFluid(worldObj.getBlock(pos.posX, pos.posY, pos.posZ)): null;
	}

	/** Splits a fluid among the outputs, by how much each could take */
	private int output(FluidStack fluid, boolean doFill)
	{
		int left = fluid.amount, sum = 0;
		Map<ForgeDirection, Integer> accepted = new LinkedHashMap<ForgeDirection, Integer>();
		for(ForgeDirection side : ForgeDirection.VALID_DIRECTIONS)
		{
			IFluidHandler handler = sideConfig[side.ordinal()]==OUTPUT?getHandler(side): null;
			int amount = handler==null || !handler.canFill(side.getOpposite(), fluid.getFluid())?0: handler.fill(side.getOpposite(), prepare(fluid, left, handler, false), false);
			if(amount>0)
			{
				accepted.put(side, amount);
				sum += amount;
			}
		}
		int filled = 0, i = 0;
		for(Map.Entry<ForgeDirection, Integer> entry : accepted.entrySet())
		{
			ForgeDirection side = entry.getKey();
			int amount = ++i==accepted.size()?left: (int)(fluid.amount*(entry.getValue()/(float)sum));
			IFluidHandler handler = getHandler(side);
			int taken = handler==null?0: handler.fill(side.getOpposite(), prepare(fluid, amount, handler, true), doFill);
			filled += taken;
			left -= taken;
			if(left<=0)
				break;
		}
		return filled;
	}
	/** Puts fluid for pipes under pressure if there is enough energy */
	private FluidStack prepare(FluidStack fluid, int amount, IFluidHandler target, boolean consume)
	{
		FluidStack moved = Utils.copyFluidStackWithAmount(fluid, amount, true);
		if(target instanceof TileEntityFluidPipe && canOutputPressurized(consume))
		{
			if(moved.tag==null)
				moved.tag = new NBTTagCompound();
			moved.tag.setBoolean(NBT_PRESSURIZED, true);
		}
		return moved;
	}
	@Override
	public boolean canOutputPressurized(boolean consumePower)
	{
		return usePower("pump_consumption_accelerate", consumePower);
	}

	@Override
	public int getSideConfig(int side)
	{
		return sideConfig[side];
	}
	@Override
	public boolean toggleSide(int side, EntityPlayer player)
	{
		TileEntityFluidPump pump = getPart(0);
		if(dummy==0 && side!=1)
		{
			if(!worldObj.isRemote)
			{
				sideConfig[side] = ISideConfig.next(sideConfig[side]);
				markDirty();
				sendUpdate();
				worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
			}
			return true;
		}
		if(!player.isSneaking() || pump==null)
			return false;
		if(!worldObj.isRemote)
		{
			pump.placeCobble = !pump.placeCobble;
			pump.markDirty();
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"pump.placeCobble."+pump.placeCobble));
		}
		return true;
	}
	@Override
	public boolean useScrewdriver(EntityPlayer player, int side)
	{
		TileEntityFluidPump pump = getPart(0);
		if(pump==null)
			return false;
		if(!worldObj.isRemote)
		{
			pump.redstoneInverted = !pump.redstoneInverted;
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"rsControl."+(pump.redstoneInverted?"invertedOn": "invertedOff")));
			pump.markDirty();
			pump.sendUpdate();
		}
		return true;
	}
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return false;
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return true;
	}
	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		return hammer && dummy==0 && Config.getBoolean("showTextOverlay")?ISideConfig.getOverlay(this, mop.sideHit, "connectFluid"): null;
	}
	@Override
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(dummy==0?box(0, 0, 0, 1, 1, 1): box(.1875, 0, .1875, .8125, 1, .8125));
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId+"["+(dummy==0?"multiblockslave=false,"+ISideConfig.getLook(this): "multiblockslave=true")+"]";
	}

	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return dummy!=0 && from==ForgeDirection.UP;
	}
	@Override
	public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		TileEntityFluidPump pump = worldObj.isRemote || !canConnectEnergy(from)?null: getPart(0);
		return pump==null?0: pump.energyStorage.receiveEnergy(amount, simulate);
	}
	@Override
	public int getEnergyStored(ForgeDirection from)
	{
		TileEntityFluidPump pump = getPart(0);
		return pump==null?0: pump.energyStorage.getEnergyStored();
	}
	@Override
	public int getMaxEnergyStored(ForgeDirection from)
	{
		return energyStorage.getMaxEnergyStored();
	}

	private boolean isSide(ForgeDirection side, int config)
	{
		return dummy==0 && side!=null && side!=ForgeDirection.UNKNOWN && sideConfig[side.ordinal()]==config;
	}
	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
	{
		if(resource==null || !isSide(from, INPUT))
			return 0;
		int filled = tank.fill(Utils.copyFluidStackWithAmount(resource, resource.amount, true), doFill);
		if(doFill && filled>0)
			markDirty();
		return filled;
	}
	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
	{
		return resource==null || !resource.isFluidEqual(tank.getFluid())?null: drain(from, resource.amount, doDrain);
	}
	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
	{
		if(!isSide(from, OUTPUT))
			return null;
		FluidStack drained = tank.drain(maxDrain, doDrain);
		if(doDrain && drained!=null)
			markDirty();
		return drained;
	}
	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid)
	{
		return isSide(from, INPUT);
	}
	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid)
	{
		return isSide(from, OUTPUT);
	}
	/** Pipes connect to all sides, also to closed ones */
	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from)
	{
		return dummy==0?new FluidTankInfo[]{tank.getInfo()}: new FluidTankInfo[0];
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		int[] sides = nbt.getIntArray("sideConfig");
		if(sides.length==6)
			System.arraycopy(sides, 0, sideConfig, 0, 6);
		if(nbt.hasKey("placeCobble"))
			placeCobble = nbt.getBoolean("placeCobble");
		MachineFluids.load(tank, nbt.getCompoundTag("tank"));
		energyStorage.readFromNBT(nbt);
		redstoneInverted = nbt.getBoolean("redstoneInverted");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setIntArray("sideConfig", sideConfig.clone());
		nbt.setBoolean("placeCobble", placeCobble);
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		energyStorage.writeToNBT(nbt);
		nbt.setBoolean("redstoneInverted", redstoneInverted);
	}
}
