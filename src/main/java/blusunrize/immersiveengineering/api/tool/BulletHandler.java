package blusunrize.immersiveengineering.api.tool;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Registry of everything a revolver can shoot. What makes one cartridge different from another of its type, such as
 * its potion or colour, is in the NBT of the cartridge, so all methods get that stack.
 */
public class BulletHandler
{
	private static final Map<String, IBullet> REGISTRY = new LinkedHashMap<String, IBullet>();
	private static final Map<String, ItemStack> STACKS = new HashMap<String, ItemStack>();
	public static ItemStack emptyCasing;
	public static ItemStack emptyShell;

	public static void registerBullet(String name, IBullet bullet)
	{
		REGISTRY.put(name, bullet);
	}
	public static IBullet getBullet(String name)
	{
		return REGISTRY.get(name);
	}
	public static String findRegistryName(IBullet bullet)
	{
		for(Map.Entry<String, IBullet> entry : REGISTRY.entrySet())
			if(entry.getValue()==bullet)
				return entry.getKey();
		return null;
	}
	public static Set<String> getAllKeys()
	{
		return REGISTRY.keySet();
	}
	/** Says which item is the cartridge of a bullet */
	public static void registerBulletStack(String name, ItemStack stack)
	{
		STACKS.put(name, stack);
	}
	/** @return a cartridge of that bullet, or null if it has none */
	public static ItemStack getBulletStack(String name)
	{
		ItemStack stack = STACKS.get(name);
		return stack==null?null: stack.copy();
	}
	/** @return the bullet in a cartridge, or null for everything else, spent casings included */
	public static IBullet getBullet(ItemStack stack)
	{
		return stack!=null&&stack.getItem() instanceof IBulletItem?((IBulletItem)stack.getItem()).getBullet(stack): null;
	}

	/** An item that fits in the chambers of a revolver */
	public interface IBulletItem
	{
		/** @return what the cartridge shoots, or null if it is spent */
		IBullet getBullet(ItemStack stack);
	}

	public interface IBullet
	{
		/** @return whether there is an item for this bullet */
		default boolean isProperCartridge()
		{
			return true;
		}
		default String getTranslationKey(ItemStack cartridge, String baseName)
		{
			return baseName;
		}
		default int getProjectileCount(EntityLivingBase shooter)
		{
			return 1;
		}
		/**
		 * @param shooter    null for turrets
		 * @param projectile the usual projectile, already in place and moving
		 * @return what is put in the world instead of it, or the same
		 */
		default Entity getProjectile(EntityLivingBase shooter, ItemStack cartridge, Entity projectile, boolean electro)
		{
			return projectile;
		}
		/** Called on the server only */
		void onHitTarget(World world, MovingObjectPosition target, Entity shooter, Entity projectile, boolean headshot, ItemStack cartridge);
		/** @return what is left after shooting */
		ItemStack getCasing(ItemStack cartridge);
		/** @return the sound of the shot, or null for the usual one */
		default String getSound()
		{
			return null;
		}
		default void addTooltip(ItemStack cartridge, EntityPlayer player, List<String> list, boolean advanced)
		{
		}
		default int getColour(ItemStack cartridge, int layer)
		{
			return 0xffffff;
		}
		default boolean isValidForTurret()
		{
			return false;
		}
	}

	/** A bullet that hurts what it hits */
	public static class DamagingBullet implements IBullet
	{
		private final DamageSourceProvider damageSource;
		private final DoubleSupplier damage;
		private final boolean resetHurt;
		private final boolean setFire;
		private final Supplier<ItemStack> casing;

		public DamagingBullet(DamageSourceProvider damageSource, DoubleSupplier damage, Supplier<ItemStack> casing)
		{
			this(damageSource, damage, false, false, casing);
		}
		public DamagingBullet(DamageSourceProvider damageSource, DoubleSupplier damage, boolean resetHurt, boolean setFire, Supplier<ItemStack> casing)
		{
			this.damageSource = damageSource;
			this.damage = damage;
			this.resetHurt = resetHurt;
			this.setFire = setFire;
			this.casing = casing;
		}

		protected float getDamage(Entity hit, boolean headshot)
		{
			return (float)(damage.getAsDouble()*(headshot?1.5: 1));
		}
		@Override
		public void onHitTarget(World world, MovingObjectPosition target, Entity shooter, Entity projectile, boolean headshot, ItemStack cartridge)
		{
			Entity hit = target.entityHit;
			if(world.isRemote||hit==null||damageSource==null)
				return;
			if(hit.attackEntityFrom(damageSource.getSource(projectile, shooter, hit), getDamage(hit, headshot)))
			{
				if(resetHurt)
					hit.hurtResistantTime = 0;
				if(setFire)
					hit.setFire(3);
			}
		}
		@Override
		public ItemStack getCasing(ItemStack cartridge)
		{
			return casing.get().copy();
		}
		@Override
		public boolean isValidForTurret()
		{
			return true;
		}

		public interface DamageSourceProvider
		{
			DamageSource getSource(Entity projectile, Entity shooter, Entity hit);
		}
	}
}
