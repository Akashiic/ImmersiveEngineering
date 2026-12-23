package blusunrize.immersiveengineering.common.entities;

import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

public class EntityRevolvershotHoming extends EntityRevolvershot
{
	public int trackCountdown = 5;
	public double redirectionSpeed = .25;
	public EntityLivingBase targetOverride;

	public EntityRevolvershotHoming(World world)
	{
		super(world);
	}

	@Override
	public void onUpdate()
	{
		super.onUpdate();
		if(worldObj.isRemote||this.ticksExisted<=trackCountdown)
			return;
		EntityLivingBase target = getTarget();
		if(target==null)
			return;
		Vec3 newMotion = Vec3.createVectorHelper(
				motionX*(1-redirectionSpeed)+(target.posX-this.posX)*redirectionSpeed,
				motionY*(1-redirectionSpeed)+((target.posY+target.height/2)-this.posY)*redirectionSpeed,
				motionZ*(1-redirectionSpeed)+(target.posZ-this.posZ)*redirectionSpeed).normalize();
		this.motionX = newMotion.xCoord;
		this.motionY = newMotion.yCoord;
		this.motionZ = newMotion.zCoord;
	}

	/** @return what is closest and not on the side of the shooter */
	@SuppressWarnings("unchecked")
	public EntityLivingBase getTarget()
	{
		if(targetOverride!=null&&targetOverride.isEntityAlive())
			return targetOverride;
		EntityLivingBase target = null;
		for(EntityLivingBase living : (List<EntityLivingBase>)worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(20, 20, 20)))
			if((shootingEntity==null||!Utils.isAllied(shootingEntity, living))
					&&(target==null||living.getDistanceSqToEntity(this)<target.getDistanceSqToEntity(this)))
				target = living;
		return target;
	}
}
