package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.redstone.IRedstoneConnector;
import blusunrize.immersiveengineering.api.wires.redstone.RedstoneNetworkHandler;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Orientation;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

/** Plugs the channels of the net at its left into those of the one at its right */
public class TileEntityRedstoneSwitchboard extends TileEntityWired implements IRedstoneConnector, IBlockOverlayText
{
	private static final int RIGHT = 0;
	private static final int LEFT = 1;

	public final List<Setting> settings = new ArrayList<Setting>();
	private final byte[] output = new byte[RedstoneNetworkHandler.CHANNELS];
	private boolean rsDirty = false;

	public void addSetting(Setting setting)
	{
		settings.removeIf(old -> old.input==setting.input || old.output==setting.output);
		settings.add(setting);
		onSettingsChanged();
	}
	public void removeSetting(int output)
	{
		settings.removeIf(old -> old.output==output);
		onSettingsChanged();
	}
	private void onSettingsChanged()
	{
		if(worldObj.isRemote)
			return;
		markDirty();
		sendUpdate();
		readLeft(getHandler(LEFT));
	}
	private RedstoneNetworkHandler getHandler(int index)
	{
		return getLocalNet(index).getHandler(RedstoneNetworkHandler.ID, RedstoneNetworkHandler.class);
	}
	private void readLeft(RedstoneNetworkHandler handler)
	{
		Arrays.fill(output, (byte)0);
		if(handler!=null)
			for(Setting setting : settings)
				output[setting.output] = (byte)(setting.invert?15-handler.getValue(setting.input): handler.getValue(setting.input));
		rsDirty = true;
	}
	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote || !rsDirty)
			return;
		RedstoneNetworkHandler handler = getHandler(RIGHT);
		if(handler!=null)
			handler.updateValues();
	}
	@Override
	public void onChange(ConnectionPoint point, RedstoneNetworkHandler handler)
	{
		if(point.index==LEFT)
			readLeft(handler);
	}
	@Override
	public void updateInput(byte[] signals, ConnectionPoint point)
	{
		if(point.index!=RIGHT)
			return;
		RedstoneNetworkHandler.addMax(output, signals);
		rsDirty = false;
	}

	@Override
	public boolean useScrewdriver(EntityPlayer player, int side)
	{
		if(worldObj.isRemote)
			ImmersiveEngineering.proxy.openTileScreen(this);
		return true;
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(message.hasKey("remove"))
			removeSetting(message.getInteger("remove"));
		else
			addSetting(new Setting(message));
	}

	@Override
	public Collection<ConnectionPoint> getConnectionPoints()
	{
		return Arrays.asList(getPoint(RIGHT), getPoint(LEFT));
	}
	/** @param x and z where in the block */
	private boolean isLeft(double x, double z)
	{
		int facing = getFacing();
		return (facing>=4?z: 1-x)<.5==((facing&1)==1);
	}
	@Override
	public ConnectionPoint getTargetedPoint(TargetingInfo target, ChunkCoordinates offset)
	{
		boolean leftFree = isFree(LEFT);
		if(leftFree!=isFree(RIGHT))
			return getPoint(leftFree?LEFT: RIGHT);
		return getPoint(isLeft(target.hitX, target.hitZ)?LEFT: RIGHT);
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		double radius = type.getRenderDiameter()/2;
		return Orientation.of(getFacing(), false).toWorld(here.index==RIGHT?.6875-radius: .3125+radius, .875-radius, .1875);
	}
	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return WireType.REDSTONE_CATEGORY.equals(cableType.getCategory());
	}
	@Override
	public Collection<ResourceLocation> getRequestedHandlers()
	{
		return Collections.singleton(RedstoneNetworkHandler.ID);
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(turn(box(.125, 0, 0, .875, .75, .375), getFacing()));
		boxes.add(turn(box(.1875, .75, .0625, .4375, 1, .3125), getFacing()));
		boxes.add(turn(box(.5625, .75, .0625, .8125, 1, .3125), getFacing()));
	}
	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		if(!Utils.isScrewdriver(player.getCurrentEquippedItem()) || mop.hitVec.yCoord-yCoord<=.75)
			return null;
		return new String[]{StatCollector.translateToLocal(Lib.CANON_DESC+"info.blockSide.io."+(isLeft(mop.hitVec.xCoord-xCoord, mop.hitVec.zCoord-zCoord)?"input": "output"))};
	}
	@Override
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		NBTTagList list = nbt.getTagList("settings", 10);
		settings.clear();
		for(int i=0; i<list.tagCount(); i++)
			settings.add(new Setting(list.getCompoundTagAt(i)));
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		NBTTagList list = new NBTTagList();
		for(Setting setting : settings)
			list.appendTag(setting.writeToNBT());
		nbt.setTag("settings", list);
	}

	public static class Setting
	{
		public final int input;
		public final boolean invert;
		public final int output;

		public Setting(int input, boolean invert, int output)
		{
			this.input = input&15;
			this.invert = invert;
			this.output = output&15;
		}
		private Setting(NBTTagCompound nbt)
		{
			this(nbt.getInteger("input"), nbt.getBoolean("invert"), nbt.getInteger("output"));
		}
		public NBTTagCompound writeToNBT()
		{
			NBTTagCompound nbt = new NBTTagCompound();
			nbt.setInteger("input", input);
			nbt.setBoolean("invert", invert);
			nbt.setInteger("output", output);
			return nbt;
		}
	}
}
