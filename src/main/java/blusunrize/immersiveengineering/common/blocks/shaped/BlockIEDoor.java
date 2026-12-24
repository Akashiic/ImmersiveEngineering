package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.util.ModernSound;

/**
 * Metadata of the lower half: side it was looked at from-2, 4 if it is open; of the upper half: 8, 1 for a hinge on the right, 2 if it is powered
 */
public class BlockIEDoor extends BlockIEShaped implements ItemBlockFlat.IFlatItem
{
	private final String icon;

	public BlockIEDoor(String name, String canonId, String icon, Material material, SoundType sound, float hardness, float resistance)
	{
		super(name, canonId, material, sound, hardness, resistance, ItemBlockFlat.class, canonId);
		this.icon = icon;
	}

	/** Steel doors open by hand, unless a redstone signal keeps them locked */
	private boolean isLockedByRedstone()
	{
		return getMaterial()==Material.iron;
	}
	@Override
	public String getFlatIcon()
	{
		return icon;
	}
	@Override
	public String getItemLook(int damage)
	{
		return null;
	}

	private int getLower(IBlockAccess world, int x, int y, int z, int meta)
	{
		return meta<8?meta: world.getBlock(x, y-1, z)==this?world.getBlockMetadata(x, y-1, z)&7: 0;
	}
	private int getUpper(IBlockAccess world, int x, int y, int z, int meta)
	{
		return meta>=8?meta: world.getBlock(x, y+1, z)==this?world.getBlockMetadata(x, y+1, z)|8: 8;
	}
	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		int lower = getLower(world, x, y, z, meta);
		int facing = (lower&3)+2;
		if((lower&4)!=0)
			facing = (getUpper(world, x, y, z, meta)&1)==1?opposite(clockwise(facing)): clockwise(facing);
		boxes.add(turn(box(0, 0, 0, 1, 1, .1875), opposite(facing)));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		int lower = getLower(world, x, y, z, meta);
		return "facing="+SIDES[(lower&3)+2]+",half="+(meta<8?"lower": "upper")+",open="+((lower&4)!=0)
				+",hinge="+((getUpper(world, x, y, z, meta)&1)==1?"right": "left");
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z)
	{
		return y<world.getHeight()-1 && World.doesBlockHaveSolidTopSurface(world, x, y-1, z)
				&& super.canPlaceBlockAt(world, x, y, z) && super.canPlaceBlockAt(world, x, y+1, z);
	}
	/** Whether the hinge is on the side that was clicked, unless walls or another door decide */
	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta)
	{
		return (hitX<.5?0: 1)|(hitZ<.5?0: 2);
	}
	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		int hit = world.getBlockMetadata(x, y, z);
		int facing = getLookedAtSide(placer);
		ForgeDirection front = ForgeDirection.getOrientation(facing);
		ForgeDirection right = ForgeDirection.getOrientation(clockwise(facing));
		int walls = isWall(world, x+right.offsetX, y, z+right.offsetZ)+isWall(world, x+right.offsetX, y+1, z+right.offsetZ)
				-isWall(world, x-right.offsetX, y, z-right.offsetZ)-isWall(world, x-right.offsetX, y+1, z-right.offsetZ);
		boolean doorLeft = isLowerHalf(world, x-right.offsetX, y, z-right.offsetZ);
		boolean doorRight = isLowerHalf(world, x+right.offsetX, y, z+right.offsetZ);
		boolean hingeRight;
		if(doorLeft && !doorRight || walls>0)
			hingeRight = true;
		else if(doorRight && !doorLeft || walls<0)
			hingeRight = false;
		else
		{
			boolean east = (hit&1)!=0, south = (hit&2)!=0;
			hingeRight = front.offsetX<0&&!south || front.offsetX>0&&south || front.offsetZ<0&&east || front.offsetZ>0&&!east;
		}
		boolean powered = isPowered(world, x, y, z);
		world.setBlockMetadataWithNotify(x, y, z, facing-2|(powered&&!isLockedByRedstone()?4: 0), 2);
		world.setBlock(x, y+1, z, this, 8|(hingeRight?1: 0)|(powered?2: 0), 2);
		world.notifyBlocksOfNeighborChange(x, y, z, this);
		world.notifyBlocksOfNeighborChange(x, y+1, z, this);
	}
	private static int isWall(World world, int x, int y, int z)
	{
		return world.getBlock(x, y, z).isNormalCube()?1: 0;
	}
	private boolean isLowerHalf(World world, int x, int y, int z)
	{
		return world.getBlock(x, y, z)==this && world.getBlockMetadata(x, y, z)<8;
	}
	private static boolean isPowered(World world, int x, int lowerY, int z)
	{
		return world.isBlockIndirectlyGettingPowered(x, lowerY, z)||world.isBlockIndirectlyGettingPowered(x, lowerY+1, z);
	}

	private void setOpen(World world, int x, int lowerY, int z, boolean open, EntityPlayer player)
	{
		int meta = world.getBlockMetadata(x, lowerY, z);
		if((meta&4)!=0==open)
			return;
		world.setBlockMetadataWithNotify(x, lowerY, z, meta^4, 2);
		world.markBlockRangeForRenderUpdate(x, lowerY, z, x, lowerY+1, z);
		if(getMaterial()==Material.iron)
			(open?ModernSound.IRON_DOOR_OPEN: ModernSound.IRON_DOOR_CLOSE).playInBlock(world, x, lowerY, z);
		else
			world.playAuxSFXAtEntity(player, 1003, x, lowerY, z, 0);
	}
	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		int meta = world.getBlockMetadata(x, y, z);
		if(isLockedByRedstone() && (getUpper(world, x, y, z, meta)&2)!=0)
			world.playSoundAtEntity(player, "mob.zombie.metal", .25f, world.rand.nextFloat()*.1f+.9f);
		else
			setOpen(world, x, meta<8?y: y-1, z, (getLower(world, x, y, z, meta)&4)==0, player);
		return true;
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor)
	{
		int meta = world.getBlockMetadata(x, y, z);
		int lowerY = meta<8?y: y-1;
		if(world.getBlock(x, meta<8?y+1: y-1, z)!=this)
			world.setBlockToAir(x, y, z);
		else if(meta<8 && !World.doesBlockHaveSolidTopSurface(world, x, y-1, z))
		{
			this.dropBlockAsItem(world, x, y, z, meta, 0);
			world.setBlock(x, y+1, z, Blocks.air, 0, 2);
			world.setBlockToAir(x, y, z);
		}
		else if(!world.isRemote && neighbor!=this)
		{
			boolean powered = isPowered(world, x, lowerY, z);
			int upper = world.getBlockMetadata(x, lowerY+1, z);
			if((upper&2)!=0==powered)
				return;
			world.setBlockMetadataWithNotify(x, lowerY+1, z, upper^2, 2);
			if(!isLockedByRedstone())
				setOpen(world, x, lowerY, z, powered, null);
		}
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune)
	{
		return meta<8?super.getItemDropped(meta, rand, fortune): null;
	}
	/** In creative mode, the upper half takes the lower one along without a drop */
	@Override
	public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player)
	{
		if(meta>=8 && world.getBlock(x, y-1, z)==this)
		{
			if(!player.capabilities.isCreativeMode && this.canHarvestBlock(player, 0))
				this.dropBlockAsItem(world, x, y-1, z, 0, 0);
			world.setBlockToAir(x, y-1, z);
		}
	}
	@Override
	public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z)
	{
		return (getLower(world, x, y, z, world.getBlockMetadata(x, y, z))&4)!=0;
	}
	@Override
	public int getMobilityFlag()
	{
		return 1;
	}
}
