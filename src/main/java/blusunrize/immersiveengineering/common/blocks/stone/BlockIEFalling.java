package blusunrize.immersiveengineering.common.blocks.stone;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.BlockIECubes;

/** Slag gravel and grit sand: they fall, and make plants under water grow faster */
public class BlockIEFalling extends BlockIECubes
{
	public BlockIEFalling(String name, SoundType sound, Cube... cubes)
	{
		super(name, Material.sand, sound, cubes);
		this.setTickRandomly(true);
	}

	@Override
	public int tickRate(World world)
	{
		return 2;
	}
	@Override
	public void onBlockAdded(World world, int x, int y, int z)
	{
		super.onBlockAdded(world, x, y, z);
		world.scheduleBlockUpdate(x, y, z, this, tickRate(world));
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block block)
	{
		world.scheduleBlockUpdate(x, y, z, this, tickRate(world));
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand)
	{
		if(world.isRemote || fall(world, x, y, z))
			return;
		//Random and scheduled ticks look the same here; the few extra ones of placing a block don't matter
		int plant = y;
		while(world.getBlock(x, plant+1, z).getMaterial()==Material.water && world.getBlock(x, plant+1, z) instanceof IGrowable)
			plant++;
		if(plant!=y)
			world.getBlock(x, plant, z).updateTick(world, x, plant, z, rand);
	}

	private static boolean canFallTo(World world, int x, int y, int z)
	{
		return world.blockExists(x, y, z) && BlockFalling.func_149831_e(world, x, y, z);
	}
	private boolean fall(World world, int x, int y, int z)
	{
		if(!canFallTo(world, x, y-1, z))
			return false;
		int meta = world.getBlockMetadata(x, y, z);
		if(!BlockFalling.fallInstantly && world.checkChunksExist(x-32, y-32, z-32, x+32, y+32, z+32))
			world.spawnEntityInWorld(new EntityFallingBlock(world, x+.5, y+.5, z+.5, this, meta));
		else
		{
			world.setBlockToAir(x, y, z);
			while(canFallTo(world, x, y-1, z))
				y--;
			if(world.blockExists(x, y-1, z))
				world.setBlock(x, y, z, this, meta, 3);
		}
		return true;
	}
}
