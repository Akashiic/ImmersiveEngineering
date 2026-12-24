package blusunrize.immersiveengineering.common.entities;

import blusunrize.immersiveengineering.common.items.bullets.WolfpackBullet;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityWolfpackShot extends EntityRevolvershotHoming
{
	public EntityWolfpackShot(World world)
	{
		super(world);
		trackCountdown = 15;
		redirectionSpeed = .1875;
	}

	@Override
	protected void onImpact(MovingObjectPosition mop)
	{
		if(!this.worldObj.isRemote&&mop.entityHit!=null)
		{
			mop.entityHit.hurtResistantTime = 0;
			getBullet().onHitTarget(worldObj, mop, shootingEntity, this, false, getCartridge());
			if(shootingEntity instanceof EntityPlayer)
				WolfpackBullet.empowerWolves(worldObj, Vec3.createVectorHelper(posX, posY, posZ), (EntityPlayer)shootingEntity,
						mop.entityHit instanceof EntityLivingBase?(EntityLivingBase)mop.entityHit: null);
		}
		this.setDead();
	}
}
