package blusunrize.immersiveengineering.common.entities;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.api.tool.RailgunHandler;
import blusunrize.immersiveengineering.api.tool.RailgunHandler.RailgunProjectileProperties;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityRailgunShot extends EntityIEProjectile
{
	private ItemStack ammo;
	final static int dataMarker_ammo = 13;
	private RailgunHandler.RailgunProjectileProperties ammoProperties;

	public EntityRailgunShot(World world)
	{
		super(world);
		this.setSize(.5f, .5f);
	}
	public EntityRailgunShot(World world, double x, double y, double z, double ax, double ay, double az, ItemStack ammo)
	{
		super(world, x,y,z, ax,ay,az);
		this.setSize(.5f, .5f);
		this.ammo = ammo;
		this.setAmmoSynced();
	}
	/** Shoots to where somebody looks */
	public EntityRailgunShot(World world, EntityLivingBase living, float velocity, ItemStack ammo)
	{
		super(world, living, 0, 0, 0);
		this.setSize(.5f, .5f);
		this.setPosition(living.posX, living.posY+living.getEyeHeight()-.1, living.posZ);
		//the parent constructor slows every projectile to 3 blocks per tick and adds spread
		Vec3 look = living.getLookVec();
		this.motionX = look.xCoord*velocity;
		this.motionY = look.yCoord*velocity;
		this.motionZ = look.zCoord*velocity;
		this.ammo = ammo;
		this.setAmmoSynced();
	}

	@Override
	protected void entityInit()
	{
		super.entityInit();
		this.dataWatcher.addObjectByDataType(dataMarker_ammo, 5);
	}

	public void setAmmoSynced()
	{
		if(this.getAmmo()!=null)
			this.dataWatcher.updateObject(dataMarker_ammo, getAmmo());
	}
	public ItemStack getAmmoSynced()
	{
		return this.dataWatcher.getWatchableObjectItemStack(dataMarker_ammo);
	}
	public ItemStack getAmmo()
	{
		return ammo;
	}
	public RailgunProjectileProperties getAmmoProperties()
	{
		if(ammoProperties==null && ammo!=null)
			ammoProperties = RailgunHandler.getProjectileProperties(ammo);
		return ammoProperties;
	}

	@Override
	public double getGravity()
	{
		return .005*(getAmmoProperties()!=null?getAmmoProperties().gravity:1);
	}

	@Override
	public int getMaxTicksInGround()
	{
		return 500;
	}

	@Override
	public void onEntityUpdate()
	{
		if(this.getAmmo()==null && this.worldObj.isRemote)
			this.ammo = getAmmoSynced();
		super.onEntityUpdate();
	}

	@Override
	public void onImpact(MovingObjectPosition mop)
	{
		RailgunProjectileProperties properties = this.worldObj.isRemote||getAmmo()==null?null: getAmmoProperties();
		if(properties==null)
			return;
		Entity hit = mop.entityHit;
		if(hit!=null)
		{
			if(!properties.overrideHitEntity(hit, getShooter()))
			{
				double damage = properties.getDamage(this.worldObj, hit, getShooter(), this);
				DamageSource source = properties.getDamageSource(this.worldObj, hit, getShooter(), this);
				if(source==null)
					source = IEDamageSources.causeRailgunDamage(this, getShooter());
				if(getShooter() instanceof EntityLivingBase)
					((EntityLivingBase)getShooter()).setLastAttacker(hit);
				hit.attackEntityFrom(source, (float)(damage*Config.getDouble("railgun_damage_multiplier")));
			}
		}
		else if(this.rand.nextDouble()<=properties.getBreakChance(getShooter(), getAmmo()))
			this.setDead();
		properties.onHitTarget(this.worldObj, mop, getShooter(), this);
	}
	@Override
    public void onCollideWithPlayer(EntityPlayer player)
    {
        if(!this.worldObj.isRemote && this.inGround && this.getAmmo()!=null)
            if(player.inventory.addItemStackToInventory(this.getAmmo().copy()))
            {
                this.playSound("random.pop", 0.2F, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                this.setDead();
            }
    }


	@Override
	public void writeEntityToNBT(NBTTagCompound nbt)
	{
		super.writeEntityToNBT(nbt);
		if(this.ammo!=null)
			nbt.setTag("ammo", this.ammo.writeToNBT(new NBTTagCompound()));
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt)
	{
		super.readEntityFromNBT(nbt);
		this.ammo = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("ammo"));
	}
}