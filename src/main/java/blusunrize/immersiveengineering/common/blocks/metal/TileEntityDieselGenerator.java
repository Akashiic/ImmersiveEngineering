package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import cofh.api.energy.IEnergyReceiver;
import cofh.api.energy.IEnergyStorage;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FluidPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;

public class TileEntityDieselGenerator extends TileEntityMachine
{
	private static final int FADE_TICKS = 80;
	private static final float FAN_SPEED = 18;
	private static final Cell REDSTONE = new Cell(2, 1, 2);
	private static final Cell RIGHT_INPUT = new Cell(0, 0, 4);
	private static final Cell LEFT_INPUT = new Cell(2, 0, 4);
	/** Shows wires and cables where to connect, but takes no energy */
	private static final IEnergyStorage ENERGY_OUTPUT = new AveragingEnergyStorage(0);

	public final FluidTank tank = new FluidTank(24000);
	private final FluidPort fluidInput = new FluidPort(true, true, tank);
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	public boolean active;
	private int consumeTick;

	@SideOnly(Side.CLIENT)
	public float fanRotation;
	@SideOnly(Side.CLIENT)
	public float fanStep;
	@SideOnly(Side.CLIENT)
	private int fanFadeIn;
	@SideOnly(Side.CLIENT)
	private int fanFadeOut;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.DIESEL_GENERATOR;
	}

	@Override
	protected void tickServer()
	{
		boolean wasActive = active;
		if(!redstone.isEnabled()||tank.getFluidAmount()<=0||!work())
			active = false;
		if(active!=wasActive)
			sync();
	}
	/** @return false if there is no fuel or nothing that takes the energy */
	private boolean work()
	{
		int burnTime = DieselHandler.getBurnTime(tank.getFluid().getFluid());
		if(burnTime<=0)
			return false;
		ForgeDirection below = ForgeDirection.getOrientation(getOrientation().toWorld(Face.DOWN));
		List<IEnergyReceiver> receivers = new ArrayList<IEnergyReceiver>();
		for(int x=0; x<3; x++)
		{
			TileEntity tile = getTile(new Cell(x, 2, 4));
			if(tile instanceof IEnergyReceiver&&((IEnergyReceiver)tile).canConnectEnergy(below))
				receivers.add((IEnergyReceiver)tile);
		}
		int output = Config.getInt("dieselGen_output");
		if(receivers.isEmpty()||distribute(receivers, below, output, true)>=output)
			return false;
		consumeTick--;
		if(consumeTick<=0)
		{
			//Ten times the amount every ten ticks, to use up tenths of millibuckets
			int needed = 10*1000/burnTime;
			FluidStack drained = tank.drain(needed, true);
			active = drained!=null&&drained.amount>0;
			if(active)
				consumeTick = (int)(10*(drained.amount/(float)needed));
			markDirty();
		}
		distribute(receivers, below, output, false);
		return true;
	}
	/** Gives those that take little what they can take, and shares the rest between the others */
	private static int distribute(List<IEnergyReceiver> receivers, ForgeDirection side, int amount, boolean simulate)
	{
		int total = amount;
		receivers.sort(Comparator.comparingInt(receiver -> receiver.receiveEnergy(side, total, true)));
		int left = receivers.size();
		for(IEnergyReceiver receiver : receivers)
		{
			amount -= receiver.receiveEnergy(side, (int)Math.ceil(amount/(float)left), simulate);
			left--;
		}
		return amount;
	}

	@Override
	@SideOnly(Side.CLIENT)
	protected void tickClient()
	{
		if(active||fanFadeIn>0||fanFadeOut>0)
		{
			float step = active?FAN_SPEED: 0;
			if(fanFadeIn>0)
				step -= fanFadeIn--/(float)FADE_TICKS*FAN_SPEED;
			if(fanFadeOut>0)
				step += fanFadeOut--/(float)FADE_TICKS*FAN_SPEED;
			fanStep = step;
			fanRotation = (fanRotation+step)%360;
		}
		ImmersiveEngineering.proxy.handleMachineSound("dieselGenerator", this, active, .5f, 2.5, 1.5, 1.5);
		if(active&&isTurn(2))
		{
			Vec3 place = toWorld(2.1875, 3.25, 2.1875);
			ImmersiveEngineering.proxy.spawnChimneySmoke(worldObj, place.xCoord, place.yCoord, place.zCoord,
					(worldObj.rand.nextDouble()-.5)*.03125, .0625, (worldObj.rand.nextDouble()-.5)*.03125);
		}
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.y==1&&cell.z==4&&(side==null||side==Face.UP)?ENERGY_OUTPUT: null;
	}
	@Override
	protected FluidPort getFluidPort(Cell cell, Face side)
	{
		return cell.equals(RIGHT_INPUT)&&(side==null||side==Face.RIGHT)||cell.equals(LEFT_INPUT)&&(side==null||side==Face.LEFT)?fluidInput: null;
	}
	@Override
	protected MachineCheck<?>[] getChecks()
	{
		return MachineChecks.of(
				MachineChecks.active(() -> active),
				MachineChecks.tank(MachineInterfaceHandler.FLUID_INPUT, tank));
	}
	@Override
	protected RedstoneControl getRedstoneControl()
	{
		return redstone;
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setInteger("consumeTick", consumeTick);
		nbt.setBoolean("active", active);
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		MachineFluids.load(tank, nbt.getCompoundTag("tank"));
		consumeTick = nbt.getInteger("consumeTick");
		active = nbt.getBoolean("active");
		redstone.load(nbt);
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		nbt.setBoolean("active", active);
	}
	@Override
	@SideOnly(Side.CLIENT)
	protected void readSync(NBTTagCompound nbt)
	{
		boolean wasActive = active;
		active = nbt.getBoolean("active");
		if(active&&!wasActive)
			fanFadeIn = FADE_TICKS;
		else if(!active&&wasActive)
			fanFadeOut = FADE_TICKS;
	}
}
