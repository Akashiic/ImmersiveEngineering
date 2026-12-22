package blusunrize.immersiveengineering.common.blocks;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

/** A block that notices when a projectile hits it */
public interface IProjectileTarget
{
	void onProjectileHit(World world, int x, int y, int z, Entity projectile);

	static void hit(World world, int x, int y, int z, Entity projectile)
	{
		if(world.getBlock(x, y, z) instanceof IProjectileTarget)
			((IProjectileTarget)world.getBlock(x, y, z)).onProjectileHit(world, x, y, z, projectile);
	}
}
