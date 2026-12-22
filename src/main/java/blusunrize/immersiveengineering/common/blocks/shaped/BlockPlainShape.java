package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;
import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** A block that fills its space from the ground to some height */
public class BlockPlainShape extends BlockIEShaped
{
	private final double height;

	/** @param height in blocks */
	public BlockPlainShape(String name, String canonId, Material material, SoundType sound, float hardness, float resistance, double height)
	{
		super(name, canonId, material, sound, hardness, resistance);
		this.height = height;
		if(height>=1)
			this.setLightOpacity(255);
		this.setMetaToolNotRequired(0);
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		boxes.add(box(0, 0, 0, 1, height, 1));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "";
	}
	@Override
	public boolean isOpaqueCube()
	{
		return height>=1;
	}
	@Override
	public boolean renderAsNormalBlock()
	{
		return height>=1;
	}

	/** Entities land softly on it */
	public static class Cushion extends BlockPlainShape
	{
		public Cushion()
		{
			super("cushion", "cushion", Material.cloth, soundTypeCloth, .8f, .8f, 1);
		}

		@Override
		public void onFallenUpon(World world, int x, int y, int z, Entity entity, float distance)
		{
			entity.fallDistance = 0;
		}
	}

	/** Set by the chemthrower; leaves nothing behind when it is broken */
	public static class SprayedConcrete extends BlockPlainShape
	{
		public SprayedConcrete()
		{
			super("concreteSprayed", "concrete_sprayed", Material.rock, soundTypeStone, .2f, 1, 1);
			this.setLightOpacity(0);
		}

		@Override
		public boolean isOpaqueCube()
		{
			return false;
		}
		@Override
		public boolean renderAsNormalBlock()
		{
			return false;
		}
		@Override
		public Item getItemDropped(int meta, Random rand, int fortune)
		{
			return null;
		}
	}
}
