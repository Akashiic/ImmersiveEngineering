package blusunrize.immersiveengineering.common.entities;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/** A firework rocket that was shot: it flies straight, and explodes when it hits something or burns out */
public class EntityFireworkShot extends EntityFireworkRocket implements IEntityAdditionalSpawnData
{
	private static final double SPEED = 1.6;
	private static final double INACCURACY = .0172275;
	private EntityLivingBase shooter;
	private int age = 0;
	private int lifetime = 20;

	public EntityFireworkShot(World world)
	{
		super(world);
	}
	/** @param from has the position and direction */
	public EntityFireworkShot(World world, EntityLivingBase shooter, Entity from, ItemStack rocket)
	{
		super(world, from.posX, from.posY, from.posZ, rocket);
		this.shooter = shooter;
		this.lifetime = 10*(1+getFireworks().getByte("Flight"))+rand.nextInt(6)+rand.nextInt(7);
		Vec3 direction = Vec3.createVectorHelper(from.motionX, from.motionY, from.motionZ).normalize();
		motionX = (direction.xCoord+(rand.nextDouble()-rand.nextDouble())*INACCURACY)*SPEED;
		motionY = (direction.yCoord+(rand.nextDouble()-rand.nextDouble())*INACCURACY)*SPEED;
		motionZ = (direction.zCoord+(rand.nextDouble()-rand.nextDouble())*INACCURACY)*SPEED;
	}

	private NBTTagCompound getFireworks()
	{
		ItemStack rocket = dataWatcher.getWatchableObjectItemStack(8);
		return rocket!=null&&rocket.hasTagCompound()?rocket.getTagCompound().getCompoundTag("Fireworks"): new NBTTagCompound();
	}

	@Override
	public void onUpdate()
	{
		lastTickPosX = prevPosX = posX;
		lastTickPosY = prevPosY = posY;
		lastTickPosZ = prevPosZ = posZ;
		onEntityUpdate();
		if(age==0)
			worldObj.playSoundAtEntity(this, "fireworks.launch", 3, 1);
		age++;
		if(worldObj.isRemote)
			worldObj.spawnParticle("fireworksSpark", posX, posY, posZ, rand.nextGaussian()*.05, -motionY*.5, rand.nextGaussian()*.05);
		MovingObjectPosition hit = worldObj.isRemote?null: findHit();
		if(hit!=null)
			setPosition(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord);
		else
			setPosition(posX+motionX, posY+motionY, posZ+motionZ);
		rotationYaw = (float)(Math.atan2(motionX, motionZ)*180/Math.PI);
		rotationPitch = (float)(Math.atan2(motionY, MathHelper.sqrt_double(motionX*motionX+motionZ*motionZ))*180/Math.PI);
		if(!worldObj.isRemote&&(hit!=null||age>lifetime))
			explode(hit!=null?hit.entityHit: null);
	}
	@SuppressWarnings("unchecked")
	private MovingObjectPosition findHit()
	{
		Vec3 end = Vec3.createVectorHelper(posX+motionX, posY+motionY, posZ+motionZ);
		MovingObjectPosition hit = worldObj.func_147447_a(Vec3.createVectorHelper(posX, posY, posZ), end, false, true, false);
		if(hit!=null)
			end = hit.hitVec;
		double closest = Double.MAX_VALUE;
		for(Entity entity : (List<Entity>)worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.addCoord(motionX, motionY, motionZ).expand(1, 1, 1)))
		{
			if(!entity.canBeCollidedWith()||entity==shooter)
				continue;
			Vec3 start = Vec3.createVectorHelper(posX, posY, posZ);
			AxisAlignedBB box = entity.boundingBox.expand(.3, .3, .3);
			MovingObjectPosition onEntity = box.calculateIntercept(start, Vec3.createVectorHelper(end.xCoord, end.yCoord, end.zCoord));
			if(onEntity!=null&&start.distanceTo(onEntity.hitVec)<closest)
			{
				closest = start.distanceTo(onEntity.hitVec);
				hit = new MovingObjectPosition(entity, onEntity.hitVec);
			}
		}
		return hit;
	}

	@SuppressWarnings("unchecked")
	private void explode(Entity hit)
	{
		worldObj.setEntityState(this, (byte)17);
		int explosions = getFireworks().getTagList("Explosions", 10).tagCount();
		if(explosions>0)
		{
			float damage = 5+2*explosions;
			DamageSource source = new EntityDamageSourceIndirect(shooter!=null?"explosion.player": "explosion", this, shooter).setExplosion();
			Vec3 centre = Vec3.createVectorHelper(posX, posY, posZ);
			for(EntityLivingBase living : (List<EntityLivingBase>)worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(5, 5, 5)))
			{
				double distance = getDistanceToEntity(living);
				if(living!=hit&&(distance>5||!canReach(centre, living)))
					continue;
				living.attackEntityFrom(source, living==hit?damage: damage*(float)Math.sqrt((5-distance)/5));
			}
		}
		setDead();
	}
	private boolean canReach(Vec3 from, EntityLivingBase living)
	{
		for(int i=0; i<2; i++)
			if(worldObj.func_147447_a(Vec3.createVectorHelper(from.xCoord, from.yCoord, from.zCoord),
					Vec3.createVectorHelper(living.posX, living.boundingBox.minY+living.height*.5*i, living.posZ), false, true, false)==null)
				return true;
		return false;
	}

	@Override
	public void writeSpawnData(ByteBuf buffer)
	{
		buffer.writeFloat((float)motionX);
		buffer.writeFloat((float)motionY);
		buffer.writeFloat((float)motionZ);
	}
	@Override
	public void readSpawnData(ByteBuf buffer)
	{
		motionX = buffer.readFloat();
		motionY = buffer.readFloat();
		motionZ = buffer.readFloat();
	}
	@Override
	public void writeEntityToNBT(NBTTagCompound nbt)
	{
		super.writeEntityToNBT(nbt);
		nbt.setInteger("Life", age);
		nbt.setInteger("LifeTime", lifetime);
	}
	@Override
	public void readEntityFromNBT(NBTTagCompound nbt)
	{
		super.readEntityFromNBT(nbt);
		age = nbt.getInteger("Life");
		lifetime = nbt.getInteger("LifeTime");
	}
}
