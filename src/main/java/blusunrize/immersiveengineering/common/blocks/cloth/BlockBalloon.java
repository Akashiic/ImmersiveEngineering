package blusunrize.immersiveengineering.common.blocks.cloth;

import blusunrize.immersiveengineering.common.util.ShaderEffects;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseBalloon;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.client.canon.CanonQuad;
import net.minecraft.world.IBlockAccess;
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
	/** Shaders are drawn with the see-through blocks, the balloon itself is not */
	@Override
	public int getRenderBlockPass()
	{
		return 1;
	}
	@Override
	public boolean canRenderInPass(int pass)
	{
		return true;
	}
	@Override
	public int getTint(IBlockAccess world, int x, int y, int z, int index, String part)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		return index>=CanonQuad.LAYERS&&tile instanceof TileEntityBalloon?((TileEntityBalloon)tile).getLayerColour(index-CanonQuad.LAYERS): super.getTint(world, x, y, z, index, part);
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
			TileEntityDevice tile = getTile(world, x, y, z);
			if(tile instanceof TileEntityBalloon)
				ShaderEffects.show(world, ((TileEntityBalloon)tile).getShader(), ShaderCaseBalloon.TYPE, Vec3.createVectorHelper(projectile.posX, projectile.posY, projectile.posZ), Vec3.createVectorHelper(0, 0, 0), .375f);
			world.setBlockToAir(x, y, z);
		}
	}
}
