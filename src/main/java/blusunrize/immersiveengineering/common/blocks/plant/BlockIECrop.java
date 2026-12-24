package blusunrize.immersiveengineering.common.blocks.plant;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.IGrowable;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.IEContent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockIECrop extends BlockBush implements IGrowable
{
	public String name;
	public String[] subNames;
	public final IIcon[] icons;

	public BlockIECrop(String name, String... subNames)
	{
		this.subNames = subNames;
		this.name = name;
		this.icons = new IIcon[subNames.length];
		this.setBlockName(ImmersiveEngineering.MODID+"."+name);
		this.setTickRandomly(true);
		this.setBlockBounds(0,0,0, 1,.25f,1);
		this.setCreativeTab((CreativeTabs)null);
		this.setHardness(0.0F);
		this.setStepSound(soundTypeGrass);
		this.disableStats();
		GameRegistry.registerBlock(this, name);
	}
	@Override
	public int getRenderType()
	{
		return 6;
	}

	public int getMinMeta(int meta)
	{
		return meta<=4?0:5;
	}
	public int getMaxMeta(int meta)
	{
		return meta<=4?4:5;
	}
	@Override
	public int getPlantMetadata(IBlockAccess world, int x, int y, int z)
	{
		int meta = world.getBlockMetadata(x, y, z);
		return getMinMeta(meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconRegister)
	{
		for(int i=0;i<subNames.length;i++)
			icons[i] = iconRegister.registerIcon("immersiveengineering:"+name+"_"+subNames[i]);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta)
	{
		if(meta<icons.length)
			return icons[meta];
		return null;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side)
	{
		int meta = world.getBlockMetadata(x, y, z);
		if(meta<icons.length)
			return icons[meta];
		return null;
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z)
	{
		boolean b = super.canBlockStay(world, x, y, z);
		if(world.getBlockMetadata(x, y, z)==5)
			b = world.getBlock(x, y-1, z).equals(this)&&world.getBlockMetadata(x, y-1, z)==getMaxMeta(0);
		return b;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z)
	{
		int meta = world.getBlockMetadata(x, y, z);
		this.setBlockBounds(0,0,0,1,meta==0?.375f: meta==1?.625f: meta==2?.875f: 1,1);
	}
	@Override
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z)
	{
		this.setBlockBoundsBasedOnState(world,x,y,z);
		return super.getSelectedBoundingBoxFromPool(world, x, y, z);
	}
	/** Always the seed, and once it is grown, three to six fibres of which each has a chance; the upper half has a better one */
	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune)
	{
		ArrayList<ItemStack> ret = new ArrayList<ItemStack>();
		ret.add(new ItemStack(IEContent.itemSeeds,1,0));
		int fibers = 0;
		if(metadata>=4)
			for(int i=0; i<3+fortune; i++)
				if(world.rand.nextFloat()<.5f)
					fibers++;
		if(metadata>4)
			for(int i=0; i<3+fortune; i++)
				if(world.rand.nextFloat()<.625f)
					fibers++;
		if(fibers>0)
			ret.add(new ItemStack(IEContent.itemMaterial,fibers,3));
		return ret;
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block block)
	{
		super.onNeighborBlockChange(world, x, y, z, block);
		if(world.getBlockMetadata(x, y, z)<getMaxMeta(0))
			world.notifyBlockOfNeighborChange(x, y+1, z, this);
	}


	@Override
	public void updateTick (World world, int x, int y, int z, Random random)
	{
		this.checkAndDropBlock(world, x, y, z);
		if(world.getBlock(x, y, z)!=this)
			return;
		int meta = world.getBlockMetadata(x, y, z);
		if(meta>4 || world.getBlockLightValue(x, y+1, z)<9 || !func_149851_a(world, x, y, z, false))
			return;
		if(random.nextInt((int)(25/getGrowthSpeed(world, x, y, z))+1)==0)
			if(meta<4)
				world.setBlockMetadataWithNotify(x, y, z, meta+1, 2);
			else
				world.setBlock(x, y+1, z, this, 5, 3);
	}
	/** Like the crops of the game: moist soil around helps, other plants of its kind beside it do not, unless they stand in rows */
	float getGrowthSpeed(World world, int x, int y, int z)
	{
		float growth = 1;
		for(int dx=-1; dx<=1; dx++)
			for(int dz=-1; dz<=1; dz++)
			{
				Block soil = world.getBlock(x+dx, y-1, z+dz);
				if(soil.canSustainPlant(world, x+dx, y-1, z+dz, ForgeDirection.UP, this))
					growth += (soil.isFertile(world, x+dx, y-1, z+dz)?3f: 1f)/(dx==0&&dz==0?1: 4);
			}
		boolean alongX = world.getBlock(x-1, y, z)==this||world.getBlock(x+1, y, z)==this;
		boolean alongZ = world.getBlock(x, y, z-1)==this||world.getBlock(x, y, z+1)==this;
		boolean diagonal = world.getBlock(x-1, y, z-1)==this||world.getBlock(x+1, y, z-1)==this||world.getBlock(x+1, y, z+1)==this||world.getBlock(x-1, y, z+1)==this;
		return diagonal||alongX&&alongZ?growth/2: growth;
	}

	@Override
	protected boolean canPlaceBlockOn(Block block)
	{
		return block!=null && (block==this || block.equals(Blocks.farmland) || block instanceof BlockFarmland);
	}

	@Override
	public EnumPlantType getPlantType(IBlockAccess world, int x, int y, int z)
	{
		return EnumPlantType.Crop;
	}

	//isNotGrown
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean client)
	{
		int meta = world.getBlockMetadata(x, y, z);
		return meta<4 || meta==4&&world.isAirBlock(x, y+1, z);
	}
	//canBonemeal
	@Override
	public boolean func_149852_a(World world, Random rand, int x, int y, int z)
	{
		return true;
	}
	//useBonemeal
	@Override
	public void func_149853_b(World world, Random rand, int x, int y, int z)
	{
		int meta = world.getBlockMetadata(x, y, z)+2+rand.nextInt(4);
		world.setBlockMetadataWithNotify(x, y, z, Math.min(4, meta), 2);
		if(meta>4 && world.isAirBlock(x, y+1, z))
			world.setBlock(x, y+1, z, this, 5, 3);
	}
}
