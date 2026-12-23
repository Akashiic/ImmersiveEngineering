package blusunrize.immersiveengineering.common.entities.illager;

import blusunrize.immersiveengineering.common.util.ModernSound;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

import java.util.Random;

/** Walks around the target behind a shield, and puts the shield down to attack from time to time */
public abstract class AIShieldCombat<T extends EntityEngineerIllager> extends EntityAIBase
{
	protected enum State
	{
		APPROACH, STRAFE, ATTACK, SHIELD_COOLDOWN
	}

	private static final int DISABLED_TIME = 100;
	private static final int PATH_INTERVAL = 10;

	protected final T mob;
	protected State state = State.APPROACH;
	private final float radiusSqr;
	/** The shortest and longest time between two series of attacks */
	private final int[] phaseInterval;
	/** The shortest and longest time between two attacks */
	private final int[] attackInterval;
	private int shieldCooldown = 0;
	private int attackTime = -1;
	private int seeTime;
	private int pathTime;
	private boolean clockwise;
	private boolean backwards;
	private int strafingTime = -1;

	protected AIShieldCombat(T mob, float radius, int[] phaseInterval, int[] attackInterval)
	{
		this.mob = mob;
		this.radiusSqr = radius*radius;
		this.phaseInterval = phaseInterval;
		this.attackInterval = attackInterval;
		setMutexBits(3);
	}

	protected abstract boolean isHoldingWeapon();
	/** @return whether the series of attacks is over */
	protected abstract boolean performAttack();

	private int getTime(int[] interval)
	{
		Random random = mob.getRNG();
		return interval[0]+random.nextInt(interval[1]-interval[0]);
	}

	@Override
	public boolean shouldExecute()
	{
		return isHoldingWeapon()&&mob.getAttackTarget()!=null&&mob.getAttackTarget().isEntityAlive();
	}
	@Override
	public void startExecuting()
	{
		state = State.APPROACH;
		attackTime = getTime(phaseInterval);
		shieldCooldown = 0;
		pathTime = 0;
	}
	@Override
	public void resetTask()
	{
		seeTime = 0;
		attackTime = -1;
		mob.setUsingShield(false);
		mob.setAiming(false);
	}

	private void raiseShield()
	{
		if(shieldCooldown <= 0)
			mob.setUsingShield(true);
	}
	public void disableShield()
	{
		if(state!=State.STRAFE)
			return;
		mob.setUsingShield(false);
		shieldCooldown = DISABLED_TIME;
		state = State.SHIELD_COOLDOWN;
		mob.playSound(ModernSound.SHIELD_BREAK.getName(), .8f, .8f+mob.getRNG().nextFloat()*.4f);
	}

	@Override
	public void updateTask()
	{
		EntityLivingBase target = mob.getAttackTarget();
		if(target==null)
			return;
		double distance = mob.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ);
		boolean sees = mob.getEntitySenses().canSee(target);
		if(sees!=seeTime > 0)
			seeTime = 0;
		seeTime += sees?1: -1;
		if(distance <= radiusSqr&&seeTime >= 20)
		{
			mob.getNavigator().clearPathEntity();
			pathTime = 0;
			strafingTime++;
			if(state==State.APPROACH)
			{
				state = State.STRAFE;
				raiseShield();
			}
		}
		else
		{
			if(--pathTime <= 0)
			{
				pathTime = PATH_INTERVAL;
				mob.getNavigator().tryMoveToEntityLiving(target, 1);
			}
			strafingTime = -1;
			if(state==State.STRAFE)
				state = State.APPROACH;
		}
		strafe(target, distance);

		if(state==State.SHIELD_COOLDOWN&&--shieldCooldown <= 0)
		{
			state = State.STRAFE;
			raiseShield();
		}
		if(--attackTime <= 0&&seeTime >= -60)
		{
			if(state==State.STRAFE)
			{
				state = State.ATTACK;
				attackTime = getTime(attackInterval);
				mob.setUsingShield(false);
			}
			else if(state==State.ATTACK)
			{
				if(!performAttack())
					attackTime = getTime(attackInterval);
				else
				{
					state = State.STRAFE;
					attackTime = getTime(phaseInterval);
					raiseShield();
				}
			}
		}
		mob.setAiming(state==State.ATTACK);
	}
	private void strafe(EntityLivingBase target, double distance)
	{
		float speed = mob.isUsingShield()?.15f: .5f;
		if(strafingTime >= 20)
		{
			if(mob.getRNG().nextFloat() < .3f)
				clockwise = !clockwise;
			if(mob.getRNG().nextFloat() < .3f)
				backwards = !backwards;
			strafingTime = 0;
		}
		if(strafingTime > -1)
		{
			if(distance > radiusSqr*.75f)
				backwards = false;
			else if(distance < radiusSqr*.25f)
				backwards = true;
			mob.strafe(backwards?-speed: speed, clockwise?speed: -speed);
			mob.faceEntity(target, 30, 30);
		}
		mob.getLookHelper().setLookPositionWithEntity(target, 30, 30);
	}
}
