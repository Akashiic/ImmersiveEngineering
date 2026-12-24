package blusunrize.immersiveengineering.common.blocks;

import static net.minecraftforge.common.util.ForgeDirection.DOWN;
import static net.minecraftforge.common.util.ForgeDirection.UP;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockIESlabs extends BlockIEBase
{
	String iconKey;
	private final BlockIEBase[] bases;
	private final int[] baseMetas;
	public BlockIESlabs(String name, String iconKey, Material material, String... subNames)
	{
		super(name,material,1,ItemBlockIESlabs.class,subNames);
		this.iconKey = iconKey;
		this.bases = new BlockIEBase[subNames.length];
		this.baseMetas = new int[subNames.length];
		this.useNeighborBrightness = true;
	}
	public BlockIESlabs(String name, Material material, String... subNames)
	{
		this(name, null, material, subNames);
	}

	/** Makes a slab look and break like a full block */
	public BlockIESlabs setBase(int meta, BlockIEBase base, int baseMeta)
	{
		this.bases[meta] = base;
		this.baseMetas[meta] = baseMeta;
		this.setMetaStrength(meta, base.getHardness(baseMeta), base.getResistance(baseMeta));
		if(base.getMaterial().isToolNotRequired())
			this.setMetaToolNotRequired(meta);
		return this;
	}
	public BlockIEBase getBase(int meta)
	{
		return bases[meta];
	}
	public int getBaseMeta(int meta)
	{
		return baseMetas[meta];
	}

	@Override
	public String getHarvestTool(int meta)
	{
		return meta<bases.length&&bases[meta]!=null?bases[meta].getHarvestTool(baseMetas[meta]): super.getHarvestTool(meta);
	}
	@Override
	public int getHarvestLevel(int meta)
	{
		return meta<bases.length&&bases[meta]!=null?bases[meta].getHarvestLevel(baseMetas[meta]): super.getHarvestLevel(meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta)
	{
		return meta<bases.length&&bases[meta]!=null?bases[meta].getIcon(side, baseMetas[meta]): super.getIcon(side, meta);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side, int meta)
	{
		return meta<bases.length&&bases[meta]!=null?bases[meta].getIcon(world, x, y, z, side, baseMetas[meta]): super.getIcon(world, x, y, z, side, meta);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderBlockPass()
	{
		return bases[0]!=null?bases[0].getRenderBlockPass(): 0;
	}

	@Override
	public int getLightOpacity(IBlockAccess world, int x, int y, int z)
	{
		if(world instanceof World && !((World)world).blockExists(x, y, z))
			return 0;
		int meta = world.getBlockMetadata(x, y, z);
		TileEntity te = world.getTileEntity(x, y, z);
		if(te instanceof TileEntityIESlab && ((TileEntityIESlab)te).slabType==2 && meta<bases.length && bases[meta]!=null)
			return bases[meta].lightOpacities[baseMetas[meta]];
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconRegister)
	{
		for(int i=0;i<subNames.length;i++)
			if(bases[i]==null)
				icons[i][0] = iconRegister.registerIcon("immersiveengineering:"+iconKey+subNames[i]);
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune)
	{
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		TileEntity te = world.getTileEntity(x, y, z);
		drops.add(new ItemStack(this, te instanceof TileEntityIESlab&&((TileEntityIESlab)te).slabType==2?2: 1, metadata));
		return drops;
	}

	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest)
	{
		//The tile entity knows how many slabs there are, so it has to stay until harvestBlock made the drops
		return willHarvest || super.removedByPlayer(world, player, x, y, z, willHarvest);
	}
	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta)
	{
		super.harvestBlock(world, player, x, y, z, meta);
		world.setBlockToAir(x, y, z);
	}

	@Override
	public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side)
	{
		TileEntity te = world.getTileEntity(x, y, z);
		if(te instanceof TileEntityIESlab)
		{
			int type = ((TileEntityIESlab)te).slabType;
			if(type==0)
				return side==DOWN;
			else if(type==1)
				return side==UP;
		}
		return true;
	}

	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity ent)
	{
		this.setBlockBoundsBasedOnState(world, x, y, z);
		super.addCollisionBoxesToList(world, x, y, z, aabb, list, ent);
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z)
	{
		TileEntity te = world.getTileEntity(x, y, z);
		if(te instanceof TileEntityIESlab)
		{
			int type = ((TileEntityIESlab)te).slabType;
			if(type==0)
				this.setBlockBounds(0,0,0, 1,.5f,1);
			else if(type==1)
				this.setBlockBounds(0,.5f,0, 1,1,1);
			else
				this.setBlockBounds(0,0,0,1,1,1);
		}
		else
			this.setBlockBounds(0,0,0,1,.5f,1);
	}
	@Override
	public void setBlockBoundsForItemRender()
	{
		this.setBlockBounds(0,0,0,1,.5f,1);
	}

	@Override
	public boolean isOpaqueCube()
	{
		return false;
	}
	@Override
	public boolean renderAsNormalBlock()
	{
		return false;
	}
	//	@Override
	//	public int getRenderType()
	//	{
	//		return BlockRenderIESlab.renderID;
	//	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		return new TileEntityIESlab();
	}
	@Override
	public boolean allowHammerHarvest(int metadata)
	{
		return false;
	}
}