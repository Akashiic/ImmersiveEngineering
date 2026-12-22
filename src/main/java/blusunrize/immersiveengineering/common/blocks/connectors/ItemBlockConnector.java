package blusunrize.immersiveengineering.common.blocks.connectors;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;

public class ItemBlockConnector extends ItemBlockIEBase
{
	public ItemBlockConnector(Block block)
	{
		super(block);
	}

	@Override
	public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int metadata)
	{
		BlockConnector block = (BlockConnector)field_150939_a;
		return place(block, stack, player, world, x, y, z, side, hitX, hitY, hitZ);
	}
	private boolean place(BlockConnector block, ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		//The transformer has a small form for posts
		if(block==IEContent.blockTransformer && block.placement!=BlockConnector.Placement.POST && isOnPost(world, x, y, z, side))
			return place(IEContent.blockPostTransformer, stack, player, world, x, y, z, side, hitX, hitY, hitZ);
		int facing = block.placement.getFacing(world, x, y, z, side, player);
		if(facing<0 || y+block.height>world.getHeight())
			return false;
		for(int i=1; i<block.height; i++)
			if(!world.getBlock(x, y+i, z).isReplaceable(world, x, y+i, z) || !player.canPlayerEdit(x, y+i, z, side, stack))
				return false;
		for(int i=0; i<block.height; i++)
		{
			if(!world.setBlock(x, y+i, z, block, facing, 3))
				return false;
			TileEntity tile = world.getTileEntity(x, y+i, z);
			if(tile instanceof TileEntityWired)
				((TileEntityWired)tile).dummy = i;
		}
		TileEntity tile = world.getTileEntity(x, y, z);
		if(tile instanceof TileEntityWired)
		{
			((TileEntityWired)tile).onPlaced(side, hitX, hitY, hitZ, player, stack);
			tile.markDirty();
		}
		for(int i=0; i<block.height; i++)
		{
			world.markBlockForUpdate(x, y+i, z);
			block.onBlockPlacedBy(world, x, y+i, z, player, stack);
		}
		return true;
	}
	private static boolean isOnPost(World world, int x, int y, int z, int side)
	{
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		return side>=2 && TileEntityPostTransformer.isAttachablePost(world, x-dir.offsetX, y, z-dir.offsetZ);
	}
}
