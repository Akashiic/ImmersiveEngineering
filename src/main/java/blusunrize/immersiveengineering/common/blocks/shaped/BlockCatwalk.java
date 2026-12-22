package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.util.Utils;

/** A walkway with a railing on each side that a hammer puts up; the metadata has a bit for each: north, south, west, east */
public class BlockCatwalk extends BlockIEShaped
{
	/** What a dye makes of text since 1.14, by our damage values */
	private static final int[] TEXT_COLOURS = {0x000000, 0xff0000, 0x00ff00, 0x8b4513, 0x0000ff, 0xa020f0, 0x00ffff, 0xd3d3d3,
			0x808080, 0xff69b4, 0xbfff00, 0xffff00, 0x9ac0cd, 0xff00ff, 0xff681f, 0xffffff};
	private static final int WHITE = 15;

	protected final boolean dyeable;

	public BlockCatwalk(String name, String canonId, Material material, SoundType sound, float hardness, float resistance)
	{
		super(name, canonId, material, sound, hardness, resistance);
		this.dyeable = material==Material.iron;
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		double height = collision?1.625: 1;
		boxes.add(box(0, 0, 0, 1, .125, 1));
		for(int side=2; side<6; side++)
			if((meta>>side-2&1)==1)
				boxes.add(turn(box(0, .125, 0, 1, height, .0625), side));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "north="+((meta&1)!=0)+",south="+((meta&2)!=0)+",west="+((meta&4)!=0)+",east="+((meta&8)!=0);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(player.isSneaking() && Utils.isHammer(player.getCurrentEquippedItem()))
		{
			if(!world.isRemote)
				world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z)^getRailing(world.getBlockMetadata(x, y, z), hitX-.5f, hitZ-.5f), 3);
			return true;
		}
		int dye = Utils.getDye(player.getCurrentEquippedItem());
		if(dyeable && dye>=0)
		{
			TileEntityShaped tile = TileEntityShaped.get(world, x, y, z);
			if(!world.isRemote && tile!=null)
				tile.set(dye, false);
			return true;
		}
		return false;
	}
	/** The bit of the railing that is closest to a point */
	protected int getRailing(int meta, float x, float z)
	{
		return x*x>z*z?(x<0?4: 8): z<0?1: 2;
	}

	@Override
	public int getTint(IBlockAccess world, int x, int y, int z, int index, String part)
	{
		TileEntityShaped tile = dyeable&&index==1?TileEntityShaped.get(world, x, y, z): null;
		return tile==null?0xffffff: TEXT_COLOURS[tile.value&15];
	}
	@Override
	public boolean hasTileEntity(int meta)
	{
		return dyeable;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		if(!dyeable)
			return null;
		TileEntityShaped tile = new TileEntityShaped();
		tile.value = WHITE;
		return tile;
	}

	@Override
	public boolean rotateBlock(World world, int x, int y, int z, net.minecraftforge.common.util.ForgeDirection axis)
	{
		int meta = world.getBlockMetadata(x, y, z);
		int turned = 0;
		for(int side=2; side<6; side++)
			if((meta>>side-2&1)==1)
				turned |= 1<<clockwise(side)-2;
		return world.setBlockMetadataWithNotify(x, y, z, turned, 3);
	}
}
