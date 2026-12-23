package blusunrize.immersiveengineering.api.tool;

import java.util.HashMap;

import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.ComparableItemStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

/** What a railgun can shoot, and what that does */
public class RailgunHandler
{
	public static HashMap<ComparableItemStack, RailgunProjectileProperties> projectilePropertyMap = new HashMap<ComparableItemStack, RailgunProjectileProperties>();

	public static RailgunProjectileProperties registerProjectile(ComparableItemStack stack, RailgunProjectileProperties properties)
	{
		projectilePropertyMap.put(stack, properties);
		return properties;
	}
	/** @param stack with {@link OreDictionary#WILDCARD_VALUE} for all with this item */
	public static RailgunProjectileProperties registerProjectile(ItemStack stack, RailgunProjectileProperties properties)
	{
		return registerProjectile(ApiUtils.createComparableItemStack(stack), properties);
	}
	public static RailgunProjectileProperties registerProjectileProperties(ComparableItemStack stack, double damage, double gravity)
	{
		return registerProjectile(stack, new RailgunProjectileProperties(damage, gravity));
	}
	public static RailgunProjectileProperties registerProjectileProperties(ItemStack stack, double damage, double gravity)
	{
		return registerProjectile(stack, new RailgunProjectileProperties(damage, gravity));
	}
	public static RailgunProjectileProperties getProjectileProperties(ItemStack stack)
	{
		RailgunProjectileProperties properties = projectilePropertyMap.get(ApiUtils.createComparableItemStack(stack));
		return properties!=null?properties: projectilePropertyMap.get(new ComparableItemStack(new ItemStack(stack.getItem(), 1, OreDictionary.WILDCARD_VALUE)));
	}

	public static class RailgunProjectileProperties
	{
		public double damage;
		public double gravity;
		public int[][] colourMap = {{0x686868, 0xa4a4a4, 0xa4a4a4, 0xa4a4a4, 0x686868}};

		public RailgunProjectileProperties(double damage, double gravity)
		{
			this.damage = damage;
			this.gravity = gravity;
		}

		public RailgunProjectileProperties setColourMap(int[][] map)
		{
			this.colourMap = map;
			return this;
		}

		/**
		 * @param shooter can be null
		 * @param defaultProjectile what is shot normally
		 * @return what to shoot
		 */
		public Entity getProjectile(EntityPlayer shooter, ItemStack ammo, Entity defaultProjectile)
		{
			return defaultProjectile;
		}
		/** @param shooter can be null */
		public double getDamage(World world, Entity target, Entity shooter, Entity projectile)
		{
			return damage;
		}
		/**
		 * @param shooter can be null
		 * @return null for the normal one
		 */
		public DamageSource getDamageSource(World world, Entity target, Entity shooter, Entity projectile)
		{
			return null;
		}
		/** Is called for entities, after they were damaged, and blocks */
		public void onHitTarget(World world, MovingObjectPosition target, Entity shooter, Entity projectile)
		{
		}
		/** @return how likely it is that the projectile can't be picked up after hitting a block */
		public double getBreakChance(Entity shooter, ItemStack ammo)
		{
			return .25;
		}
		public boolean isValidForTurret()
		{
			return true;
		}

		/**
		 * @return true to cancel normal damage application
		 */
		public boolean overrideHitEntity(Entity entityHit, Entity shooter)
		{
			return false;
		}
	}
}
