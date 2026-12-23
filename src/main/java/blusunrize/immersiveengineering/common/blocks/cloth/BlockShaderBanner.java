package blusunrize.immersiveengineering.common.blocks.cloth;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.IEContent;

/** A banner of Et Futurum that got a shader. It stands in sixteen directions, or hangs on a wall. */
public class BlockShaderBanner extends BlockContainer
{
	private static final String BANNER = "etfuturum:banner";
	private static final int WHITE = 0;
	private final boolean wall;

	public BlockShaderBanner(String name, boolean wall)
	{
		super(Material.wood);
		this.wall = wall;
		setBlockName(ImmersiveEngineering.MODID+"."+name);
		setHardness(1);
		setStepSound(soundTypeWood);
		if(!wall)
			setBlockBounds(.25f, 0, .25f, .75f, 1, .75f);
		GameRegistry.registerBlock(this, name);
	}

	/** Puts a shader on a banner in the world, with or without one */
	public static boolean applyShader(World world, int x, int y, int z, ResourceLocation shader)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		if(tile instanceof TileEntityShaderBanner)
		{
			if(!world.isRemote)
				((TileEntityShaderBanner)tile).setShader(shader);
			return true;
		}
		if(tile==null||!BANNER.equals(blockRegistry.getNameForObject(world.getBlock(x, y, z))))
			return false;
		if(!world.isRemote)
		{
			NBTTagCompound nbt = new NBTTagCompound();
			tile.writeToNBT(nbt);
			int meta = world.getBlockMetadata(x, y, z);
			world.setBlock(x, y, z, nbt.getBoolean("IsStanding")?IEContent.blockShaderBanner: IEContent.blockShaderBannerWall, meta, 3);
			TileEntity replaced = world.getTileEntity(x, y, z);
			if(replaced instanceof TileEntityShaderBanner)
				((TileEntityShaderBanner)replaced).setShader(shader);
		}
		return true;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z)
	{
		if(!wall)
			return;
		ForgeDirection side = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
		setBlockBounds(side.offsetX < 0?.875f: 0, 0, side.offsetZ < 0?.875f: 0, side.offsetX > 0?.125f: 1, .78125f, side.offsetZ > 0?.125f: 1);
	}
	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z)
	{
		return null;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z)
	{
		setBlockBoundsBasedOnState(world, x, y, z);
		return super.getSelectedBoundingBoxFromPool(world, x, y, z);
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbour)
	{
		ForgeDirection behind = wall?ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z)).getOpposite(): ForgeDirection.DOWN;
		if(!world.getBlock(x+behind.offsetX, y+behind.offsetY, z+behind.offsetZ).getMaterial().isSolid())
		{
			dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
			world.setBlockToAir(x, y, z);
		}
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune)
	{
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		ItemStack banner = getBanner();
		if(banner!=null)
			drops.add(banner);
		return drops;
	}
	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player)
	{
		return getBanner();
	}
	/** @return a white one, without its former patterns */
	private static ItemStack getBanner()
	{
		Block banner = Block.getBlockFromName(BANNER);
		return banner==null?null: new ItemStack(banner, 1, WHITE);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		return new TileEntityShaderBanner();
	}
	@Override
	public int getRenderType()
	{
		return -1;
	}
	@Override
	public boolean renderAsNormalBlock()
	{
		return false;
	}
	@Override
	public boolean isOpaqueCube()
	{
		return false;
	}
	@Override
	public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z)
	{
		return true;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta)
	{
		return Blocks.planks.getIcon(side, 0);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister register)
	{
	}
	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("rawtypes")
	public void getSubBlocks(Item item, CreativeTabs tab, List list)
	{
	}
}
