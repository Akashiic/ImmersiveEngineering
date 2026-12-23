package blusunrize.immersiveengineering.common.entities.illager;

import blusunrize.immersiveengineering.common.items.ItemShield;
import blusunrize.immersiveengineering.common.util.ModernSound;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.Arrays;

/** An illager with the weapons of an engineer */
public abstract class EntityEngineerIllager extends EntityMob
{
	private static final int DATA_FLAGS = 13;
	private static final int AIMING = 1;
	private static final int SHIELD = 2;
	/** How long a shield has to be held up before it stops anything */
	private static final int RAISING_TIME = 5;
	private static final double STRAFING_SPEED = .25;

	private int shieldTime;
	private boolean strafes;
	private float strafingForward;
	private float strafingSideways;
	/** The attack on a village that brought this one, or null */
	private EngineerRaid raid;

	protected EntityEngineerIllager(World world)
	{
		super(world);
		setSize(.6f, 1.95f);
		getNavigator().setCanSwim(true);
		Arrays.fill(equipmentDropChances, 0);
		tasks.addTask(0, new EntityAISwimming(this));
		addAttack();
		tasks.addTask(4, new AIWalkToVillage(this));
		tasks.addTask(8, new EntityAIWander(this, .6));
		tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 15, 1));
		tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 15));
		targetTasks.addTask(1, new HurtByTarget(this));
		targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 3, true));
		targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityVillager.class, 3, false, false,
				entity -> !((EntityVillager)entity).isChild()));
		targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityIronGolem.class, 3, true));
	}

	/** Adds how it attacks to its tasks */
	protected abstract void addAttack();
	/** Puts its things in its hands */
	protected abstract void equip();
	/** @return the name of the canonical one */
	public abstract String getCanonicalName();
	/** @return what it holds in the left hand, or null */
	public ItemStack getShield()
	{
		return null;
	}
	/** Makes it stronger, for later waves */
	public void applyRaidBuffs()
	{
	}

	@Override
	protected void applyEntityAttributes()
	{
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(24);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.35);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32);
	}
	@Override
	protected void entityInit()
	{
		super.entityInit();
		dataWatcher.addObject(DATA_FLAGS, (byte)0);
	}
	@Override
	public net.minecraft.entity.IEntityLivingData onSpawnWithEgg(net.minecraft.entity.IEntityLivingData data)
	{
		equip();
		return super.onSpawnWithEgg(data);
	}
	@Override
	public boolean isAIEnabled()
	{
		return true;
	}

	private boolean getState(int flag)
	{
		return (dataWatcher.getWatchableObjectByte(DATA_FLAGS)&flag)!=0;
	}
	private void setState(int flag, boolean on)
	{
		int flags = dataWatcher.getWatchableObjectByte(DATA_FLAGS);
		dataWatcher.updateObject(DATA_FLAGS, (byte)(on?flags|flag: flags&~flag));
	}
	public boolean isAiming()
	{
		return getState(AIMING);
	}
	public void setAiming(boolean aiming)
	{
		if(isAiming()!=aiming)
			setState(AIMING, aiming);
	}
	public boolean isUsingShield()
	{
		return getState(SHIELD);
	}
	public void setUsingShield(boolean using)
	{
		setState(SHIELD, using);
		shieldTime = 0;
	}
	/** Takes down the shield for some seconds */
	public void disableShield()
	{
	}

	/** Moves around the target in this tick instead of along a path */
	public void strafe(float forward, float sideways)
	{
		strafes = true;
		strafingForward = forward;
		strafingSideways = sideways;
	}
	@Override
	public void moveEntityWithHeading(float sideways, float forward)
	{
		if(strafes&&!worldObj.isRemote)
		{
			strafes = false;
			setAIMoveSpeed((float)(STRAFING_SPEED*getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()));
			forward = strafingForward;
			sideways = strafingSideways;
			if(!canStandAt(forward, sideways))
			{
				forward = 1;
				sideways = 0;
			}
		}
		super.moveEntityWithHeading(sideways, forward);
	}
	/** @return whether there is ground where it would strafe to */
	private boolean canStandAt(float forward, float sideways)
	{
		float length = Math.max(.01f, MathHelper.sqrt_float(forward*forward+sideways*sideways));
		float sin = MathHelper.sin(rotationYaw*(float)Math.PI/180), cos = MathHelper.cos(rotationYaw*(float)Math.PI/180);
		int x = MathHelper.floor_double(posX+(sideways*cos-forward*sin)/length*.6);
		int z = MathHelper.floor_double(posZ+(forward*cos+sideways*sin)/length*.6);
		int y = MathHelper.floor_double(boundingBox.minY+.5);
		for(int i = 1; i <= 2; i++)
		{
			Block ground = worldObj.getBlock(x, y-i, z);
			if(ground.getMaterial().isSolid())
				return true;
			if(ground.getMaterial().isLiquid())
				return false;
		}
		return false;
	}

	@Override
	public void onLivingUpdate()
	{
		if(isUsingShield())
			shieldTime++;
		super.onLivingUpdate();
	}
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount)
	{
		if(!worldObj.isRemote&&amount > 0&&isUsingShield()&&shieldTime >= RAISING_TIME&&ItemShield.isInFront(this, source))
		{
			playSound(ModernSound.SHIELD_BLOCK.getName(), 1, .8f+rand.nextFloat()*.4f);
			Entity attacker = source.getSourceOfDamage();
			if(attacker instanceof EntityLivingBase)
			{
				EntityLivingBase living = (EntityLivingBase)attacker;
				living.knockBack(this, 0, posX-living.posX, posZ-living.posZ);
				if(living.getHeldItem()!=null&&living.getHeldItem().getItem() instanceof ItemAxe)
					disableShield();
			}
			return false;
		}
		return super.attackEntityFrom(source, amount);
	}

	public void setRaid(EngineerRaid raid)
	{
		this.raid = raid;
	}
	public EngineerRaid getRaid()
	{
		return raid!=null&&raid.isOver()?null: raid;
	}
	@Override
	protected boolean canDespawn()
	{
		return getRaid()==null;
	}

	@Override
	public String getCommandSenderName()
	{
		return hasCustomNameTag()?getCustomNameTag(): StatCollector.translateToLocal("entity.immersiveengineering."+getCanonicalName());
	}
	@Override
	protected String getHurtSound()
	{
		return getDeathSound();
	}

	/** Drops one of the things, like the canonical ones do if a player killed them */
	protected void drop(ItemStack stack, int amount)
	{
		if(stack==null||amount <= 0)
			return;
		stack = stack.copy();
		stack.stackSize = amount;
		entityDropItem(stack, 0);
	}
	/** @return how many emeralds there are with the enchantment of the weapon */
	protected int addLooting(int amount, int looting)
	{
		return amount+Math.round(rand.nextFloat()*looting);
	}

	/** Attacks who hurts it with its friends, but never another engineer */
	private static class HurtByTarget extends EntityAIHurtByTarget
	{
		private final EntityCreature owner;

		HurtByTarget(EntityCreature owner)
		{
			super(owner, true);
			this.owner = owner;
		}
		@Override
		public boolean shouldExecute()
		{
			return !(owner.getAITarget() instanceof EntityEngineerIllager)&&super.shouldExecute();
		}
	}
}
