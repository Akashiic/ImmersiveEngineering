package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.tool.IElectricEquipment;
import blusunrize.immersiveengineering.api.tool.IElectricEquipment.ElectricSource;
import blusunrize.immersiveengineering.api.tool.ITeslaEntity;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import blusunrize.immersiveengineering.common.util.IEPotions;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.network.MessageTileUpdate;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Shocks one creature after the other as long as it has a signal and energy */
public class TileEntityTeslaCoil extends TileEntityDevice implements IEnergyReceiver
{
	private static final ElectricSource FIELD = new ElectricSource(-1);

	public final EnergyStorage energyStorage = new EnergyStorage(48000);
	public boolean redstoneInverted = false;
	public boolean lowPower = false;
	/** On the client */
	public final List<Lightning> lightnings = new ArrayList<Lightning>();

	private int getConsumption(String key)
	{
		return Config.getInt(key)/(lowPower?2: 1);
	}
	/** @return the part that holds everything, or null if it is gone */
	public TileEntityTeslaCoil getMain()
	{
		return getPart(0);
	}
	public boolean canRun()
	{
		return isPowered()!=redstoneInverted && energyStorage.getEnergyStored()>=getConsumption("teslacoil_consumption");
	}

	@Override
	public void updateEntity()
	{
		if(dummy!=0)
			return;
		if(worldObj.isRemote)
		{
			for(Iterator<Lightning> it = lightnings.iterator(); it.hasNext();)
				if(it.next().tick())
					it.remove();
			return;
		}
		int offset = xCoord^zCoord;
		long time = worldObj.getTotalWorldTime();
		if(time%32!=(offset&31) || !canRun())
			return;
		energyStorage.extractEnergy(getConsumption("teslacoil_consumption"), false);
		shock(time%128==(offset&127));
		markDirty();
	}
	@SuppressWarnings("unchecked")
	private void shock(boolean showFreely)
	{
		double radius = lowPower?3: 6;
		AxisAlignedBB area = AxisAlignedBB.getBoundingBox(xCoord+.5-radius, yCoord+.5-radius, zCoord+.5-radius, xCoord+.5+radius, yCoord+.5+radius, zCoord+.5+radius);
		List<Entity> all = worldObj.getEntitiesWithinAABB(Entity.class, area.expand(radius/2, radius/2, radius/2));
		List<EntityLivingBase> targets = new ArrayList<EntityLivingBase>();
		for(Entity entity : all)
			if(entity instanceof EntityLivingBase && area.intersectsWith(entity.boundingBox))
				targets.add((EntityLivingBase)entity);
		EntityLivingBase target = targets.isEmpty()?null: targets.get(worldObj.rand.nextInt(targets.size()));
		int consumption = getConsumption("teslacoil_consumption_active");
		if(target!=null && energyStorage.extractEnergy(consumption, true)==consumption)
		{
			energyStorage.extractEnergy(consumption, false);
			target.addPotionEffect(new PotionEffect(IEPotions.stunned.id, 128));
			IEDamageSources.causeTeslaDamage((float)Config.getDouble("teslacoil_damage"), lowPower).apply(target);
			NBTTagCompound message = new NBTTagCompound();
			message.setInteger("target", target.getEntityId());
			MessageTileUpdate.send(this, message);
		}
		for(Entity entity : all)
			if(entity!=target)
			{
				if(entity instanceof ITeslaEntity)
					((ITeslaEntity)entity).onHit(this, lowPower);
				else if(entity instanceof EntityLivingBase)
					IElectricEquipment.applyToEntity((EntityLivingBase)entity, null, FIELD);
			}
		if(targets.isEmpty() && showFreely)
			strikeBlock();
	}
	/** Looks for a block beside the coil that a lightning could go to */
	private void strikeBlock()
	{
		double[] offset = new double[3];
		int axis = getAxis();
		for(int i=0; i<3; i++)
			if(i!=axis)
			{
				double distance = (worldObj.rand.nextDouble()-.5)*(lowPower?4: 8);
				offset[i] = distance+(distance<0?-2: 2);
			}
		int[] pos = {xCoord+(int)offset[0], yCoord+(int)offset[1], zCoord+(int)offset[2]};
		double end = getEnd(pos, getFacing());
		boolean along = worldObj.rand.nextBoolean();
		for(int i=0; i<2 && Double.isNaN(end); i++, along = !along)
		{
			int side = along?getFacing(): getFacing()^1;
			for(int distance=0; distance<=6 && Double.isNaN(end); distance++)
			{
				int[] next = pos.clone();
				next[axis] += (side&1)==1?distance: -distance;
				end = getEnd(next, side);
			}
		}
		if(Double.isNaN(end))
			return;
		offset[axis] = end;
		NBTTagCompound message = new NBTTagCompound();
		message.setDouble("x", offset[0]);
		message.setDouble("y", offset[1]);
		message.setDouble("z", offset[2]);
		MessageTileUpdate.send(this, message);
	}
	/** @return how far a side of a block is away along the coil, or NaN if there is none */
	private double getEnd(int[] pos, int side)
	{
		Block block = worldObj.getBlock(pos[0], pos[1], pos[2]);
		if(block.isAir(worldObj, pos[0], pos[1], pos[2]))
			return Double.NaN;
		block.setBlockBoundsBasedOnState(worldObj, pos[0], pos[1], pos[2]);
		double[] bounds = {block.getBlockBoundsMinY(), block.getBlockBoundsMaxY(), block.getBlockBoundsMinZ(), block.getBlockBoundsMaxZ(), block.getBlockBoundsMinX(), block.getBlockBoundsMaxX()};
		int axis = getAxis();
		return pos[axis]-(axis==0?xCoord: axis==1?yCoord: zCoord)+bounds[side];
	}
	/** @return 0 for x, 1 for y, 2 for z */
	private int getAxis()
	{
		return getFacing()<2?1: getFacing()<4?2: 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void receiveMessageFromServer(NBTTagCompound message)
	{
		Entity target = message.hasKey("target")?worldObj.getEntityByID(message.getInteger("target")): null;
		if(message.hasKey("target") && !(target instanceof EntityLivingBase))
			return;
		double[] offset;
		if(target!=null)
			offset = new double[]{target.posX-xCoord, target.boundingBox.minY-yCoord, target.posZ-zCoord};
		else
			offset = new double[]{message.getDouble("x"), message.getDouble("y"), message.getDouble("z")};
		//It starts at the ring, at the side that is next to the target
		double[] start = {xCoord+.5, yCoord+.5, zCoord+.5};
		int axis = getAxis(), first = axis==1?2: axis==2?1: 1, second = axis==0?2: 0;
		int along = Math.abs(offset[first])>Math.abs(offset[second])?first: second;
		start[axis] += (1+worldObj.rand.nextDouble()*.25)*((getFacing()&1)==1?1: -1);
		start[along] += offset[along]<0?-.375: .375;
		start[along==first?second: first] += (worldObj.rand.nextDouble()-.5)*.75;
		Vec3 from = Vec3.createVectorHelper(start[0], start[1], start[2]);
		lightnings.add(target!=null?new Lightning(from, (EntityLivingBase)target): new Lightning(from, Vec3.createVectorHelper(xCoord+offset[0], yCoord+offset[1], zCoord+offset[2])));
		worldObj.playSound(start[0], start[1], start[2], "immersiveengineering:tesla", 2.5f, .5f+worldObj.rand.nextFloat(), true);
	}

	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return false;
	}
	@Override
	public boolean useScrewdriver(EntityPlayer player, int side)
	{
		TileEntityTeslaCoil coil = getPart(0);
		if(coil==null)
			return false;
		if(!worldObj.isRemote)
			coil.configure(player);
		return true;
	}
	private void configure(EntityPlayer player)
	{
		if(!player.isSneaking())
		{
			redstoneInverted = !redstoneInverted;
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"rsControl."+(redstoneInverted?"invertedOn": "invertedOff")));
		}
		else if(canRun())
		{
			player.attackEntityFrom(IEDamageSources.causeTeslaPrimaryDamage(), Float.MAX_VALUE);
			return;
		}
		else
		{
			lowPower = !lowPower;
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"tesla."+(lowPower?"lowPower": "highPower")));
		}
		markDirty();
		sendUpdate();
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return dummy==0;
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		if(dummy==0)
		{
			boxes.add(box(0, 0, 0, 1, 1, 1));
			return;
		}
		double[] box = {.125, .125, .125, .875, .875, .875};
		int axis = getAxis();
		if((getFacing()&1)==1)
			box[axis] = 0;
		else
			box[axis+3] = 1;
		boxes.add(box(box[0], box[1], box[2], box[3], box[4], box[5]));
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]+"]@0,0,"+-dummy;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox()
	{
		return AxisAlignedBB.getBoundingBox(xCoord-8, yCoord-8, zCoord-8, xCoord+8, yCoord+8, zCoord+8);
	}

	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return dummy==0;
	}
	@Override
	public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		return worldObj.isRemote || !canConnectEnergy(from)?0: energyStorage.receiveEnergy(amount, simulate);
	}
	@Override
	public int getEnergyStored(ForgeDirection from)
	{
		TileEntityTeslaCoil coil = getPart(0);
		return coil==null?0: coil.energyStorage.getEnergyStored();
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
		lowPower = nbt.getBoolean("lowPower");
		energyStorage.readFromNBT(nbt);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setBoolean("redstoneInverted", redstoneInverted);
		nbt.setBoolean("lowPower", lowPower);
		energyStorage.writeToNBT(nbt);
	}

	/** A line that jumps around for a second */
	public static class Lightning
	{
		private static final int POINTS = 12;

		public final Vec3 start;
		private final EntityLivingBase target;
		private final Vec3 place;
		private Vec3 lastEnd;
		private int life = 20;
		private int untilJump = 4;
		private final List<Vec3> points = new ArrayList<Vec3>();

		private Lightning(Vec3 start, EntityLivingBase target)
		{
			this.start = start;
			this.target = target;
			this.place = null;
		}
		private Lightning(Vec3 start, Vec3 place)
		{
			this.start = start;
			this.target = null;
			this.place = place;
		}
		private boolean tick()
		{
			untilJump--;
			return --life<=0;
		}
		public Vec3 getEnd()
		{
			return target==null?place: Vec3.createVectorHelper(target.posX, target.boundingBox.minY, target.posZ);
		}
		/** @return the points between the start and the end */
		public List<Vec3> getPoints(Random rand)
		{
			Vec3 end = getEnd();
			if(points.isEmpty() || untilJump==0 || lastEnd!=null && lastEnd.distanceTo(end)>1)
				jump(end, rand);
			lastEnd = end;
			return points;
		}
		private void jump(Vec3 end, Random rand)
		{
			points.clear();
			double distX = end.xCoord-start.xCoord, distY = end.yCoord-start.yCoord, distZ = end.zCoord-start.zCoord;
			for(int i=0; i<POINTS; i++)
			{
				double x = distX/POINTS*i, y = distY/POINTS*i, z = distZ/POINTS*i;
				double fromMiddle = (i-POINTS/2d)/(POINTS/2d);
				double size = 1-.75*Math.abs(fromMiddle);
				double offX = (rand.nextDouble()-.5)*size, offY = (rand.nextDouble()-.5)*size, offZ = (rand.nextDouble()-.5)*size;
				if(fromMiddle<0)
				{
					//Up and away from the coil at first
					offY += .75*size*(.75+fromMiddle);
					offX = x<0?-Math.abs(offX): Math.abs(offX);
					offZ = z<0?-Math.abs(offZ): Math.abs(offZ);
				}
				else
				{
					//Then to the end from above or below
					offY = Math.min(distY-y+(1-fromMiddle)*-Math.signum(distY), offY);
					offX = Math.abs(offX)*(distX-x);
					offZ = Math.abs(offZ)*(distZ-z);
				}
				points.add(start.addVector(x+offX, y+offY, z+offZ));
			}
			untilJump = 2+rand.nextInt(5);
		}
	}
}
