package blusunrize.immersiveengineering.common.entities;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.wires.CatenaryData;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.items.ItemSkyhook;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.SkylineHelper;
import blusunrize.immersiveengineering.common.util.network.MessageSkyhookSync;

/** Slides along the wires with its rider, who can push it as well */
public class EntitySkylineHook extends Entity
{
	private static final double GRAVITY = 10;
	private static final double LIMIT_SPEED = .25;
	private static final double MOVE_SPEED_HOR = .25;
	private static final double MOVE_SPEED_VERT = .1;
	private static final double FRICTION = .99;
	/** From the wire to the feet */
	private static final double RIDER_OFFSET = -2.475;

	private Connection connection;
	private ConnectionPoint start;
	/** From 0 at the start to 1 at the other end */
	private double linePos;
	/** Blocks per tick; vertical if the wire is */
	private double horizontalSpeed;
	private double angle;
	private boolean limitSpeed;
	private final Set<ChunkCoordinates> ignored = new HashSet<ChunkCoordinates>();
	private EntityPlayer rider;

	public EntitySkylineHook(World world)
	{
		super(world);
		setSize(.125f, .125f);
		noClip = true;
	}
	public EntitySkylineHook(World world, Connection connection, ConnectionPoint start, double linePos, double horizontalSpeed, boolean limitSpeed, float slopeModifier)
	{
		this(world);
		this.limitSpeed = limitSpeed;
		dataWatcher.updateObject(20, slopeModifier);
		setConnectionAndPos(connection, start, linePos, horizontalSpeed);
		prevPosX = lastTickPosX = posX;
		prevPosY = lastTickPosY = posY;
		prevPosZ = lastTickPosZ = posZ;
	}
	@Override
	protected void entityInit()
	{
		dataWatcher.addObject(20, 1f);
	}
	private float getSlopeModifier()
	{
		return dataWatcher.getWatchableObjectFloat(20);
	}

	public void setConnectionAndPos(Connection connection, ConnectionPoint start, double linePos, double speed)
	{
		this.connection = connection;
		this.start = start;
		this.linePos = linePos;
		this.horizontalSpeed = speed;
		Vec3 pos = getPlace();
		setPosition(pos.xCoord, pos.yCoord, pos.zCoord);
		CatenaryData catenary = connection.getCatenaryData();
		if(!catenary.isVertical)
			angle = Math.atan2(catenary.delta.zCoord, catenary.delta.xCoord);
		ignored.clear();
		LocalWireNetwork net = GlobalWireNetwork.getNetwork(worldObj).getNullableLocalNet(start);
		IImmersiveConnectable first = net==null?null: net.getConnector(start), second = net==null?null: net.getConnector(connection.getOtherEnd(start));
		if(first!=null && second!=null)
		{
			ignored.addAll(first.getIgnored(second));
			ignored.addAll(second.getIgnored(first));
		}
	}
	private Vec3 getPlace()
	{
		return connection.getPoint(linePos, start).addVector(start.getX(), start.getY(), start.getZ());
	}
	private int getStartSign()
	{
		return connection.getEndB().equals(start)?-1: 1;
	}
	private double getHorizontalLength()
	{
		CatenaryData catenary = connection.getCatenaryData();
		return catenary.isVertical?Math.abs(catenary.delta.yCoord): catenary.horLength;
	}
	private double getSpeedPerHorizontal(Connection connection, ConnectionPoint start, double pos)
	{
		if(connection.getCatenaryData().isVertical)
			return 1;
		double slope = connection.getSlope(pos, start);
		return Math.sqrt(slope*slope+1)*getSlopeModifier();
	}
	public double getSpeed()
	{
		return connection==null?0: Math.abs(horizontalSpeed)*getSpeedPerHorizontal(connection, start, linePos);
	}

	@Override
	public void onUpdate()
	{
		prevPosX = lastTickPosX = posX;
		prevPosY = lastTickPosY = posY;
		prevPosZ = lastTickPosZ = posZ;
		if(ticksExisted==1 && worldObj.isRemote)
			ImmersiveEngineering.proxy.startSkyhookSound(this);
		EntityPlayer player = riddenByEntity instanceof EntityPlayer?(EntityPlayer)riddenByEntity: null;
		if(player==null && rider!=null)
			onDismounted();
		if(connection==null || player==null || !isHolding(player))
		{
			if(!worldObj.isRemote)
				setDead();
			return;
		}
		rider = player;
		if(ticksExisted%5==1 && player instanceof EntityPlayerMP)
			sendUpdate((EntityPlayerMP)player);
		player.fallDistance = 0;
		if(!moveByPlayer(player))
			moveByGravity();
		double speed = getSpeed();
		if(limitSpeed && speed>LIMIT_SPEED)
			horizontalSpeed *= LIMIT_SPEED/speed;
		double step = horizontalSpeed;
		double toEnd = getHorizontalLength()*(horizontalSpeed>0?1-linePos: -linePos);
		ConnectionPoint reached = null;
		if(horizontalSpeed!=0 && Math.abs(horizontalSpeed)>Math.abs(toEnd))
		{
			reached = horizontalSpeed>0?connection.getOtherEnd(start): start;
			step = toEnd;
		}
		horizontalSpeed *= FRICTION;
		linePos += step/getHorizontalLength();
		Vec3 pos = getPlace();
		motionX = pos.xCoord-posX;
		motionY = pos.yCoord-posY;
		motionZ = pos.zCoord-posZ;
		if(!isValidPosition(pos.xCoord, pos.yCoord, pos.zCoord, player))
		{
			if(!worldObj.isRemote)
				setDead();
			return;
		}
		setPosition(pos.xCoord, pos.yCoord, pos.zCoord);
		if(isInWater())
			for(int i=0; i<4; i++)
				worldObj.spawnParticle("bubble", posX-motionX*.25, posY-motionY*.25, posZ-motionZ*.25, motionX, motionY, motionZ);
		int distance = Math.round(MathHelper.sqrt_double(motionX*motionX+motionY*motionY+motionZ*motionZ)*100);
		if(distance>0)
			player.addStat(IEAchievements.statDistanceSkyhook, distance);
		if(player instanceof EntityPlayerMP && ((EntityPlayerMP)player).func_147099_x().writeStat(IEAchievements.statDistanceSkyhook)>100000)
			player.triggerAchievement(IEAchievements.skyhookPro);
		if(reached!=null)
			switchConnection(reached, player, step);
	}
	private static boolean isHolding(EntityPlayer player)
	{
		return player.getCurrentEquippedItem()!=null && player.getCurrentEquippedItem().getItem() instanceof ItemSkyhook;
	}
	/** Only the rider and the server know what the rider wants */
	private boolean moveByPlayer(EntityPlayer player)
	{
		double direction;
		if(connection.getCatenaryData().isVertical)
			direction = -player.moveForward*Math.sin(Math.toRadians(player.rotationPitch))*Math.signum(connection.getCatenaryData().delta.yCoord)*getStartSign();
		else
		{
			double toLine = Math.toRadians(player.rotationYaw)+Math.PI/2-angle;
			direction = (Math.cos(toLine)*player.moveForward+Math.sin(toLine)*player.moveStrafing)*getStartSign();
		}
		if(direction==0)
			return false;
		double slope = connection.getSlope(linePos, start), slopeAhead = Math.signum(direction)*slope;
		if(slopeAhead<=-.1)
			return false;
		double speed = MOVE_SPEED_VERT, slopeFactor = 1;
		if(!connection.getCatenaryData().isVertical)
		{
			double steepness = Math.atan(slopeAhead)/(Math.PI/2);
			speed = steepness*MOVE_SPEED_VERT+(1-steepness)*MOVE_SPEED_HOR;
			slopeFactor = 1/(Math.sqrt(1+slope*slope)*getSlopeModifier());
		}
		horizontalSpeed = (3*horizontalSpeed+direction*speed*slopeFactor)/4;
		return true;
	}
	private void moveByGravity()
	{
		CatenaryData catenary = connection.getCatenaryData();
		double acceleration;
		if(catenary.isVertical)
			acceleration = -GRAVITY*Math.signum(catenary.delta.yCoord*getStartSign());
		else
		{
			double param = (connection.transformPosition(linePos, start)*getHorizontalLength()-catenary.offsetX)/catenary.scale;
			double cosh = Math.cosh(param), sinh = Math.sinh(param);
			//From https://physics.stackexchange.com/a/83592: the x coordinate of the final vector, with 20 ticks per second
			double speedSq = horizontalSpeed*horizontalSpeed*cosh*cosh*20*20;
			acceleration = -sinh/(cosh*cosh)*(GRAVITY+speedSq/(catenary.scale*cosh))*getStartSign();
		}
		horizontalSpeed += acceleration/(20*20);
	}
	private void sendUpdate(EntityPlayerMP player)
	{
		ImmersiveEngineering.packetHandler.sendTo(new MessageSkyhookSync(this, connection, start, linePos, horizontalSpeed), player);
	}
	/** Goes on with the wire that is closest to where the player looks */
	private void switchConnection(ConnectionPoint end, EntityPlayer player, double lastStep)
	{
		Vec3 look = player.getLookVec();
		Connection next = null;
		double best = Double.NEGATIVE_INFINITY;
		LocalWireNetwork net = GlobalWireNetwork.getNetwork(worldObj).getNullableLocalNet(end);
		if(net!=null)
			for(Connection other : net.getConnections(end))
			{
				if(other.equals(connection) || other.isInternal())
					continue;
				CatenaryData catenary = other.getCatenaryData();
				Vec3 along = WireUtils.vec(catenary.delta.xCoord, catenary.delta.yCoord, catenary.delta.zCoord).normalize();
				double fit = along.dotProduct(look)*(end.equals(other.getEndA())?1: -1);
				if(fit>best)
				{
					best = fit;
					next = other;
				}
			}
		if(next==null)
		{
			if(!worldObj.isRemote)
				setDead();
			return;
		}
		double factor = getSpeedPerHorizontal(connection, end, 0)/getSpeedPerHorizontal(next, end, 0);
		setConnectionAndPos(next, end, Math.abs(horizontalSpeed-lastStep)*factor/Math.max(1, getHorizontalLength()), Math.abs(horizontalSpeed)*factor);
		if(player instanceof EntityPlayerMP)
			sendUpdate((EntityPlayerMP)player);
	}

	/** Players may touch blocks a bit, as long as they do not stand on them */
	@SuppressWarnings("unchecked")
	public boolean isValidPosition(double x, double y, double z, EntityPlayer player)
	{
		boolean vertical = connection.getCatenaryData().isVertical;
		double radius = player.width/2, height = player.height, feet = y+RIDER_OFFSET;
		AxisAlignedBB body = AxisAlignedBB.getBoundingBox(x-radius, feet, z-radius, x+radius, feet+height, z+radius);
		double volume = 0, area = 0, bodyArea = player.width*player.width;
		List<AxisAlignedBB> boxes = new ArrayList<AxisAlignedBB>();
		for(int bx=MathHelper.floor_double(body.minX); bx<=MathHelper.floor_double(body.maxX); bx++)
			for(int by=MathHelper.floor_double(body.minY)-1; by<=MathHelper.floor_double(body.maxY); by++)
				for(int bz=MathHelper.floor_double(body.minZ); bz<=MathHelper.floor_double(body.maxZ); bz++)
					if(worldObj.blockExists(bx, by, bz) && !ignored.contains(new ChunkCoordinates(bx, by, bz)))
						worldObj.getBlock(bx, by, bz).addCollisionBoxesToList(worldObj, bx, by, bz, body, boxes, player);
		for(AxisAlignedBB box : boxes)
		{
			double boxArea = Math.max(0, Math.min(box.maxX, body.maxX)-Math.max(box.minX, body.minX))*Math.max(0, Math.min(box.maxZ, body.maxZ)-Math.max(box.minZ, body.minZ));
			volume += boxArea*Math.max(0, Math.min(box.maxY, body.maxY)-Math.max(box.minY, body.minY));
			if(volume*(vertical?5: 10)>bodyArea*height)
				return false;
			if(!vertical && box.minY<body.minY+.05*height && box.maxY>body.minY)
			{
				area += boxArea;
				if(area>.5*bodyArea)
					return false;
			}
		}
		return true;
	}

	@Override
	public void setDead()
	{
		if(riddenByEntity!=null)
			riddenByEntity.mountEntity(null);
		onDismounted();
		super.setDead();
	}
	/** The player keeps the speed */
	private void onDismounted()
	{
		EntityPlayer player = rider;
		rider = null;
		if(player==null)
			return;
		double feet = posY+RIDER_OFFSET;
		if(player instanceof EntityPlayerMP)
			player.setPositionAndUpdate(posX, feet, posZ);
		else
			player.setPosition(posX, feet+player.yOffset, posZ);
		player.motionX = motionX;
		player.motionY = motionY;
		player.motionZ = motionZ;
		if(motionY<0)
		{
			player.fallDistance = SkylineHelper.getFallDistance(motionY);
			player.onGround = false;
		}
		if(player instanceof EntityPlayerMP)
			((EntityPlayerMP)player).playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(player));
		SkyhookUser.get(player).onDismounted(this, worldObj.getTotalWorldTime());
	}

	@Override
	public double getMountedYOffset()
	{
		//Players are half a block lower than that
		return RIDER_OFFSET+.5;
	}
	@Override
	public boolean shouldRiderSit()
	{
		return false;
	}
	@Override
	public boolean isInvisible()
	{
		return true;
	}
	@Override
	public boolean canRenderOnFire()
	{
		return false;
	}
	@Override
	public boolean isPushedByWater()
	{
		return false;
	}
	@Override
	public boolean canBeCollidedWith()
	{
		return false;
	}
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount)
	{
		if(!worldObj.isRemote)
			setDead();
		return true;
	}
	/** The client moves it by itself */
	@Override
	@SideOnly(Side.CLIENT)
	public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int steps)
	{
		if(connection==null)
			setPosition(x, y, z);
	}
	@Override
	public boolean writeToNBTOptional(NBTTagCompound nbt)
	{
		return false;
	}
	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt)
	{
	}
	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt)
	{
	}
}
