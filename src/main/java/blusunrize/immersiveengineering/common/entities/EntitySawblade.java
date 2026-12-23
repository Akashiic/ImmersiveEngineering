package blusunrize.immersiveengineering.common.entities;

import java.util.HashSet;
import java.util.Set;

import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/** A blade from a railgun. It goes through some entities and can be picked up again. */
public class EntitySawblade extends EntityRailgunShot
{
	private static final int PIERCING = 3;

	private final Set<Integer> pierced = new HashSet<Integer>();

	public EntitySawblade(World world)
	{
		super(world);
	}
	public EntitySawblade(World world, EntityLivingBase living, float velocity, ItemStack ammo)
	{
		super(world, living, velocity, ammo);
	}

	public boolean isInGround()
	{
		return inGround;
	}
	@Override
	public double getGravity()
	{
		return .005;
	}
	@Override
	public int getMaxTicksInGround()
	{
		return 1200;
	}

	@Override
	protected boolean canHitEntity(Entity entity)
	{
		return !pierced.contains(entity.getEntityId())&&super.canHitEntity(entity);
	}
	@Override
	protected void onEntityPassed(Entity entity)
	{
		if(pierced.size() > PIERCING)
			setDead();
		else
			pierced.add(entity.getEntityId());
	}
	@Override
	public void onImpact(MovingObjectPosition mop)
	{
		if(worldObj.isRemote||getAmmo()==null)
			return;
		if(mop.entityHit!=null)
			mop.entityHit.attackEntityFrom(IEDamageSources.causeSawbladeDamage(this, getShooter()), (float)(12*Config.getDouble("railgun_damage_multiplier")));
		ItemStack ammo = getAmmo();
		if(ammo.attemptDamageItem(Math.round(ammo.getMaxDamage()*.05f), rand))
			setDead();
	}
}
