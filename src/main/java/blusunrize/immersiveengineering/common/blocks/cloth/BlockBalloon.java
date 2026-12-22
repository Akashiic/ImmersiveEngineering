package blusunrize.immersiveengineering.common.blocks.cloth;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.IProjectileTarget;
import blusunrize.immersiveengineering.common.blocks.connectors.BlockConnector;
import blusunrize.immersiveengineering.common.blocks.devices.Placement;

public class BlockBalloon extends BlockConnector implements IProjectileTarget
{
	public BlockBalloon()
	{
		super("balloon", "balloon", Material.cloth, soundTypeCloth, .8f, .8f, TileEntityBalloon::new, Placement.NORTH);
		setLightLevel(13/15f);
		setLightOpacity(0);
	}
	@Override
	public void onFallenUpon(World world, int x, int y, int z, Entity entity, float distance)
	{
		entity.fallDistance = 0;
	}
	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity)
	{
		super.onEntityCollidedWithBlock(world, x, y, z, entity);
		//Arrows tell the block that they are stuck in, but also every other block that they are inside of
		if(entity instanceof EntityArrow && AxisAlignedBB.getBoundingBox(x+.075, y-.05, z+.075, x+.925, y+.9875, z+.925).isVecInside(Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ)))
			onProjectileHit(world, x, y, z, entity);
	}
	@Override
	public void onProjectileHit(World world, int x, int y, int z, Entity projectile)
	{
		if(world.isRemote)
			world.spawnParticle("largeexplode", x+.5, y+.5, z+.5, 0, .05, 0);
		else
		{
			world.playSoundEffect(x+.5, y+.5, z+.5, "fireworks.blast", 1.5f, .7f);
			world.setBlockToAir(x, y, z);
		}
	}
}
