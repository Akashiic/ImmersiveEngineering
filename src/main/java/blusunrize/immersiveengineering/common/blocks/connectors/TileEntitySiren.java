package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.redstone.IRedstoneConnector;
import blusunrize.immersiveengineering.api.wires.redstone.RedstoneNetworkHandler;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;
import blusunrize.immersiveengineering.common.util.Utils;

/** Warns everyone around while its channel has a signal */
public class TileEntitySiren extends TileEntityWired implements IRedstoneConnector, IBlockOverlayText
{
	private static final double RADIUS = 48;
	public static final String[] SOUNDS = {"siren", "klaxon", "buzzer"};

	public int channel = 0;
	/** The number of one of {@link #SOUNDS} */
	public int sound = 0;
	private boolean sounding = false;
	private int activeTicks = 0;

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
			return;
		if(!sounding)
		{
			activeTicks = 0;
			return;
		}
		if(activeTicks%160==0)
			worldObj.playSoundEffect(xCoord+.5, yCoord+.5, zCoord+.5, "immersiveengineering:"+SOUNDS[sound], 4, 1);
		if(activeTicks%80==0)
			alarmVillagers();
		activeTicks++;
	}
	/** Without bells, villagers run into their houses like they do at night */
	private void alarmVillagers()
	{
		AxisAlignedBB area = AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord+1, yCoord+1, zCoord+1).expand(RADIUS, RADIUS, RADIUS);
		for(Object entity : worldObj.getEntitiesWithinAABB(EntityVillager.class, area))
			SirenAlarm.start((EntityVillager)entity);
	}
	@Override
	public void onChange(ConnectionPoint point, RedstoneNetworkHandler handler)
	{
		if(worldObj.isRemote)
			return;
		boolean sounds = handler.getValue(channel)>0;
		if(sounds!=sounding)
		{
			sounding = sounds;
			markDirty();
		}
	}
	@Override
	public void updateInput(byte[] signals, ConnectionPoint point)
	{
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
		if(message.hasKey("channel"))
			channel = message.getInteger("channel")&15;
		if(message.hasKey("sound"))
			sound = MathHelper.clamp_int(message.getInteger("sound"), 0, SOUNDS.length-1);
		if(worldObj.isRemote)
			return;
		markDirty();
		sendUpdate();
		RedstoneNetworkHandler handler = getLocalNet(0).getHandler(RedstoneNetworkHandler.ID, RedstoneNetworkHandler.class);
		if(handler!=null)
			onChange(getPoint(0), handler);
	}

	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return WireType.REDSTONE_CATEGORY.equals(cableType.getCategory());
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		return WireUtils.vec(.5, .875, .5);
	}
	@Override
	public Collection<ResourceLocation> getRequestedHandlers()
	{
		return Collections.singleton(RedstoneNetworkHandler.ID);
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		int facing = getFacing();
		int turned = facing<2?2: facing;
		boxes.add(turn(box(0, .25, .25, 1, .75, .75), turned));
		boxes.add(turn(box(.25, .25, .25, .75, .75, 1), turned));
		boxes.add(box(.3125, .75, .3125, .6875, 1, .6875));
		if(facing<2)
		{
			boxes.add(box(.3125, 0, .3125, .6875, .25, .6875));
			boxes.add(box(.25, .25, 0, .75, .75, .25));
		}
		else
			boxes.add(turn(box(.3125, .1875, 0, .6875, .6875, .25), turned));
	}
	@Override
	public String getLook(String canonId)
	{
		return super.getLook(canonId)+"{main,"+(getFacing()<2?"base,extra_horn": "wallmount")+"}";
	}
	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		if(!Utils.isScrewdriver(player.getCurrentEquippedItem()))
			return null;
		return new String[]{StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.redstoneChannel", RedstoneChannels.getName(channel))};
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
		channel = nbt.getInteger("channel")&15;
		sound = MathHelper.clamp_int(nbt.getInteger("sound"), 0, SOUNDS.length-1);
		sounding = nbt.getBoolean("sounding");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setInteger("channel", channel);
		nbt.setInteger("sound", sound);
		nbt.setBoolean("sounding", sounding);
	}
}
