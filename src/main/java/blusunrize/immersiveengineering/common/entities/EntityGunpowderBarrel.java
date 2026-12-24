package blusunrize.immersiveengineering.common.entities;

import blusunrize.immersiveengineering.common.util.DirectionalMiningExplosion;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.world.World;

/** A gunpowder barrel that is about to explode */
public class EntityGunpowderBarrel extends EntityTNTPrimed
{
	private static final int DATA_FUSE = 12;

	public EntityGunpowderBarrel(World world)
	{
		super(world);
	}
	public EntityGunpowderBarrel(World world, double x, double y, double z, EntityLivingBase igniter)
	{
		super(world, x, y, z, igniter);
		this.motionX = this.motionY = this.motionZ = 0;
		setFuse(80);
	}

	public void setFuse(int fuse)
	{
		this.fuse = fuse;
		this.dataWatcher.updateObject(DATA_FUSE, fuse);
	}

	@Override
	protected void entityInit()
	{
		super.entityInit();
		this.dataWatcher.addObject(DATA_FUSE, 80);
	}
	@Override
	public void onUpdate()
	{
		if(worldObj.isRemote && ticksExisted==0)
			this.fuse = dataWatcher.getWatchableObjectInt(DATA_FUSE);
		this.ticksExisted++;
		this.prevPosX = posX;
		this.prevPosY = posY;
		this.prevPosZ = posZ;
		this.motionY -= .04;
		this.moveEntity(motionX, motionY, motionZ);
		this.motionX *= .98;
		this.motionY *= .98;
		this.motionZ *= .98;
		if(onGround)
		{
			this.motionX *= .7;
			this.motionZ *= .7;
			this.motionY *= -.5;
		}
		if(this.fuse--<=0)
		{
			this.setDead();
			if(!worldObj.isRemote)
				new DirectionalMiningExplosion(worldObj, this, posX, posY, posZ).detonate();
		}
		else
		{
			this.handleWaterMovement();
			this.worldObj.spawnParticle("smoke", posX, posY+.5, posZ, 0, 0, 0);
		}
	}
}
