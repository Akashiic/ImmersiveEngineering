package blusunrize.immersiveengineering.common.entities.illager;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemRailgun;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.item.ItemStack;

/** Walks close, stands still to charge the railgun, and shoots */
public class AIRailgunAttack extends EntityAIBase
{
	private enum State
	{
		COOLDOWN, CHARGING, CHARGED, READY
	}

	private static final int COOLDOWN = 40;
	private static final float VELOCITY = 3;

	private final EntityFusilier mob;
	private final double speed;
	private final float radiusSqr;
	private State state = State.COOLDOWN;
	private int seeTime;
	/** Until it knows where to shoot */
	private int attackDelay;
	private int cooldown;
	private int chargeTime;
	private int pathTime;

	public AIRailgunAttack(EntityFusilier mob, double speed, float radius)
	{
		this.mob = mob;
		this.speed = speed;
		this.radiusSqr = radius*radius;
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute()
	{
		return mob.getAttackTarget()!=null&&mob.getAttackTarget().isEntityAlive()
				&&mob.getHeldItem()!=null&&mob.getHeldItem().getItem() instanceof ItemRailgun;
	}
	@Override
	public void resetTask()
	{
		mob.setAttackTarget(null);
		mob.setAiming(false);
		seeTime = 0;
		if(state==State.CHARGING)
			state = State.COOLDOWN;
	}
	@Override
	public void updateTask()
	{
		EntityLivingBase target = mob.getAttackTarget();
		if(target==null)
			return;
		boolean sees = mob.getEntitySenses().canSee(target);
		if(sees!=seeTime > 0)
			seeTime = 0;
		seeTime += sees?1: -1;
		boolean approaches = (mob.getDistanceSqToEntity(target) > radiusSqr||seeTime < 5)&&attackDelay==0;
		if(!approaches)
		{
			pathTime = 0;
			mob.getNavigator().clearPathEntity();
		}
		else if(--pathTime <= 0)
		{
			mob.getNavigator().tryMoveToEntityLiving(target, state==State.COOLDOWN?speed: speed*.5);
			pathTime = 20+mob.getRNG().nextInt(21);
		}
		mob.getLookHelper().setLookPositionWithEntity(target, 30, 30);

		ItemRailgun railgun = (ItemRailgun)mob.getHeldItem().getItem();
		if(state==State.COOLDOWN)
		{
			if(!approaches&&--cooldown <= 0)
			{
				mob.playSound(ItemRailgun.getChargeSound(railgun.getChargeTime(mob.getHeldItem())), 1.5f, 1);
				mob.setAiming(true);
				chargeTime = 0;
				state = State.CHARGING;
			}
		}
		else if(state==State.CHARGING)
		{
			if(++chargeTime >= railgun.getChargeTime(mob.getHeldItem()))
			{
				state = State.CHARGED;
				attackDelay = 20+mob.getRNG().nextInt(20);
			}
		}
		else if(state==State.CHARGED)
		{
			if(--attackDelay==0)
				state = State.READY;
		}
		else if(sees)
		{
			shoot(target);
			mob.setAiming(false);
			state = State.COOLDOWN;
			cooldown = COOLDOWN;
		}
	}
	private void shoot(EntityLivingBase target)
	{
		mob.playSound("immersiveengineering:railgun_fire", 1, .5f+.5f*mob.getRNG().nextFloat());
		Entity shot = ItemRailgun.fireProjectile(mob.worldObj, mob, new ItemStack(IEContent.itemMaterial, 1, EntityFusilier.STEEL_ROD));
		if(!(shot instanceof IProjectile))
			return;
		double x = target.posX-mob.posX, z = target.posZ-mob.posZ;
		double y = target.boundingBox.minY+target.height/3-shot.posY+Math.sqrt(x*x+z*z)*.2;
		((IProjectile)shot).setThrowableHeading(x, y, z, VELOCITY, 14-mob.worldObj.difficultySetting.getDifficultyId()*4);
	}
}
