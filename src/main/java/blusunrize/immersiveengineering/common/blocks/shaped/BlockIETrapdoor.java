package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.util.ModernSound;

/** Metadata: side it opens to-2, 4 if it is open, 8 for the upper half */
public class BlockIETrapdoor extends BlockIEShaped
{
	public BlockIETrapdoor(String name, String canonId, Material material, SoundType sound, float hardness, float resistance)
	{
		super(name, canonId, material, sound, hardness, resistance);
	}

	/** Steel trapdoors open by hand, unless a redstone signal keeps them locked */
	private boolean isLockedByRedstone()
	{
		return getMaterial()==Material.iron;
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		if((meta&4)!=0)
			boxes.add(turn(box(0, 0, 0, 1, 1, .1875), opposite((meta&3)+2)));
		else
			boxes.add((meta&8)!=0?box(0, .8125, 0, 1, 1, 1): box(0, 0, 0, 1, .1875, 1));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "facing="+SIDES[(meta&3)+2]+",half="+((meta&8)!=0?"top": "bottom")+",open="+((meta&4)!=0);
	}

	/** Until the player is known: the side for the walls, and one of the upper half for the floor and the ceiling */
	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta)
	{
		return side==0?8|4: side==1?4: side-2|(hitY>.5?8: 0);
	}
	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		int meta = world.getBlockMetadata(x, y, z);
		if((meta&4)!=0)
			meta = meta&8|opposite(getLookedAtSide(placer))-2;
		if(!isLockedByRedstone() && world.isBlockIndirectlyGettingPowered(x, y, z))
			meta |= 4;
		world.setBlockMetadataWithNotify(x, y, z, meta, 3);
	}

	private void setOpen(World world, int x, int y, int z, boolean open, EntityPlayer player)
	{
		int meta = world.getBlockMetadata(x, y, z);
		if((meta&4)!=0==open)
			return;
		world.setBlockMetadataWithNotify(x, y, z, meta^4, 2);
		if(getMaterial()==Material.iron)
			(open?ModernSound.IRON_TRAPDOOR_OPEN: ModernSound.IRON_TRAPDOOR_CLOSE).playInBlock(world, x, y, z);
		else
			world.playAuxSFXAtEntity(player, 1003, x, y, z, 0);
	}
	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(isLockedByRedstone() && world.isBlockIndirectlyGettingPowered(x, y, z))
			world.playSoundAtEntity(player, "mob.zombie.metal", .25f, world.rand.nextFloat()*.1f+.9f);
		else
			setOpen(world, x, y, z, (world.getBlockMetadata(x, y, z)&4)==0, player);
		return true;
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor)
	{
		if(world.isRemote || isLockedByRedstone())
			return;
		boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
		if(powered || neighbor.canProvidePower())
			setOpen(world, x, y, z, powered, null);
	}
	/** An open trapdoor goes on with the ladder below it */
	@Override
	public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity)
	{
		int meta = world.getBlockMetadata(x, y, z);
		return (meta&4)!=0 && world.getBlock(x, y-1, z)==Blocks.ladder && world.getBlockMetadata(x, y-1, z)==(meta&3)+2;
	}
	@Override
	public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z)
	{
		return (world.getBlockMetadata(x, y, z)&4)!=0;
	}
}
