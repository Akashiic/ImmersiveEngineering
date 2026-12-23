package blusunrize.immersiveengineering.common.entities;

import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import io.netty.buffer.ByteBuf;
import blusunrize.immersiveengineering.api.tool.BulletHandler.IBullet;
import java.util.List;

import cofh.api.energy.IEnergyContainerItem;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.common.blocks.IProjectileTarget;
import blusunrize.immersiveengineering.common.items.bullets.IEBullets;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.compat.IC2Helper;
import blusunrize.immersiveengineering.common.util.network.MessageBirthdayParty;

/** A bullet in flight. What it does when it hits is up to its type in the {@link BulletHandler} */
public class EntityRevolvershot extends Entity implements IEntityAdditionalSpawnData
{
	private int field_145795_e = -1;
	private int field_145793_f = -1;
	private int field_145794_g = -1;
	private Block field_145796_h;
	private boolean inGround;
	private static final double SPEED = 3;
	private static final double INACCURACY = 0.0172275;

	public EntityLivingBase shootingEntity;
	private int ticksAlive;
	private int ticksInAir;

	private int tickLimit=40;
	private String bullet = IEBullets.CASULL;
	/** Where the bullet comes from, with its data; null if it has none */
	private ItemStack cartridge;
	public boolean bulletElectro = false;
	public float gravity = 0;
	/** What is left of the speed after a tick; 0 for bullets that are too fast to slow down */
	public float movementDecay = 0;

	public EntityRevolvershot(World world)
	{
		super(world);
		this.renderDistanceWeight=10;
		this.setSize(.125f,.125f);
	}

	/**
	 * @param shooter   null for turrets
	 * @param direction of length 1
	 * @return what comes out of a barrel for one projectile of the cartridge, not yet in the world
	 */
	public static Entity create(World world, EntityLivingBase shooter, Vec3 start, Vec3 direction, ItemStack cartridge, boolean electro)
	{
		IBullet type = BulletHandler.getBullet(cartridge);
		EntityRevolvershot shot = new EntityRevolvershot(world);
		shot.setBullet(BulletHandler.findRegistryName(type), Utils.copyStackWithAmount(cartridge, 1));
		shot.shootingEntity = shooter;
		shot.bulletElectro = electro;
		shot.setPosition(start.xCoord+direction.xCoord, start.yCoord+direction.yCoord, start.zCoord+direction.zCoord);
		shot.setFlightDirection(direction);
		shot.turnToMotion();
		return type.getProjectile(shooter, cartridge, shot, electro);
	}
	/** Shoots all projectiles of a cartridge, those that have several with some spread */
	public static void shoot(World world, EntityLivingBase shooter, Vec3 start, Vec3 direction, ItemStack cartridge, boolean electro)
	{
		int count = BulletHandler.getBullet(cartridge).getProjectileCount(shooter);
		for(int i=0; i<count; i++)
			world.spawnEntityInWorld(create(world, shooter, start, count==1?direction:
					direction.addVector(world.rand.nextGaussian()*.1, world.rand.nextGaussian()*.1, world.rand.nextGaussian()*.1), cartridge, electro));
	}

	/** Takes over everything from a shot that is not going to be in the world */
	public void replace(EntityRevolvershot other)
	{
		setBullet(other.bullet, other.cartridge);
		shootingEntity = other.shootingEntity;
		bulletElectro = other.bulletElectro;
		setPosition(other.posX, other.posY, other.posZ);
		motionX = other.motionX;
		motionY = other.motionY;
		motionZ = other.motionZ;
		turnToMotion();
	}
	public void setBullet(String bullet, ItemStack cartridge)
	{
		this.bullet = bullet;
		this.cartridge = cartridge;
	}
	public IBullet getBullet()
	{
		return BulletHandler.getBullet(bullet);
	}
	public ItemStack getCartridge()
	{
		return cartridge;
	}
	private void turnToMotion()
	{
		this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(this.motionZ, this.motionX)*180/Math.PI)+90;
		this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(MathHelper.sqrt_double(motionX*motionX+motionZ*motionZ), this.motionY)*180/Math.PI)-90;
	}

	@Override
	protected void entityInit() {}

	@Override
	public void writeSpawnData(ByteBuf buffer)
	{
		buffer.writeInt(shootingEntity!=null?shootingEntity.getEntityId(): -1);
		ByteBufUtils.writeUTF8String(buffer, bullet);
		ByteBufUtils.writeItemStack(buffer, cartridge);
		buffer.writeInt(tickLimit);
		buffer.writeFloat(gravity);
		buffer.writeFloat(movementDecay);
		buffer.writeFloat((float)motionX);
		buffer.writeFloat((float)motionY);
		buffer.writeFloat((float)motionZ);
	}
	@Override
	public void readSpawnData(ByteBuf buffer)
	{
		Entity shooter = worldObj.getEntityByID(buffer.readInt());
		shootingEntity = shooter instanceof EntityLivingBase?(EntityLivingBase)shooter: null;
		setBullet(ByteBufUtils.readUTF8String(buffer), ByteBufUtils.readItemStack(buffer));
		tickLimit = buffer.readInt();
		gravity = buffer.readFloat();
		movementDecay = buffer.readFloat();
		motionX = buffer.readFloat();
		motionY = buffer.readFloat();
		motionZ = buffer.readFloat();
		turnToMotion();
	}

	/**
	 * Sends the bullet off at 3 blocks per tick with a slight inaccuracy
	 */
	public void setFlightDirection(Vec3 direction)
	{
		Vec3 dir = direction.normalize();
		this.motionX = (dir.xCoord+(rand.nextDouble()-rand.nextDouble())*INACCURACY)*SPEED;
		this.motionY = (dir.yCoord+(rand.nextDouble()-rand.nextDouble())*INACCURACY)*SPEED;
		this.motionZ = (dir.zCoord+(rand.nextDouble()-rand.nextDouble())*INACCURACY)*SPEED;
	}

	public void setTickLimit(int limit)
	{
		this.tickLimit=limit;
	}


	@SideOnly(Side.CLIENT)
	@Override
	public boolean isInRangeToRenderDist(double p_70112_1_)
	{
		double d1 = this.boundingBox.getAverageEdgeLength() * 4.0D;
		d1 *= 64.0D;
		return p_70112_1_ < d1 * d1;
	}



	@Override
	public void onUpdate()
	{
		if(!this.worldObj.isRemote && (this.shootingEntity != null && this.shootingEntity.isDead || !this.worldObj.blockExists((int)this.posX, (int)this.posY, (int)this.posZ)))
			this.setDead();
		else
		{
			super.onUpdate();

			if (this.inGround)
			{
				if (this.worldObj.getBlock(this.field_145795_e, this.field_145793_f, this.field_145794_g) == this.field_145796_h)
				{
					++this.ticksAlive;
					if (this.ticksAlive == 600)
						this.setDead();

					return;
				}

				this.inGround = false;
				this.motionX *= (double)(this.rand.nextFloat() * 0.2F);
				this.motionY *= (double)(this.rand.nextFloat() * 0.2F);
				this.motionZ *= (double)(this.rand.nextFloat() * 0.2F);
				this.ticksAlive = 0;
				this.ticksInAir = 0;
			}
			else
				++this.ticksInAir;

			if(ticksInAir>=tickLimit)
			{
				this.onExpire();
				this.setDead();
				return;
			}

			Vec3 vec3 = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
			Vec3 vec31 = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
			MovingObjectPosition movingobjectposition = this.worldObj.rayTraceBlocks(vec3, vec31);
			vec3 = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
			vec31 = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);

			if (movingobjectposition != null)
				vec31 = Vec3.createVectorHelper(movingobjectposition.hitVec.xCoord, movingobjectposition.hitVec.yCoord, movingobjectposition.hitVec.zCoord);

			Entity entity = null;
			List list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0D, 1.0D, 1.0D));
			double d0 = 0.0D;

			for (int i = 0; i < list.size(); ++i)
			{
				Entity entity1 = (Entity)list.get(i);
				if (entity1.canBeCollidedWith() && (!entity1.isEntityEqual(this.shootingEntity)))
				{
					float f = 0.3F;
					AxisAlignedBB axisalignedbb = entity1.boundingBox.expand((double)f, (double)f, (double)f);
					MovingObjectPosition movingobjectposition1 = axisalignedbb.calculateIntercept(vec3, vec31);

					if (movingobjectposition1 != null)
					{
						double d1 = vec3.distanceTo(movingobjectposition1.hitVec);
						if (d1 < d0 || d0 == 0.0D)
						{
							entity = entity1;
							d0 = d1;
						}
					}
				}
			}

			if (entity != null)
				movingobjectposition = new MovingObjectPosition(entity);

			if (movingobjectposition != null)
			{
				this.onImpact(movingobjectposition);
				if(movingobjectposition.typeOfHit==MovingObjectPosition.MovingObjectType.BLOCK)
					IProjectileTarget.hit(worldObj, movingobjectposition.blockX, movingobjectposition.blockY, movingobjectposition.blockZ, this);
			}

			this.posX += this.motionX;
			this.posY += this.motionY;
			this.posZ += this.motionZ;
			float f1 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
			this.rotationYaw = (float)(Math.atan2(this.motionZ, this.motionX) * 180.0D / Math.PI) + 90.0F;

			for (this.rotationPitch = (float)(Math.atan2((double)f1, this.motionY) * 180.0D / Math.PI) - 90.0F; this.rotationPitch - this.prevRotationPitch < -180.0F; this.prevRotationPitch -= 360.0F);

			while (this.rotationPitch - this.prevRotationPitch >= 180.0F)
				this.prevRotationPitch += 360.0F;
			while (this.rotationYaw - this.prevRotationYaw < -180.0F)
				this.prevRotationYaw -= 360.0F;
			while (this.rotationYaw - this.prevRotationYaw >= 180.0F)
				this.prevRotationYaw += 360.0F;

			this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2F;
			this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2F;

			if (this.isInWater())
			{
				for (int j = 0; j < 4; ++j)
				{
					float f3 = 0.25F;
					this.worldObj.spawnParticle("bubble", this.posX - this.motionX * (double)f3, this.posY - this.motionY * (double)f3, this.posZ - this.motionZ * (double)f3, this.motionX, this.motionY, this.motionZ);
				}
			}

			if(ticksExisted%4==0)
				this.worldObj.spawnParticle("smoke", this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D);
			float decay = isInWater()?movementDecay*.8f: movementDecay;
			if(decay>0)
			{
				this.motionX *= decay;
				this.motionY = this.motionY*decay-gravity;
				this.motionZ *= decay;
			}
			this.setPosition(this.posX, this.posY, this.posZ);
		}
	}

	protected void onImpact(MovingObjectPosition mop)
	{
		if(!this.worldObj.isRemote)
		{
			Entity hit = mop.entityHit;
			boolean headshot = hit instanceof EntityLivingBase && Utils.isVecInEntityHead((EntityLivingBase)hit, Vec3.createVectorHelper(posX,posY,posZ));
			IBullet type = getBullet();
			if(type!=null)
				type.onHitTarget(worldObj, mop, shootingEntity, this, headshot, cartridge);
			if(headshot && shootingEntity instanceof EntityPlayer && ((EntityLivingBase)hit).isChild() && ((EntityLivingBase)hit).getHealth()<=0)
			{
				((EntityPlayer)shootingEntity).triggerAchievement(IEAchievements.secret_birthdayParty);
				worldObj.playSoundEffect(posX,posY,posZ, "immersiveengineering:birthday_party", 1, 1.2f/(rand.nextFloat()*.2f+.9f));
				ImmersiveEngineering.packetHandler.sendToAllAround(new MessageBirthdayParty(hit), new TargetPoint(worldObj.provider.dimensionId, posX,posY,posZ, 64));
			}
			this.secondaryImpact(mop);
		}
		this.setDead();
	}

	public void secondaryImpact(MovingObjectPosition mop)
	{
		if(!bulletElectro || !(mop.entityHit instanceof EntityLivingBase))
			return;
		EntityLivingBase hit = (EntityLivingBase)mop.entityHit;
		EntityPlayer shooter = shootingEntity instanceof EntityPlayer?(EntityPlayer)shootingEntity: null;
		IBullet type = getBullet();
		float part = .15f/(type==null?1: type.getProjectileCount(shooter));
		hit.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id,15,4));
		for(int i=0; i<=4; i++)
		{
			ItemStack stack = hit.getEquipmentInSlot(i);
			if(stack==null)
				continue;
			if(stack.getItem() instanceof IEnergyContainerItem)
			{
				IEnergyContainerItem item = (IEnergyContainerItem)stack.getItem();
				int drain = Math.min((int)(item.getMaxEnergyStored(stack)*part), item.getEnergyStored(stack));
				while(drain>0)
				{
					int drained = item.extractEnergy(stack, drain, false);
					if(drained<=0)
						break;
					drain -= drained;
				}
			}
			if(Lib.IC2)
				IC2Helper.dischargeItem(stack, IC2Helper.getMaxItemCharge(stack)*part);
		}
	}

	public void onExpire()
	{

	}

	protected float getMotionFactor()
	{
		return 0.95F;
	}

	@Override
	//	public void writeToNBT(NBTTagCompound nbt)
	protected void writeEntityToNBT(NBTTagCompound nbt)
	{
		//		super.writeToNBT(nbt);
		nbt.setShort("xTile", (short)this.field_145795_e);
		nbt.setShort("yTile", (short)this.field_145793_f);
		nbt.setShort("zTile", (short)this.field_145794_g);
		nbt.setByte("inTile", (byte)Block.getIdFromBlock(this.field_145796_h));
		nbt.setByte("inGround", (byte)(this.inGround ? 1 : 0));
		nbt.setTag("direction", this.newDoubleNBTList(new double[] {this.motionX, this.motionY, this.motionZ}));
		nbt.setString("bullet", this.bullet);
		if(cartridge!=null)
			nbt.setTag("cartridge", cartridge.writeToNBT(new NBTTagCompound()));
		nbt.setBoolean("electro", bulletElectro);
		nbt.setInteger("tickLimit", tickLimit);
		nbt.setFloat("gravity", gravity);
		nbt.setFloat("movementDecay", movementDecay);
	}

	@Override
	//	public void readFromNBT(NBTTagCompound nbt)
	protected void readEntityFromNBT(NBTTagCompound nbt)
	{
		//		super.readFromNBT(nbt);
		this.field_145795_e = nbt.getShort("xTile");
		this.field_145793_f = nbt.getShort("yTile");
		this.field_145794_g = nbt.getShort("zTile");
		this.field_145796_h = Block.getBlockById(nbt.getByte("inTile") & 255);
		this.inGround = nbt.getByte("inGround") == 1;
		if(BulletHandler.getBullet(nbt.getString("bullet"))!=null)
			this.bullet = nbt.getString("bullet");
		this.cartridge = nbt.hasKey("cartridge")?ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("cartridge")): null;
		this.bulletElectro = nbt.getBoolean("electro");
		if(nbt.hasKey("tickLimit"))
			this.tickLimit = nbt.getInteger("tickLimit");
		this.gravity = nbt.getFloat("gravity");
		this.movementDecay = nbt.getFloat("movementDecay");

		if (nbt.hasKey("direction", 9))
		{
			NBTTagList nbttaglist = nbt.getTagList("direction", 6);
			this.motionX = nbttaglist.func_150309_d(0);
			this.motionY = nbttaglist.func_150309_d(1);
			this.motionZ = nbttaglist.func_150309_d(2);
		}
		else
		{
			this.setDead();
		}
	}

	@Override
	public float getCollisionBorderSize()
	{
		return 1.0F;
	}
	@SideOnly(Side.CLIENT)
	@Override
	public float getShadowSize()
	{
		return 0.0F;
	}
	@Override
	public float getBrightness(float p_70013_1_)
	{
		return 1.0F;
	}
	@SideOnly(Side.CLIENT)
	@Override
	public int getBrightnessForRender(float p_70070_1_)
	{
		return 15728880;
	}
	@Override
	public boolean canBeCollidedWith()
	{
		return false;
	}
	@Override
	public boolean attackEntityFrom(DamageSource p_70097_1_, float p_70097_2_)
	{
		return false;
	}
}
