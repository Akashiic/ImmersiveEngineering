package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.List;
import java.util.Locale;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.redstone.RedstoneNetworkHandler;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;

/** Sends a pulse again and again */
public class TileEntityRedstoneTimer extends TileEntityConnectorRedstone
{
	public static final int TIMER_MIN = 8;
	public static final int TIMER_MAX = 200;

	public int timerSetting = 80;
	private int currentTimer = 0;
	public boolean requireControlSignal = false;
	private boolean hasControlSignal = false;
	public int controlChannel = 0;

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
			return;
		if(currentTimer>0 && output>0)
			setOutput(0);
		if(++currentTimer>=timerSetting)
		{
			setOutput(isRunning()?15: 0);
			resetTimer();
		}
		super.updateEntity();
	}
	@Override
	public void onChange(ConnectionPoint point, RedstoneNetworkHandler handler)
	{
		if(worldObj.isRemote)
			return;
		boolean hadSignal = hasControlSignal;
		hasControlSignal = handler.getValue(controlChannel)>0;
		if(hasControlSignal && !hadSignal)
			resetTimer();
	}
	private boolean isRunning()
	{
		return !requireControlSignal || hasControlSignal;
	}
	private void resetTimer()
	{
		if(isRunning())
			currentTimer = 0;
	}
	private void setOutput(int value)
	{
		if(output!=value)
		{
			output = value;
			rsDirty = true;
		}
	}
	@Override
	public void updateInput(byte[] signals, ConnectionPoint point)
	{
		signals[channel] = (byte)output;
		rsDirty = false;
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(message.hasKey("timerSetting"))
			timerSetting = MathHelper.clamp_int(message.getInteger("timerSetting"), TIMER_MIN, TIMER_MAX);
		if(message.hasKey("controlChannel"))
			controlChannel = message.getInteger("controlChannel")&15;
		if(message.hasKey("requireControlSignal"))
			requireControlSignal = message.getBoolean("requireControlSignal");
		resetTimer();
		super.receiveMessageFromClient(message);
	}
	@Override
	protected boolean isRSInput()
	{
		return false;
	}
	@Override
	protected boolean isRSOutput()
	{
		return false;
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return false;
	}
	@Override
	public int[][] overrideVoltmeterRead()
	{
		return new int[0][];
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		double radius = type.getRenderDiameter()/2;
		int facing = getFacing();
		if(facing==0)
			return WireUtils.vec(.5, .375-radius, .1875-radius);
		if(facing==1)
			return WireUtils.vec(.5, .625-radius, .8125-radius);
		Vec3 offset = getOffset(radius-.125);
		offset.yCoord = .1875-radius;
		return offset;
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		int facing = getFacing();
		boxes.add(facing<2?box(.25, facing==0?0: .5, 0, .75, facing==0?.5: 1, 1): turn(box(.25, 0, 0, .75, 1, .5), facing));
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]+"]";
	}
	@Override
	protected String[] describe()
	{
		return new String[]{formatTime(timerSetting), RedstoneChannels.describe("_output", channel)};
	}
	public static String formatTime(int ticks)
	{
		if(ticks<20)
			return StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.ticks", ticks);
		return StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.seconds", String.format(Locale.ENGLISH, "%.2f", ticks/20.));
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		timerSetting = MathHelper.clamp_int(nbt.getInteger("timerSetting"), TIMER_MIN, TIMER_MAX);
		currentTimer = nbt.getInteger("currentTimer");
		requireControlSignal = nbt.getBoolean("requireControlSignal");
		hasControlSignal = nbt.getBoolean("hasControlSignal");
		controlChannel = nbt.getInteger("controlChannel")&15;
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setInteger("timerSetting", timerSetting);
		nbt.setInteger("currentTimer", currentTimer);
		nbt.setBoolean("requireControlSignal", requireControlSignal);
		nbt.setBoolean("hasControlSignal", hasControlSignal);
		nbt.setInteger("controlChannel", controlChannel);
	}
}
