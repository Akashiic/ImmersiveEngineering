package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;
import java.util.Random;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Metadata: layers-1; the ninth layer fills the block */
public class BlockSawdust extends BlockIEShaped
{
	public BlockSawdust()
	{
		super("sawdust", "sawdust", Material.wood, soundTypeSand, .5f, .5f, ItemSawdust.class, "sawdust");
		this.setHarvestLevel("shovel", 0);
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		int layers = collision?meta: meta+1;
		if(layers>0)
			boxes.add(box(0, 0, 0, 1, layers>=9?1: .0625+.125*(layers-1), 1));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "layers="+Math.min(9, meta+1);
	}
	@Override
	public String getItemLook(int damage)
	{
		return "sawdust";
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z)
	{
		return World.doesBlockHaveSolidTopSurface(world, x, y-1, z) || world.getBlock(x, y-1, z)==this && world.getBlockMetadata(x, y-1, z)>=8;
	}
	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z)
	{
		return super.canPlaceBlockAt(world, x, y, z) && canBlockStay(world, x, y, z);
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor)
	{
		if(!canBlockStay(world, x, y, z))
			world.setBlockToAir(x, y, z);
	}
	@Override
	public boolean isReplaceable(IBlockAccess world, int x, int y, int z)
	{
		return world.getBlockMetadata(x, y, z)==0;
	}
	@Override
	public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z)
	{
		return world.getBlockMetadata(x, y, z)<4;
	}
	@Override
	public int quantityDropped(int meta, int fortune, Random random)
	{
		return Math.min(9, meta+1);
	}
	@Override
	public int getFlammability(IBlockAccess world, int x, int y, int z, ForgeDirection face)
	{
		return 60;
	}
	@Override
	public int getFireSpreadSpeed(IBlockAccess world, int x, int y, int z, ForgeDirection face)
	{
		return 60;
	}
	@Override
	public boolean isFlammable(IBlockAccess world, int x, int y, int z, ForgeDirection face)
	{
		return true;
	}

	/** Adds layers to those that lie there already */
	public static class ItemSawdust extends ItemBlockIEBase
	{
		public ItemSawdust(Block block)
		{
			super(block);
		}

		private static boolean canGrow(World world, int x, int y, int z)
		{
			return world.getBlock(x, y, z)==IEContent.blockSawdust && world.getBlockMetadata(x, y, z)<8;
		}
		@Override
		public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
		{
			if(!canGrow(world, x, y, z) || side!=1)
			{
				if(world.getBlock(x, y, z).isReplaceable(world, x, y, z))
					return super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
				ForgeDirection next = ForgeDirection.getOrientation(side);
				x += next.offsetX;
				y += next.offsetY;
				z += next.offsetZ;
				if(!canGrow(world, x, y, z))
					return super.onItemUse(stack, player, world, x-next.offsetX, y-next.offsetY, z-next.offsetZ, side, hitX, hitY, hitZ);
			}
			int meta = world.getBlockMetadata(x, y, z)+1;
			AxisAlignedBB added = AxisAlignedBB.getBoundingBox(x, y, z, x+1, y+.0625+.125*(meta-1), z+1);
			if(stack.stackSize<=0 || !player.canPlayerEdit(x, y, z, side, stack) || !world.checkNoEntityCollision(added))
				return false;
			world.setBlockMetadataWithNotify(x, y, z, meta, 3);
			SoundType sound = field_150939_a.stepSound;
			world.playSoundEffect(x+.5, y+.5, z+.5, sound.func_150496_b(), (sound.getVolume()+1)/2, sound.getPitch()*.8f);
			stack.stackSize--;
			return true;
		}
		@Override
		@SideOnly(Side.CLIENT)
		public boolean func_150936_a(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack)
		{
			ForgeDirection next = ForgeDirection.getOrientation(side);
			return side==1&&canGrow(world, x, y, z) || canGrow(world, x+next.offsetX, y+next.offsetY, z+next.offsetZ) || super.func_150936_a(world, x, y, z, side, player, stack);
		}
	}
}
