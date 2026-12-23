package blusunrize.immersiveengineering.common.items.bullets;

import blusunrize.immersiveengineering.api.tool.BulletHandler.DamagingBullet;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershot;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershotHoming;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class HomingBullet extends DamagingBullet
{
	public HomingBullet()
	{
		super((shot, shooter, hit) -> IEDamageSources.causeHomingDamage(shot, shooter), IEBullets.damage("Homing"), IEBullets.CASING);
	}

	@Override
	public Entity getProjectile(EntityPlayer shooter, ItemStack cartridge, Entity projectile, boolean electro)
	{
		EntityRevolvershotHoming shot = new EntityRevolvershotHoming(projectile.worldObj);
		shot.replace((EntityRevolvershot)projectile);
		return shot;
	}
}
