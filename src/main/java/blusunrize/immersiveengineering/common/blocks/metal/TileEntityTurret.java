package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityInventoryDevice;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.gui.ContainerTurret;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Shoots at everything near it that its owner wants to be shot */
public abstract class TileEntityTurret extends TileEntityInventoryDevice implements IEnergyReceiver
{
	private static final String CONFIG_NBT = "config";

	public final EnergyStorage energyStorage = new EnergyStorage(16000);
	private String owner = null;
	/** Names of creatures: the only targets, or those that are spared */
	public final List<String> names = new ArrayList<String>();
	public boolean whitelist = false;
	public boolean attackAnimals = false;
	public boolean attackPlayers = false;
	public boolean attackNeutrals = false;
	public boolean redstoneInverted = false;

	private int ticks = 0;
	protected EntityLivingBase target = null;
	/** The target before the world was loaded */
	private UUID savedTarget = null;
	/** The target that the server told about, or -1 */
	private int syncedTarget = -1;
	public float gunYaw;
	public float gunPitch;

	protected TileEntityTurret(int slots)
	{
		super(slots);
	}
	protected abstract double getRange();
	protected abstract boolean canShoot();
	/** How long it waits before the first shot */
	protected abstract int getChargeTicks();
	/** How long it waits after a shot, or 0 if it doesn't stop */
	protected abstract int getPauseTicks();
	protected abstract void shoot();

	@Override
	public void updateEntity()
	{
		if(dummy!=0)
			return;
		findSavedTarget();
		double range = getRange();
		if(target!=null)
		{
			Vec3 way = getWay(target);
			if(way.lengthVector()>range)
				target = null;
			else if(worldObj.isRemote)
				aim(way);
		}
		else if(worldObj.isRemote)
		{
			gunYaw *= .75;
			if(Math.abs(gunYaw)<10)
				gunYaw = 0;
			gunPitch *= .75;
			if(Math.abs(gunPitch)<10)
				gunPitch = 0;
		}
		if(!worldObj.isRemote)
			updateServer();
	}
	private void aim(Vec3 way)
	{
		float facing = new float[]{0, 0, 0, 180, 90, -90}[getFacing()];
		double yaw = Math.toDegrees(Math.atan2(way.xCoord, way.zCoord))-180;
		gunPitch = (float)Math.toDegrees(Math.atan2(Math.sqrt(way.xCoord*way.xCoord+way.zCoord*way.zCoord), way.yCoord))-90;
		//Slower out of the resting position
		gunYaw = (float)(gunYaw==0?yaw*.5: yaw)-facing;
	}
	@SuppressWarnings("unchecked")
	private void findSavedTarget()
	{
		if(worldObj.isRemote)
		{
			if(syncedTarget<0)
				return;
			Entity entity = worldObj.getEntityByID(syncedTarget);
			if(entity instanceof EntityLivingBase)
				target = (EntityLivingBase)entity;
			syncedTarget = -1;
		}
		else if(savedTarget!=null)
		{
			double range = getRange();
			AxisAlignedBB area = AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord+1, yCoord+1, zCoord+1).expand(range, range, range);
			for(EntityLivingBase entity : (List<EntityLivingBase>)worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area))
				if(entity.getUniqueID().equals(savedTarget) && isValidTarget(entity, true))
					target = entity;
			savedTarget = null;
		}
	}
	private void updateServer()
	{
		if(worldObj.getTotalWorldTime()%64==((xCoord^zCoord)&63))
			sendUpdate();
		int consumption = Config.getInt("turret_consumption");
		if(isPowered()==redstoneInverted)
			target = null;
		else if(energyStorage.extractEnergy(consumption, true)==consumption)
		{
			energyStorage.extractEnergy(consumption, false);
			if(target==null || !target.isEntityAlive() || worldObj.getEntityByID(target.getEntityId())==null || !isInSight(target))
			{
				target = findTarget();
				if(target!=null)
				{
					markDirty();
					sendUpdate();
				}
			}
			if(target==null || !canShoot())
			{
				ticks = 0;
				return;
			}
			ticks++;
			int charge = getChargeTicks(), pause = getPauseTicks();
			if(ticks==charge || ticks>charge && pause==0)
				shoot();
			else if(ticks==charge+pause)
				ticks = 0;
		}
	}
	protected int getTicks()
	{
		return ticks;
	}

	protected Vec3 getGunPosition()
	{
		return Vec3.createVectorHelper(xCoord+.5, yCoord+1.375, zCoord+.5);
	}
	private static Vec3 getAimedPoint(EntityLivingBase entity)
	{
		return Vec3.createVectorHelper(entity.posX, entity.boundingBox.minY+.5*entity.getEyeHeight(), entity.posZ);
	}
	/** @return the way from the gun to a target */
	protected Vec3 getWay(EntityLivingBase entity)
	{
		return Utils.getWay(getGunPosition(), getAimedPoint(entity));
	}
	/** @return whether a shot would hit neither a block nor someone else */
	@SuppressWarnings("unchecked")
	private boolean isInSight(EntityLivingBase entity)
	{
		Vec3 start = getGunPosition(), end = getAimedPoint(entity);
		HashSet<ChunkCoordinates> ignored = new HashSet<ChunkCoordinates>();
		ignored.add(new ChunkCoordinates(xCoord, yCoord+1, zCoord));
		if(Utils.rayTraceForFirst(start, end, worldObj, ignored)!=null)
			return false;
		AxisAlignedBB between = entity.boundingBox.func_111270_a(AxisAlignedBB.getBoundingBox(xCoord, yCoord+1, zCoord, xCoord+1, yCoord+2, zCoord+1));
		//The size of a bullet, and a bit more
		double space = .125/2+.4;
		for(EntityLivingBase other : (List<EntityLivingBase>)worldObj.getEntitiesWithinAABB(EntityLivingBase.class, between))
			if(!isValidTarget(other, false) && other.boundingBox.expand(space, space, space).calculateIntercept(start, end)!=null)
				return false;
		return true;
	}
	@SuppressWarnings("unchecked")
	private EntityLivingBase findTarget()
	{
		double range = getRange();
		AxisAlignedBB area = AxisAlignedBB.getBoundingBox(xCoord-range, yCoord, zCoord-range, xCoord+range, yCoord+3, zCoord+range);
		for(EntityLivingBase entity : (List<EntityLivingBase>)worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area))
			if(isValidTarget(entity, true))
				return entity;
		return null;
	}
	private boolean isValidTarget(EntityLivingBase entity, boolean checkSight)
	{
		if(entity==null || !entity.isEntityAlive() || entity.getHealth()<=0)
			return false;
		String type = EntityList.getEntityString(entity);
		boolean listed = isListed(entity.getCommandSenderName()) || type!=null && isListed(StatCollector.translateToLocal("entity."+type+".name"));
		if(whitelist!=listed)
			return false;
		if(entity instanceof EntityTameable)
		{
			EntityLivingBase tamer = ((EntityTameable)entity).getOwner();
			if(tamer!=null && whitelist!=isListed(tamer.getCommandSenderName()))
				return false;
		}
		boolean animal = entity instanceof EntityAnimal, player = entity instanceof EntityPlayer;
		if(animal?!attackAnimals: player?!attackPlayers: !(entity instanceof IMob) && !attackNeutrals)
			return false;
		if(target==null || getDistanceTo(entity)<getDistanceTo(target))
			return true;
		return !checkSight || isInSight(entity);
	}
	private double getDistanceTo(Entity entity)
	{
		return entity.getDistanceSq(xCoord+.5, yCoord+.5, zCoord+.5);
	}
	private boolean isListed(String name)
	{
		for(String listed : names)
			if(listed.equalsIgnoreCase(name))
				return true;
		return false;
	}

	private boolean isOwner(EntityPlayer player)
	{
		return player.capabilities.isCreativeMode || owner==null || owner.isEmpty() || owner.equalsIgnoreCase(player.getCommandSenderName());
	}
	@Override
	public boolean canBeBrokenBy(Entity entity)
	{
		TileEntityTurret turret = getPart(0);
		return turret==null || !(entity instanceof EntityPlayer) || turret.isOwner((EntityPlayer)entity);
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		TileEntityTurret turret = getPart(0);
		if(turret==null)
			return false;
		if(turret.isOwner(player))
			return openGui(player);
		if(!worldObj.isRemote)
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"notOwner", turret.owner));
		return true;
	}
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return false;
	}
	@Override
	public boolean useScrewdriver(EntityPlayer player, int side)
	{
		TileEntityTurret turret = getPart(0);
		if(turret==null)
			return false;
		if(player.isSneaking() && !worldObj.isRemote)
		{
			turret.redstoneInverted = !turret.redstoneInverted;
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"rsControl."+(turret.redstoneInverted?"invertedOn": "invertedOff")));
			turret.markDirty();
			turret.sendUpdate();
		}
		return true;
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return dummy==0;
	}

	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return isOwner(player.player)?new ContainerTurret(player, this): null;
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		energyStorage.writeToNBT(nbt);
		nbt.setTag(CONFIG_NBT, writeConfig());
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		energyStorage.readFromNBT(nbt);
		readConfig(nbt.getCompoundTag(CONFIG_NBT));
	}
	@Override
	public void receiveMessageFromClient(EntityPlayer player, NBTTagCompound message)
	{
		if(isOwner(player))
			super.receiveMessageFromClient(player, message);
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		String added = message.getString("add");
		if(message.hasKey("add") && added.length()<=30 && names.size()<256)
			names.add(added);
		int removed = message.hasKey("remove")?message.getInteger("remove"): -1;
		if(removed>=0 && removed<names.size())
			names.remove(removed);
		if(message.hasKey("whitelist"))
			whitelist = message.getBoolean("whitelist");
		if(message.hasKey("attackAnimals"))
			attackAnimals = message.getBoolean("attackAnimals");
		if(message.hasKey("attackPlayers"))
			attackPlayers = message.getBoolean("attackPlayers");
		if(message.hasKey("attackNeutrals"))
			attackNeutrals = message.getBoolean("attackNeutrals");
		target = null;
		markDirty();
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		if(dummy==0)
			boxes.add(box(0, 0, 0, 1, 1, 1));
		else
			boxes.add(turn(box(.125, .0625, .125, .875, .875, 1), getFacing()));
	}
	/** The gun is drawn on its own because it moves */
	@Override
	public String getLook(String canonId)
	{
		return dummy!=0?null: canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]+",multiblockslave=false]{base}";
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox()
	{
		return AxisAlignedBB.getBoundingBox(xCoord-1, yCoord, zCoord-1, xCoord+2, yCoord+3, zCoord+2);
	}

	/** @return whether items and fluids get in or out there */
	protected boolean isSupplySide(int side)
	{
		return dummy==0 && (side==0 || side==(getFacing()^1));
	}
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		return isSupplySide(side)?super.getAccessibleSlotsFromSide(side): new int[0];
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
		TileEntityTurret turret = getPart(0);
		return turret==null?0: turret.energyStorage.getEnergyStored();
	}
	@Override
	public int getMaxEnergyStored(ForgeDirection from)
	{
		return energyStorage.getMaxEnergyStored();
	}

	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		super.onPlaced(side, hitX, hitY, hitZ, placer, stack);
		if(stack.hasTagCompound() && stack.getTagCompound().hasKey(CONFIG_NBT))
			readConfig(stack.getTagCompound().getCompoundTag(CONFIG_NBT));
		if(!(placer instanceof EntityPlayer))
			return;
		owner = placer.getCommandSenderName();
		if(!names.contains(owner))
			names.add(owner);
	}
	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		ItemStack stack = new ItemStack(getBlockType());
		stack.setTagCompound(new NBTTagCompound());
		stack.getTagCompound().setTag(CONFIG_NBT, writeConfig());
		return stack;
	}
	private NBTTagCompound writeConfig()
	{
		NBTTagCompound nbt = new NBTTagCompound();
		NBTTagList list = new NBTTagList();
		for(String name : names)
			list.appendTag(new NBTTagString(name));
		nbt.setTag("targetList", list);
		nbt.setBoolean("whitelist", whitelist);
		nbt.setBoolean("attackAnimals", attackAnimals);
		nbt.setBoolean("attackPlayers", attackPlayers);
		nbt.setBoolean("attackNeutrals", attackNeutrals);
		nbt.setBoolean("redstoneControlInverted", redstoneInverted);
		return nbt;
	}
	private void readConfig(NBTTagCompound nbt)
	{
		names.clear();
		NBTTagList list = nbt.getTagList("targetList", 8);
		for(int i=0; i<list.tagCount(); i++)
			names.add(list.getStringTagAt(i));
		whitelist = nbt.getBoolean("whitelist");
		attackAnimals = nbt.getBoolean("attackAnimals");
		attackPlayers = nbt.getBoolean("attackPlayers");
		attackNeutrals = nbt.getBoolean("attackNeutrals");
		redstoneInverted = nbt.getBoolean("redstoneControlInverted");
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		energyStorage.readFromNBT(nbt);
		owner = nbt.hasKey("owner")?nbt.getString("owner"): null;
		readConfig(nbt.getCompoundTag(CONFIG_NBT));
		target = null;
		if(descPacket)
			syncedTarget = nbt.hasKey("targetId")?nbt.getInteger("targetId"): -1;
		else if(nbt.hasKey("target"))
			savedTarget = UUID.fromString(nbt.getString("target"));
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		energyStorage.writeToNBT(nbt);
		if(owner!=null)
			nbt.setString("owner", owner);
		nbt.setTag(CONFIG_NBT, writeConfig());
		if(target==null)
			return;
		if(descPacket)
			nbt.setInteger("targetId", target.getEntityId());
		else
			nbt.setString("target", target.getUniqueID().toString());
	}
}
