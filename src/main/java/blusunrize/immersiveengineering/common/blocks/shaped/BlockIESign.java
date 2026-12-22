package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.Random;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockWall;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * A sign or a hanging sign, in one of its two places.
 * Metadata: on the wall, the side it faces; else its turn in 16ths
 */
public class BlockIESign extends BlockSign
{
	public final String metal;
	public final boolean hanging;
	public final boolean onWall;
	private Item item;

	/** @param texture among the entity textures for signs */
	public BlockIESign(String name, String texture, boolean hanging, boolean onWall, boolean wood)
	{
		super(TileEntityIESign.class, !onWall);
		this.metal = texture;
		this.hanging = hanging;
		this.onWall = onWall;
		this.setBlockName("ImmersiveEngineering."+name);
		this.setStepSound(wood?soundTypeWood: soundTypeMetal);
		this.setHardness(wood?1: 3);
		//The game takes three fifths of it
		this.setResistance(wood?1/.6f: 3/.6f);
		GameRegistry.registerBlock(this, null, name);
	}
	void setItem(Item item)
	{
		this.item = item;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z)
	{
		int meta = world.getBlockMetadata(x, y, z);
		if(!hanging)
		{
			super.setBlockBoundsBasedOnState(world, x, y, z);
			return;
		}
		if(onWall)
		{
			//With the plank that holds it
			if(meta<4)
				this.setBlockBounds(0, 0, .375f, 1, 1, .625f);
			else
				this.setBlockBounds(.375f, 0, 0, .625f, 1, 1);
		}
		else if(meta%8==0)
			this.setBlockBounds(.0625f, 0, .4375f, .9375f, .625f, .5625f);
		else if(meta%8==4)
			this.setBlockBounds(.4375f, 0, .0625f, .5625f, .625f, .9375f);
		else
			this.setBlockBounds(.1875f, 0, .1875f, .8125f, 1, .8125f);
	}
	/** One can stand on the plank of a hanging sign on the wall */
	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z)
	{
		if(!hanging || !onWall)
			return null;
		return world.getBlockMetadata(x, y, z)<4?AxisAlignedBB.getBoundingBox(x, y+.875, z+.375, x+1, y+1, z+.625): AxisAlignedBB.getBoundingBox(x+.375, y+.875, z, x+.625, y+1, z+1);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor)
	{
		if(!hanging)
		{
			super.onNeighborBlockChange(world, x, y, z, neighbor);
			return;
		}
		if(!onWall && !canHangBelow(world, x, y+1, z))
		{
			this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
			world.setBlockToAir(x, y, z);
		}
	}
	public static boolean canHangBelow(World world, int x, int y, int z)
	{
		Block block = world.getBlock(x, y, z);
		return block instanceof BlockIESign&&((BlockIESign)block).hanging || block instanceof BlockFence || block instanceof BlockWall
				|| block.isSideSolid(world, x, y, z, ForgeDirection.DOWN);
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune)
	{
		return item;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public Item getItem(World world, int x, int y, int z)
	{
		return item;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister register)
	{
		this.blockIcon = register.registerIcon("immersiveengineering:"+(metal.equals("treated_wood")?"treatedWood": metal.equals("steel")?"storage_Steel": "storage_Aluminum"));
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta)
	{
		return blockIcon;
	}
}
