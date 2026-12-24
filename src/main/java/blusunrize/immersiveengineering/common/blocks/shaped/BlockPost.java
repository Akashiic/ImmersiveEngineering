package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.IPostBlock;
import blusunrize.immersiveengineering.common.util.Utils;

/** A mast of four blocks with arms at the top; the metadata is the height, or 2 + the side that an arm sticks out to */
public class BlockPost extends BlockIEShaped implements IPostBlock
{
	private static final int TOP = 3;
	private static final ThreadLocal<Boolean> checking = new ThreadLocal<Boolean>();

	public BlockPost(String name, String canonId, Material material, SoundType sound, float hardness, float resistance)
	{
		super(name, canonId, material, sound, hardness, resistance);
	}

	private static boolean isArm(int meta)
	{
		return meta>TOP;
	}
	/** The side that an arm sticks out to */
	private static int getArmSide(int meta)
	{
		return meta-2;
	}
	private boolean hasArm(IBlockAccess world, int x, int y, int z, int side)
	{
		ForgeDirection d = ForgeDirection.getOrientation(side);
		return world.getBlock(x+d.offsetX, y, z+d.offsetZ)==this && world.getBlockMetadata(x+d.offsetX, y, z+d.offsetZ)==2+side;
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		if(isArm(meta))
		{
			boolean down = isConnected(world, x, y, z, 0);
			//The arm comes from the opposite side
			boxes.add(turn(box(.3125, down?0: .4375, .3125, .6875, down?.5625: 1, 1), getArmSide(meta)));
			return;
		}
		boxes.add(meta==0?box(.25, 0, .25, .75, 1, .75): box(.3125, 0, .3125, .6875, 1, .6875));
		if(meta==0)
			return;
		double width = meta==TOP?.375: .25;
		for(int side=2; side<6; side++)
			if(isConnected(world, x, y, z, side))
			{
				double minY = .25, maxY = .8125;
				if(meta==TOP)
				{
					ForgeDirection d = ForgeDirection.getOrientation(side);
					boolean down = isConnected(world, x+d.offsetX, y, z+d.offsetZ, 0);
					minY = down?0: .4375;
					maxY = down?.5625: 1;
				}
				boxes.add(turn(box((1-width)/2, minY, 0, (1+width)/2, maxY, (1-width)/2), side));
			}
	}

	/** Whether the post here holds on to what is at a side of it: narrow blocks in the middle of the mast, arms at its top, and whatever carries an arm */
	public boolean isConnected(IBlockAccess world, int x, int y, int z, int side)
	{
		if(checking.get()!=null)
			return true;
		checking.set(true);
		try
		{
			if(world.getBlock(x, y, z)!=this)
				return false;
			int meta = world.getBlockMetadata(x, y, z);
			if(meta==0 || !isArm(meta)&&side<2)
				return false;
			if(meta==TOP)
				return hasArm(world, x, y, z, side);
			if(isArm(meta) && side>1)
				return false;
			ForgeDirection d = ForgeDirection.getOrientation(side);
			int nx = x+d.offsetX, ny = y+d.offsetY, nz = z+d.offsetZ;
			Block neighbour = world.getBlock(nx, ny, nz);
			if(neighbour.isAir(world, nx, ny, nz))
				return false;
			if(isArm(meta) && neighbour.isReplaceable(world, nx, ny, nz))
				return false;
			neighbour.setBlockBoundsBasedOnState(world, nx, ny, nz);
			if(isArm(meta))
				return side==0?neighbour.getBlockBoundsMaxY()==1: neighbour.getBlockBoundsMinY()==0;
			double distance = side==2?neighbour.getBlockBoundsMaxZ()-1: side==3?neighbour.getBlockBoundsMinZ(): side==4?neighbour.getBlockBoundsMaxX()-1: neighbour.getBlockBoundsMinX();
			if(Math.abs(distance)>1e-6)
				return false;
			return side<4?neighbour.getBlockBoundsMinX()>1e-6&&neighbour.getBlockBoundsMaxX()<1-1e-6: neighbour.getBlockBoundsMinZ()>1e-6&&neighbour.getBlockBoundsMaxZ()<1-1e-6;
		} finally
		{
			checking.remove();
		}
	}

	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "";
	}
	@Override
	public String getLook(IBlockAccess world, int x, int y, int z)
	{
		int meta = world.getBlockMetadata(x, y, z);
		int height = Math.min(meta, TOP);
		int cx = x, cz = z;
		if(isArm(meta))
		{
			cx -= ForgeDirection.getOrientation(getArmSide(meta)).offsetX;
			cz -= ForgeDirection.getOrientation(getArmSide(meta)).offsetZ;
		}
		StringBuilder parts = new StringBuilder("base");
		if(height>0 && world.getBlock(cx, y, cz)==this)
			for(int side=2; side<6; side++)
				if(isConnected(world, cx, y, cz, side))
				{
					String name = SIDES[opposite(side)];
					ForgeDirection d = ForgeDirection.getOrientation(side);
					if(height==TOP)
						parts.append(",arm_").append(name).append(isConnected(world, cx+d.offsetX, y, cz+d.offsetZ, 0)?"_down": "_up");
					else
						parts.append(",con_").append(height-1).append('_').append(name);
				}
		return canonId+"[]{"+parts+"}@"+(x-cx)+","+height+","+(z-cz);
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z)
	{
		for(int i=0; i<=TOP; i++)
			if(y+i>=world.getHeight() || !world.getBlock(x, y+i, z).isReplaceable(world, x, y+i, z))
				return false;
		return true;
	}
	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta)
	{
		return 0;
	}
	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		for(int i=1; i<=TOP; i++)
			world.setBlock(x, y+i, z, this, i, 3);
	}
	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta)
	{
		super.breakBlock(world, x, y, z, block, meta);
		if(isArm(meta))
			return;
		for(int i=0; i<=TOP; i++)
			if(world.getBlock(x, y-meta+i, z)==this && world.getBlockMetadata(x, y-meta+i, z)==i)
				world.setBlockToAir(x, y-meta+i, z);
		for(int side=2; side<6; side++)
			if(hasArm(world, x, y-meta+TOP, z, side))
			{
				ForgeDirection d = ForgeDirection.getOrientation(side);
				world.setBlockToAir(x+d.offsetX, y-meta+TOP, z+d.offsetZ);
			}
	}
	@Override
	public int quantityDropped(int meta, int fortune, Random random)
	{
		return isArm(meta)?0: 1;
	}
	@Override
	public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity)
	{
		return true;
	}
	@Override
	public boolean canConnectTransformer(IBlockAccess world, int x, int y, int z)
	{
		return world.getBlockMetadata(x, y, z)>0;
	}
	@Override
	public int getMobilityFlag()
	{
		return 2;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		int meta = world.getBlockMetadata(x, y, z);
		if(meta<TOP || !Utils.isHammer(player.getCurrentEquippedItem()))
			return false;
		ForgeDirection d = ForgeDirection.getOrientation(side);
		if(isArm(meta))
		{
			if(!world.isRemote)
			{
				world.setBlockToAir(x, y, z);
				d = ForgeDirection.getOrientation(getArmSide(meta));
				world.markBlockForUpdate(x-d.offsetX, y, z-d.offsetZ);
			}
			return true;
		}
		if(side<2 || !world.getBlock(x+d.offsetX, y, z+d.offsetZ).isReplaceable(world, x+d.offsetX, y, z+d.offsetZ))
			return false;
		if(hasArm(world, x, y, z, clockwise(side)) || hasArm(world, x, y, z, opposite(clockwise(side))))
			return false;
		if(!world.isRemote)
		{
			world.setBlock(x+d.offsetX, y, z+d.offsetZ, this, 2+side, 3);
			world.markBlockForUpdate(x, y, z);
		}
		return true;
	}
}
