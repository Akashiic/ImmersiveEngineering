package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.api.ComparableItemStack;
import blusunrize.immersiveengineering.api.tool.RailgunHandler;
import blusunrize.immersiveengineering.api.tool.RailgunHandler.RailgunProjectileProperties;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.entities.EntitySawblade;
import blusunrize.immersiveengineering.common.util.IEPotions;
import blusunrize.immersiveengineering.common.util.Lib;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

/** What the railgun of this mod shoots */
public class RailgunProjectiles
{
	public static void register()
	{
		int[][] iron = {{0xd8d8d8, 0xd8d8d8, 0xd8d8d8, 0xa8a8a8, 0x686868, 0x686868}};
		RailgunHandler.registerProjectileProperties(new ComparableItemStack("stickIron"), 16, 1.25).setColourMap(iron);
		RailgunHandler.registerProjectileProperties(new ComparableItemStack("stickAluminum"), 10, 1.05).setColourMap(iron);
		RailgunHandler.registerProjectileProperties(new ComparableItemStack("stickSteel"), 24, 1.25)
				.setColourMap(new int[][]{{0xb4b4b4, 0xb4b4b4, 0xb4b4b4, 0x7a7a7a, 0x555555, 0x555555}});
		RailgunHandler.registerProjectileProperties(new ComparableItemStack("stickNetherite"), 30, 1.25)
				.setColourMap(new int[][]{{0x5a575a, 0x484548, 0x484548, 0x3c3232, 0x31292a, 0x31292a}});
		RailgunHandler.registerProjectileProperties(new ItemStack(IEContent.itemGraphiteElectrode, 1, OreDictionary.WILDCARD_VALUE), 30, .9)
				.setColourMap(new int[][]{{0x242424, 0x242424, 0x242424, 0x171717, 0x171717, 0x0a0a0a}});
		RailgunHandler.registerProjectile(new ItemStack(Items.blaze_rod), new BlazeRod())
				.setColourMap(new int[][]{{0xfff32d, 0xffc100, 0xb36b19, 0xbf5a00, 0xbf5a00, 0x953300}});
		Item endRod = GameRegistry.findItem("etfuturum", "end_rod");
		if(endRod!=null)
			RailgunHandler.registerProjectile(new ItemStack(endRod), new EndRod())
					.setColourMap(new int[][]{{0xf6e2cd, 0xfff6e6, 0xffffff, 0xfff6f6, 0xf6e2cd, 0x736565}});
		RailgunHandler.registerProjectile(new ItemStack(IEContent.itemSawblade, 1, OreDictionary.WILDCARD_VALUE), new Sawblade());
		RailgunHandler.registerProjectile(new ItemStack(Items.ender_pearl), new EnderPearl());
	}

	private static class BlazeRod extends RailgunProjectileProperties
	{
		BlazeRod()
		{
			super(10, 1.05);
		}
		@Override
		public void onHitTarget(World world, MovingObjectPosition target, Entity shooter, Entity projectile)
		{
			if(target.entityHit!=null)
				target.entityHit.setFire(5);
		}
		@Override
		public double getBreakChance(Entity shooter, ItemStack ammo)
		{
			return 1;
		}
	}

	private static class EndRod extends RailgunProjectileProperties
	{
		EndRod()
		{
			super(10, 1.05);
		}
		@Override
		public double getDamage(World world, Entity target, Entity shooter, Entity projectile)
		{
			return target instanceof EntityEnderman?2*damage: damage;
		}
		@Override
		public DamageSource getDamageSource(World world, Entity target, Entity shooter, Entity projectile)
		{
			if(!(target instanceof EntityEnderman))
				return null;
			//Endermen dodge everything that says it is a projectile
			((EntityEnderman)target).addPotionEffect(new PotionEffect(IEPotions.stunned.id, 200));
			return (shooter==null?new DamageSource(Lib.DMG_Railgun): new EntityDamageSource(Lib.DMG_Railgun, shooter)).setDamageBypassesArmor();
		}
	}

	private static class Sawblade extends RailgunProjectileProperties
	{
		Sawblade()
		{
			super(12, 1);
		}
		@Override
		public Entity getProjectile(EntityPlayer shooter, ItemStack ammo, Entity defaultProjectile)
		{
			return shooter==null?defaultProjectile: new EntitySawblade(defaultProjectile.worldObj, shooter, 20, ammo);
		}
		@Override
		public boolean isValidForTurret()
		{
			return false;
		}
	}

	private static class EnderPearl extends RailgunProjectileProperties
	{
		EnderPearl()
		{
			super(0, 1);
		}
		@Override
		public Entity getProjectile(EntityPlayer shooter, ItemStack ammo, Entity defaultProjectile)
		{
			if(shooter==null)
				return defaultProjectile;
			EntityEnderPearl pearl = new EntityEnderPearl(shooter.worldObj, shooter);
			Vec3 look = shooter.getLookVec();
			pearl.setThrowableHeading(look.xCoord, look.yCoord, look.zCoord, 2.5f, 0);
			return pearl;
		}
		@Override
		public boolean isValidForTurret()
		{
			return false;
		}
	}
}
