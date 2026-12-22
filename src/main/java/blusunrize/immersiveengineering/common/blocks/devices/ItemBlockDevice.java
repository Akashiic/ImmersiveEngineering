package blusunrize.immersiveengineering.common.blocks.devices;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityPostTransformer;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.inventory.CrateVariant;

public class ItemBlockDevice extends ItemBlockIEBase
{
	public ItemBlockDevice(Block block)
	{
		super(block);
	}

	@Override
	public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int metadata)
	{
		BlockDevice block = (BlockDevice)field_150939_a;
		return place(block, stack, player, world, x, y, z, side, hitX, hitY, hitZ);
	}
	/**
	 * For other items that become a device when they are used on a block
	 *
	 * @return always true, so that the item does nothing else after that
	 */
	public static boolean placeInstead(BlockDevice block, ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		if(!world.getBlock(x, y, z).isReplaceable(world, x, y, z))
		{
			ForgeDirection dir = ForgeDirection.getOrientation(side);
			x += dir.offsetX;
			y += dir.offsetY;
			z += dir.offsetZ;
		}
		if(!player.canPlayerEdit(x, y, z, side, stack) || !world.canPlaceEntityOnSide(block, x, y, z, false, side, player, stack)
				|| !place(block, stack, player, world, x, y, z, side, hitX, hitY, hitZ))
			return true;
		world.playSoundEffect(x+.5, y+.5, z+.5, block.stepSound.func_150496_b(), (block.stepSound.getVolume()+1)/2, block.stepSound.getPitch()*.8f);
		stack.stackSize--;
		return true;
	}
	private static boolean place(BlockDevice block, ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		//The transformer has a small form for posts
		if(block==IEContent.blockTransformer && block.placement!=Placement.POST && isOnPost(world, x, y, z, side))
			return place(IEContent.blockPostTransformer, stack, player, world, x, y, z, side, hitX, hitY, hitZ);
		int facing = block.placement.getFacing(world, x, y, z, side, hitX, hitY, hitZ, player);
		if(facing<0)
			return false;
		int[] origin = block.getOrigin(world, x, y, z, facing, hitX, hitZ);
		int[][] parts = new int[block.getParts()][];
		for(int i=0; i<parts.length; i++)
		{
			int[] offset = block.getPartOffset(facing, i);
			int[] p = parts[i] = new int[]{origin[0]+offset[0], origin[1]+offset[1], origin[2]+offset[2]};
			if(p[1]<0 || p[1]>=world.getHeight())
				return false;
			if((p[0]!=x || p[1]!=y || p[2]!=z) && (!world.getBlock(p[0], p[1], p[2]).isReplaceable(world, p[0], p[1], p[2]) || !player.canPlayerEdit(p[0], p[1], p[2], side, stack)))
				return false;
		}
		for(int i=0; i<parts.length; i++)
		{
			if(!world.setBlock(parts[i][0], parts[i][1], parts[i][2], block, facing, 3))
				return false;
			TileEntity tile = world.getTileEntity(parts[i][0], parts[i][1], parts[i][2]);
			if(tile instanceof TileEntityDevice)
				((TileEntityDevice)tile).dummy = i;
		}
		TileEntity tile = world.getTileEntity(origin[0], origin[1], origin[2]);
		if(tile instanceof TileEntityDevice)
		{
			((TileEntityDevice)tile).onPlaced(side, hitX, hitY, hitZ, player, stack);
			tile.markDirty();
		}
		for(int[] p : parts)
		{
			world.markBlockForUpdate(p[0], p[1], p[2]);
			block.onBlockPlacedBy(world, p[0], p[1], p[2], player, stack);
		}
		return true;
	}
	private static boolean isOnPost(World world, int x, int y, int z, int side)
	{
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		return side>=2 && TileEntityPostTransformer.isAttachablePost(world, x-dir.offsetX, y, z-dir.offsetZ);
	}
	/** What {@link TileEntityDevice#getDrop} kept */
	@Override
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advInfo)
	{
		super.addInformation(stack, player, list, advInfo);
		addContents(stack, list);
	}
	public static void addContents(ItemStack stack, List<String> list)
	{
		if(ItemNBTHelper.hasKey(stack, "energyStored"))
			list.add(StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.energyStored", ItemNBTHelper.getInt(stack, "energyStored")));
		FluidStack fluid = ItemNBTHelper.hasKey(stack, "tank")?FluidStack.loadFluidStackFromNBT(ItemNBTHelper.getTagCompound(stack, "tank")): null;
		if(fluid!=null)
			list.add(StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.fluidStored", fluid.getLocalizedName(), fluid.amount));
		if(ItemNBTHelper.hasKey(stack, "inventory"))
			for(ItemStack content : Utils.readInventory(stack.getTagCompound().getTagList("inventory", 10), CrateVariant.SLOTS))
				if(content!=null)
					list.add(EnumChatFormatting.GRAY.toString()+content.stackSize+"x "+content.getDisplayName());
	}
}
