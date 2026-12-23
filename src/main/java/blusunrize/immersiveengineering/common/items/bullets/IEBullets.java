package blusunrize.immersiveengineering.common.items.bullets;

import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.api.tool.BulletHandler.DamagingBullet;
import blusunrize.immersiveengineering.api.tool.ShieldDisablingHandler;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershot;
import blusunrize.immersiveengineering.common.util.IEDamageSources;

public class IEBullets
{
	public static final String CASULL = "casull";
	public static final String ARMOR_PIERCING = "armor_piercing";
	public static final String BUCKSHOT = "buckshot";
	public static final String HIGH_EXPLOSIVE = "he";
	public static final String SILVER = "silver";
	public static final String DRAGONS_BREATH = "dragons_breath";
	public static final String POTION = "potion";
	public static final String FLARE = "flare";
	public static final String FIREWORK = "firework";
	public static final String HOMING = "homing";
	public static final String WOLFPACK = "wolfpack";
	public static final String WOLFPACK_PART = "wolfpack_part";

	static final Supplier<ItemStack> CASING = () -> BulletHandler.emptyCasing;
	static final Supplier<ItemStack> SHELL = () -> BulletHandler.emptyShell;
	static final String THUMP = "immersiveengineering:revolver_fire_thump";

	static DoubleSupplier damage(String key)
	{
		return () -> Config.getDouble("BulletDamage-"+key);
	}

	public static void init()
	{
		BulletHandler.registerBullet(CASULL, new DamagingBullet(
				(shot, shooter, hit) -> IEDamageSources.causeCasullDamage(shot, shooter), damage("Casull"), CASING));
		BulletHandler.registerBullet(ARMOR_PIERCING, new DamagingBullet(
				(shot, shooter, hit) -> IEDamageSources.causePiercingDamage(shot, shooter), damage("AP"), CASING));
		BulletHandler.registerBullet(BUCKSHOT, new DamagingBullet(
				(shot, shooter, hit) -> IEDamageSources.causeBuckshotDamage(shot, shooter), damage("Buck"), true, false, SHELL)
		{
			@Override
			public int getProjectileCount(EntityLivingBase shooter)
			{
				return 10;
			}
			@Override
			public void onHitTarget(World world, MovingObjectPosition target, Entity shooter, Entity projectile, boolean headshot, ItemStack cartridge)
			{
				super.onHitTarget(world, target, shooter, projectile, headshot, cartridge);
				if(!world.isRemote&&target.entityHit instanceof EntityLivingBase&&world.rand.nextFloat() < .15f)
					ShieldDisablingHandler.attemptDisabling((EntityLivingBase)target.entityHit);
			}
		});
		BulletHandler.registerBullet(HIGH_EXPLOSIVE, new DamagingBullet(null, () -> 0, SHELL)
		{
			@Override
			public void onHitTarget(World world, MovingObjectPosition target, Entity shooter, Entity projectile, boolean headshot, ItemStack cartridge)
			{
				world.createExplosion(shooter, projectile.posX, projectile.posY, projectile.posZ, 2, world.getGameRules().getGameRuleBooleanValue("mobGriefing"));
			}
			@Override
			public Entity getProjectile(EntityLivingBase shooter, ItemStack cartridge, Entity projectile, boolean electro)
			{
				if(projectile instanceof EntityRevolvershot)
				{
					((EntityRevolvershot)projectile).gravity = .05f;
					((EntityRevolvershot)projectile).movementDecay = .9f;
				}
				return projectile;
			}
			@Override
			public String getSound()
			{
				return THUMP;
			}
		});
		BulletHandler.registerBullet(SILVER, new DamagingBullet(
				(shot, shooter, hit) -> IEDamageSources.causeSilverDamage(shot, shooter), damage("Silver"), CASING)
		{
			@Override
			protected float getDamage(Entity hit, boolean headshot)
			{
				float damage = super.getDamage(hit, headshot);
				return hit instanceof EntityLivingBase&&((EntityLivingBase)hit).isEntityUndead()?damage*1.5f: damage;
			}
		});
		BulletHandler.registerBullet(DRAGONS_BREATH, new DamagingBullet(
				(shot, shooter, hit) -> IEDamageSources.causeDragonsbreathDamage(shot, shooter), damage("Dragon"), true, true, SHELL)
		{
			@Override
			public int getProjectileCount(EntityLivingBase shooter)
			{
				return 30;
			}
			@Override
			public Entity getProjectile(EntityLivingBase shooter, ItemStack cartridge, Entity projectile, boolean electro)
			{
				((EntityRevolvershot)projectile).setTickLimit(10);
				projectile.setFire(3);
				return projectile;
			}
		});
		BulletHandler.registerBullet(POTION, new PotionBullet());
		BulletHandler.registerBullet(FLARE, new FlareBullet());
		BulletHandler.registerBullet(FIREWORK, new FireworkBullet());
		BulletHandler.registerBullet(HOMING, new HomingBullet());
		BulletHandler.registerBullet(WOLFPACK, new WolfpackBullet());
		BulletHandler.registerBullet(WOLFPACK_PART, new DamagingBullet(
				(shot, shooter, hit) -> IEDamageSources.causeWolfpackDamage(shot, shooter), damage("WolfpackPart"), CASING)
		{
			@Override
			public boolean isProperCartridge()
			{
				return false;
			}
		});
	}
}
