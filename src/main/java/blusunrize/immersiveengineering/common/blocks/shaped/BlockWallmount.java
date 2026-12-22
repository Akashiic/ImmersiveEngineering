package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.util.Utils;

/** An arm with plates on two sides; the metadata is side-2 | orientation&lt;&lt;2 */
public class BlockWallmount extends BlockIEShaped
{
	private static final String[] ORIENTATIONS = {"side_up", "side_down", "vert_down", "vert_up"};
	private static final int SIDE_UP = 0, SIDE_DOWN = 1, VERT_DOWN = 2, VERT_UP = 3;

	public BlockWallmount(String name, String canonId, Material material, SoundType sound, float hardness, float resistance)
	{
		super(name, canonId, material, sound, hardness, resistance);
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		int facing = (meta&3)+2;
		int orientation = meta>>2;
		int towards = orientation<VERT_DOWN?facing: opposite(facing);
		boxes.add(box(
				towards==4?0: .3125, orientation==SIDE_UP?.375: orientation==VERT_DOWN?.3125: 0, towards==2?0: .3125,
				towards==5?1: .6875, orientation==SIDE_DOWN?.625: orientation==VERT_UP?.6875: 1, towards==3?1: .6875));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "facing="+SIDES[(meta&3)+2]+",orientation="+ORIENTATIONS[meta>>2];
	}
	/** The plates carry connectors, and the arm does so on its other sides */
	@Override
	public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side)
	{
		int orientation = world.getBlockMetadata(x, y, z)>>2;
		boolean up = orientation==SIDE_UP||orientation==VERT_DOWN;
		return side==ForgeDirection.UP?up: side!=ForgeDirection.DOWN||!up;
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta)
	{
		return (side==1?VERT_UP: side==0?VERT_DOWN: hitY<.5?SIDE_DOWN: SIDE_UP)<<2;
	}
	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		int orientation = world.getBlockMetadata(x, y, z)>>2;
		int facing = getLookedAtSide(placer);
		world.setBlockMetadataWithNotify(x, y, z, (orientation<VERT_DOWN?facing: opposite(facing))-2|orientation<<2, 3);
	}
	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(!player.isSneaking() || !Utils.isHammer(player.getCurrentEquippedItem()))
			return false;
		if(!world.isRemote)
			world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z)^4, 3);
		return true;
	}
}
