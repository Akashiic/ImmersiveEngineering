package blusunrize.immersiveengineering.common.entities.illager;

import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.common.items.ItemRevolver;
import net.minecraft.item.ItemStack;

/** Shoots some bullets, and loads them again behind the shield */
public class AIRevolverAttack extends AIShieldCombat<EntityCommando>
{
	private int bulletCount = 0;
	private int maxBullets;

	public AIRevolverAttack(EntityCommando mob, float radius, int maxBullets)
	{
		super(mob, radius, new int[]{120, 180}, new int[]{20, 40});
		this.maxBullets = maxBullets;
	}
	public void setMaxBullets(int maxBullets)
	{
		this.maxBullets = maxBullets;
	}

	@Override
	protected boolean isHoldingWeapon()
	{
		return mob.getHeldItem()!=null&&mob.getHeldItem().getItem() instanceof ItemRevolver;
	}
	@Override
	public void updateTask()
	{
		super.updateTask();
		if(state==State.STRAFE&&bulletCount > 0&&mob.ticksExisted%20==0&&--bulletCount==0)
			mob.playSound("immersiveengineering:revolver_reload", 1, 1);
	}
	@Override
	protected boolean performAttack()
	{
		ItemStack ammo = mob.getRevolverAmmo();
		ItemRevolver.fireProjectile(mob.worldObj, mob, mob.getHeldItem(), BulletHandler.getBullet(ammo), ammo);
		return ++bulletCount >= maxBullets;
	}
}
