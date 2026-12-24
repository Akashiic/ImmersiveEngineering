package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import java.util.ArrayList;
import java.util.List;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.util.Lib;

/** Pulls the items in front of it to itself */
public class TileEntityElectromagnet extends TileEntityDevice implements IEnergyReceiver
{
	private static final int CONSUMPTION = 32;
	private static final int RADIUS = 6;

	public final EnergyStorage energyStorage = new EnergyStorage(32000);
	public boolean redstoneInverted = false;

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote || isPowered()!=redstoneInverted || energyStorage.extractEnergy(CONSUMPTION, false)<CONSUMPTION)
			return;
		ForgeDirection dir = getDirection();
		Vec3 source = Vec3.createVectorHelper(xCoord+dir.offsetX+.5, yCoord+dir.offsetY+.75, zCoord+dir.offsetZ+.5);
		//From the middle of this block to that of the last one in front of it
		double[] min = {xCoord+.5, yCoord+.5, zCoord+.5}, max = min.clone();
		int[] offset = {dir.offsetX, dir.offsetY, dir.offsetZ};
		for(int i=0; i<3; i++)
		{
			min[i] -= offset[i]==1?0: RADIUS;
			max[i] += offset[i]==-1?0: RADIUS;
		}
		AxisAlignedBB area = AxisAlignedBB.getBoundingBox(min[0], min[1], min[2], max[0], max[1], max[2]);
		for(EntityItem item : attract(worldObj, area, .75, source, Vec3.createVectorHelper(0, 0, 0), xCoord+", "+yCoord+", "+zCoord))
			if(getDistance(source, item).lengthVector()<=1)
				item.getEntityData().setInteger(Lib.MAGNET_TIME_NBT, item.ticksExisted);
	}

	/** @return the way from an item to a place */
	private static Vec3 getDistance(Vec3 place, EntityItem item)
	{
		return Vec3.createVectorHelper(place.xCoord-item.posX, place.yCoord-item.boundingBox.minY, place.zCoord-item.posZ);
	}
	private static boolean isFree(EntityItem item, String name)
	{
		if(!item.isEntityAlive() || item.delayBeforeCanPickup>0)
			return false;
		NBTTagCompound data = item.getEntityData();
		int last = data.getInteger(Lib.MAGNET_TIME_NBT);
		if(last>0 && item.ticksExisted-last<40)
			return false;
		String source = data.getString(Lib.MAGNET_SOURCE_NBT);
		return (source.isEmpty() || source.equals(name)) && !data.hasKey(Lib.MAGNET_PREVENT_NBT);
	}
	/**
	 * Pulls items to a place.
	 * @param minDistance how close they may come
	 * @param sourceMotion the motion of the magnet itself
	 * @param name what tells this magnet from the others, because an item only follows the first
	 * @return all items that follow this magnet
	 */
	@SuppressWarnings("unchecked")
	public static List<EntityItem> attract(World world, AxisAlignedBB area, double minDistance, Vec3 source, Vec3 sourceMotion, String name)
	{
		List<EntityItem> items = new ArrayList<EntityItem>();
		for(EntityItem item : (List<EntityItem>)world.getEntitiesWithinAABB(EntityItem.class, area))
		{
			if(!isFree(item, name))
				continue;
			items.add(item);
			Vec3 distance = getDistance(source, item);
			if(distance.lengthVector()<=minDistance)
				continue;
			if(!item.getEntityData().hasKey(Lib.MAGNET_SOURCE_NBT))
			{
				world.playSoundAtEntity(item, "immersiveengineering:electromagnet", (float)(.125+world.rand.nextDouble()*.25), 1);
				item.getEntityData().setString(Lib.MAGNET_SOURCE_NBT, name);
			}
			item.motionX = (Math.min(distance.xCoord, 1)-sourceMotion.xCoord)*.2;
			item.motionY = (Math.min(distance.yCoord, 1)-sourceMotion.yCoord)*.2;
			item.motionZ = (Math.min(distance.zCoord, 1)-sourceMotion.zCoord)*.2;
			//Tells the players
			item.isAirBorne = true;
		}
		return items;
	}

	@Override
	public boolean useScrewdriver(EntityPlayer player, int side)
	{
		if(player.isSneaking() && !worldObj.isRemote)
		{
			redstoneInverted = !redstoneInverted;
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"rsControl."+(redstoneInverted?"invertedOn": "invertedOff")));
			markDirty();
			sendUpdate();
		}
		return true;
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return true;
	}

	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return from.ordinal()!=getFacing();
	}
	@Override
	public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		return worldObj.isRemote || !canConnectEnergy(from)?0: energyStorage.receiveEnergy(amount, simulate);
	}
	@Override
	public int getEnergyStored(ForgeDirection from)
	{
		return energyStorage.getEnergyStored();
	}
	@Override
	public int getMaxEnergyStored(ForgeDirection from)
	{
		return energyStorage.getMaxEnergyStored();
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		redstoneInverted = nbt.getBoolean("redstoneInverted");
		energyStorage.readFromNBT(nbt);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setBoolean("redstoneInverted", redstoneInverted);
		energyStorage.writeToNBT(nbt);
	}
}
