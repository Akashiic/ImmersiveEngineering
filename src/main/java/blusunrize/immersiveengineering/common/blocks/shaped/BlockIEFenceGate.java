package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.ModernSound;

/** Metadata: side it faces-2, 4 if it is open, 8 if it is powered */
public class BlockIEFenceGate extends BlockIEShaped
{
	public BlockIEFenceGate(String name, String canonId, Material material, SoundType sound, float hardness, float resistance)
	{
		super(name, canonId, material, sound, hardness, resistance);
	}

	/**
	 * @param wood whether the fence is wooden: fences only connect to others of their kind
	 * @param side the side of the fence that looks to the position
	 */
	public static boolean isFenceConnectedTo(IBlockAccess world, int x, int y, int z, boolean wood, int side)
	{
		Block block = world.getBlock(x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		if(block instanceof BlockIEFenceGate)
			return (meta&2)!=(side-2&2);
		if(block instanceof BlockFenceGate)
			return (meta&1)==0?side>=4: side<4;
		if(block==IEContent.blockMetalDecoration)
			if(meta==0 || meta==12)
				return !wood;
		if(block==IEContent.blockWoodenDecoration && meta==1)
			return wood;
		if(block instanceof BlockFence)
			return block.getMaterial()==Material.wood==wood;
		Material material = block.getMaterial();
		return material!=Material.gourd && material!=Material.leaves && block.isSideSolid(world, x, y, z, ForgeDirection.getOrientation(side).getOpposite());
	}

	private boolean isInWall(IBlockAccess world, int x, int y, int z, int meta)
	{
		return (meta&2)==0?world.getBlock(x-1, y, z) instanceof BlockWall||world.getBlock(x+1, y, z) instanceof BlockWall:
				world.getBlock(x, y, z-1) instanceof BlockWall||world.getBlock(x, y, z+1) instanceof BlockWall;
	}
	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		if(collision && (meta&4)!=0)
			return;
		double height = collision?1.5: isInWall(world, x, y, z, meta)?.8125: 1;
		boxes.add(turn(box(0, 0, .375, 1, height, .625), (meta&3)+2));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "facing="+SIDES[(meta&3)+2]+",in_wall="+isInWall(world, x, y, z, meta)+",open="+((meta&4)!=0);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
		world.setBlockMetadataWithNotify(x, y, z, getLookedAtSide(placer)-2|(powered?12: 0), 3);
	}
	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		int meta = world.getBlockMetadata(x, y, z);
		int looked = getLookedAtSide(player);
		if((meta&4)==0 && opposite((meta&3)+2)==looked)
			meta = meta&12|looked-2;
		world.setBlockMetadataWithNotify(x, y, z, meta^4, 2);
		playSound(world, x, y, z, (meta&4)==0, player);
		return true;
	}
	private void playSound(World world, int x, int y, int z, boolean open, EntityPlayer player)
	{
		if(getMaterial()==Material.iron)
			(open?ModernSound.COPPER_DOOR_OPEN: ModernSound.COPPER_DOOR_CLOSE).playInBlock(world, x, y, z);
		else
			world.playAuxSFXAtEntity(player, 1003, x, y, z, 0);
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor)
	{
		if(world.isRemote)
			return;
		int meta = world.getBlockMetadata(x, y, z);
		boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
		if((meta&8)!=0==powered)
			return;
		world.setBlockMetadataWithNotify(x, y, z, meta&3|(powered?12: 0), 2);
		if((meta&4)!=0!=powered)
			playSound(world, x, y, z, powered, null);
	}
	@Override
	public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z)
	{
		return (world.getBlockMetadata(x, y, z)&4)!=0;
	}
}
