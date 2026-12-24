package blusunrize.immersiveengineering.common.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.BlockMetalDecoration;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The scaffoldings with a grate on top; the other kinds are in {@link BlockMetalDecoration} */
public class BlockIEScaffolding extends BlockIECubes
{
	public BlockIEScaffolding()
	{
		super("scaffolding", Material.iron, Block.soundTypeMetal,
				new Cube("steelGrate", 3, 15, "metal_decoration/steel_scaffolding", "metal_decoration/steel_scaffolding_top_grate_top", "metal_decoration/steel_scaffolding"),
				new Cube("aluminumGrate", 3, 15, "metal_decoration/aluminum_scaffolding", "metal_decoration/aluminum_scaffolding_top_grate_top", "metal_decoration/aluminum_scaffolding"));
		setGlass(false);
	}

	@Override
	public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side)
	{
		return true;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side)
	{
		return !isScaffolding(world, x, y, z) && super.shouldSideBeRendered(world, x, y, z, side);
	}
	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z)
	{
		return AxisAlignedBB.getBoundingBox(x+.0625, y, z+.0625, x+.9375, y+1, z+.9375);
	}
	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity)
	{
		climb(entity);
	}

	/** Whether faces between scaffoldings stay hidden here */
	public static boolean isScaffolding(IBlockAccess world, int x, int y, int z)
	{
		Block block = world.getBlock(x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		if(block==IEContent.blockMetalDecoration)
			return meta==BlockMetalDecoration.META_scaffolding||meta==BlockMetalDecoration.META_scaffolding2
					||meta==BlockMetalDecoration.META_aluminiumScaffolding||meta==BlockMetalDecoration.META_aluminiumScaffolding2;
		return block instanceof BlockIEScaffolding || block==IEContent.blockWoodenDecoration&&meta==5;
	}

	/** Lets an entity that touches the side of a block climb it like a ladder */
	public static void climb(Entity entity)
	{
		entity.motionX = MathHelper.clamp_double(entity.motionX, -.15, .15);
		entity.motionZ = MathHelper.clamp_double(entity.motionZ, -.15, .15);
		entity.fallDistance = 0;
		if(entity.motionY<-.15)
			entity.motionY = -.15;
		if(entity.motionY<0 && entity instanceof EntityPlayer && entity.isSneaking())
			entity.motionY = .05;
		else if(entity.isCollidedHorizontally)
			entity.motionY = .2;
	}
}
