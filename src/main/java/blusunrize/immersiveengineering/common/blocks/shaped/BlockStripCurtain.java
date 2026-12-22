package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Metadata: the side with the wall-2, 4 on the ceiling */
public class BlockStripCurtain extends BlockIEShaped
{
	public static final String COLOUR = "colour";

	public BlockStripCurtain()
	{
		super("stripCurtain", "strip_curtain", Material.cloth, soundTypeCloth, .8f, .8f, ItemStripCurtain.class, "stripCurtain");
		this.setMetaToolNotRequired(0);
	}

	static AxisAlignedBB getBounds(int meta)
	{
		return meta>=4?turn(box(0, .8125, .46875, 1, 1, .53125), (meta&3)+2): turn(box(0, 0, 0, 1, .1875, .0625), (meta&3)+2);
	}
	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		if(!collision)
			boxes.add(getBounds(meta));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "facing="+SIDES[(meta&3)+2]+",ceiling_attached="+(meta>=4);
	}
	@Override
	public int getTint(IBlockAccess world, int x, int y, int z, int index, String part)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		return index==1 && tile instanceof TileEntityStripCurtain?((TileEntityStripCurtain)tile).colour: 0xffffff;
	}
	@Override
	public int getItemTint(ItemStack stack, int damage, int index, String part)
	{
		return index==1?getColour(stack): 0xffffff;
	}
	public static int getColour(ItemStack stack)
	{
		return stack!=null && stack.hasTagCompound() && stack.getTagCompound().hasKey(COLOUR)?stack.getTagCompound().getInteger(COLOUR): 0xffffff;
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta)
	{
		return side==0?4: 0;
	}
	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z)|getLookedAtSide(placer)-2, 3);
		TileEntity tile = world.getTileEntity(x, y, z);
		if(tile instanceof TileEntityStripCurtain)
			((TileEntityStripCurtain)tile).colour = getColour(stack);
	}
	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		if(tile instanceof TileEntityStripCurtain)
			((TileEntityStripCurtain)tile).onTouched(entity);
	}
	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		if(!Utils.isScrewdriver(player.getCurrentEquippedItem()) || !(tile instanceof TileEntityStripCurtain))
			return false;
		if(!world.isRemote)
			((TileEntityStripCurtain)tile).toggleStrongSignal(player);
		return true;
	}

	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TileEntityStripCurtain?((TileEntityStripCurtain)tile).getWeakSignal(side): 0;
	}
	@Override
	public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TileEntityStripCurtain?((TileEntityStripCurtain)tile).getStrongSignal(side): 0;
	}
	@Override
	public boolean canProvidePower()
	{
		return true;
	}
	@Override
	public boolean canConnectRedstone(IBlockAccess world, int x, int y, int z, int side)
	{
		return false;
	}

	private ItemStack getStack(World world, int x, int y, int z)
	{
		ItemStack stack = new ItemStack(this);
		TileEntity tile = world.getTileEntity(x, y, z);
		if(tile instanceof TileEntityStripCurtain && ((TileEntityStripCurtain)tile).colour!=0xffffff)
			ItemNBTHelper.setInt(stack, COLOUR, ((TileEntityStripCurtain)tile).colour);
		return stack;
	}
	//The tile entity has to be there still when the drops are made
	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest)
	{
		return willHarvest || super.removedByPlayer(world, player, x, y, z, false);
	}
	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta)
	{
		super.harvestBlock(world, player, x, y, z, meta);
		world.setBlockToAir(x, y, z);
	}
	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune)
	{
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		drops.add(getStack(world, x, y, z));
		return drops;
	}
	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player)
	{
		return getStack(world, x, y, z);
	}
	@Override
	public boolean hasTileEntity(int meta)
	{
		return true;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		return new TileEntityStripCurtain();
	}

	public static class ItemStripCurtain extends ItemBlockIEBase
	{
		public ItemStripCurtain(Block block)
		{
			super(block);
		}

		@Override
		public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advInfo)
		{
			super.addInformation(stack, player, list, advInfo);
			if(ItemNBTHelper.hasKey(stack, COLOUR))
				list.add(StatCollector.translateToLocal(Lib.DESC_INFO+"colour")+String.format("#%06X", getColour(stack)));
		}
	}
}
