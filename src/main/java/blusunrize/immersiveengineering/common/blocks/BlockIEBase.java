package blusunrize.immersiveengineering.common.blocks;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IColouredTile;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.ICustomBoundingboxes;
import blusunrize.immersiveengineering.common.util.Lib;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class BlockIEBase extends BlockContainer
{
	public String name;
	public String[] subNames;
	public final IIcon[][] icons;
	protected final int iconDimensions;
	public boolean hasFlavour = false;
	public boolean isFlammable = false;
	public int[] lightOpacities;
	private Float[] metaHardness;
	private Float[] metaResistance;
	private int metasWithoutTool;
	/** Extra looks per metadata, chosen by position */
	private final IIcon[][] variants;
	private final String[] variantTextures;

	protected BlockIEBase(String name, Material mat, int iconDimensions, Class<? extends ItemBlockIEBase> itemBlock, String... subNames)
	{
		super(mat);
		this.adjustSound();
		this.subNames = subNames;
		this.name = name;
		this.iconDimensions = iconDimensions;
		this.icons = new IIcon[subNames.length][iconDimensions];
		this.lightOpacities = new int[subNames.length];
		this.variants = new IIcon[subNames.length][];
		this.variantTextures = new String[subNames.length];
		this.setBlockName(ImmersiveEngineering.MODID+"."+name);
		GameRegistry.registerBlock(this, itemBlock, name);
		this.setCreativeTab(ImmersiveEngineering.creativeTab);
	}

	public BlockIEBase setFlammable(boolean b)
	{
		this.isFlammable = b;
		return this;
	}
	
	public BlockIEBase setHasFlavour(boolean hasFlavour)
	{
		this.hasFlavour = hasFlavour;
		return this;
	}
	
	public BlockIEBase setMetaLightOpacity(int meta, int opacity)
	{
		if(meta>=0&&meta<this.lightOpacities.length)
			this.lightOpacities[meta]=opacity;
		return this;
	}
	
	/**
	 * @param resistance the final explosion resistance, unlike the scaled value of setResistance
	 */
	public BlockIEBase setMetaStrength(int meta, float hardness, float resistance)
	{
		if(this.metaHardness==null)
		{
			this.metaHardness = new Float[16];
			this.metaResistance = new Float[16];
		}
		this.metaHardness[meta] = hardness;
		this.metaResistance[meta] = resistance;
		return this;
	}

	/** Sets the strength of all metadata without one of their own; the resistance is the final one, see {@link #setMetaStrength} */
	public BlockIEBase setStrength(float hardness, float resistance)
	{
		this.setHardness(hardness);
		this.blockResistance = resistance*5;
		return this;
	}

	/** The block drops itself without the right tool */
	public BlockIEBase setMetaToolNotRequired(int meta)
	{
		this.metasWithoutTool |= 1<<meta;
		return this;
	}

	/** Gives a metadata several looks, taken from textures that end in 0, 1, 2... */
	public BlockIEBase setMetaVariants(int meta, String texture, int amount)
	{
		this.variantTextures[meta] = texture;
		this.variants[meta] = new IIcon[amount];
		return this;
	}

	/** Chooses between looks by position, so that everything made of a block repeats its pattern */
	public static int getVariant(int x, int y, int z, int amount)
	{
		long hash = (x*3129871)^z*116129781L^y;
		hash = hash*hash*42317861L+hash*11L;
		return (int)((hash>>16&0x7fffffff)%amount);
	}

	public boolean hasVariants(int meta)
	{
		return variants[meta]!=null;
	}

	public float getHardness(int meta)
	{
		return metaHardness==null||metaHardness[meta]==null?this.blockHardness: metaHardness[meta];
	}

	public float getResistance(int meta)
	{
		return metaResistance==null||metaResistance[meta]==null?this.blockResistance/5: metaResistance[meta];
	}

	@Override
	public float getBlockHardness(World world, int x, int y, int z)
	{
		return getHardness(world.getBlockMetadata(x, y, z));
	}

	@Override
	public float getExplosionResistance(Entity entity, World world, int x, int y, int z, double explosionX, double explosionY, double explosionZ)
	{
		return getResistance(world.getBlockMetadata(x, y, z));
	}

	void adjustSound()
	{
		if(this.blockMaterial==Material.anvil)
			this.stepSound = Block.soundTypeAnvil;
		else if(this.blockMaterial==Material.carpet||this.blockMaterial==Material.cloth)
			this.stepSound = Block.soundTypeCloth;
		else if(this.blockMaterial==Material.glass||this.blockMaterial==Material.ice)
			this.stepSound = Block.soundTypeGlass;
		else if(this.blockMaterial==Material.grass||this.blockMaterial==Material.tnt||this.blockMaterial==Material.plants||this.blockMaterial==Material.vine)
			this.stepSound = Block.soundTypeGrass;
		else if(this.blockMaterial==Material.ground)
			this.stepSound = Block.soundTypeGravel;
		else if(this.blockMaterial==Material.iron)
			this.stepSound = Block.soundTypeMetal;
		else if(this.blockMaterial==Material.sand)
			this.stepSound = Block.soundTypeSand;
		else if(this.blockMaterial==Material.snow)
			this.stepSound = Block.soundTypeSnow;
		else if(this.blockMaterial==Material.rock)
			this.stepSound = Block.soundTypeStone;
		else if(this.blockMaterial==Material.wood||this.blockMaterial==Material.cactus)
			this.stepSound = Block.soundTypeWood;
	}

	@Override
    public int getLightOpacity(IBlockAccess world, int x, int y, int z)
    {
		if (!(world instanceof World))
			return getLightOpacity();
		World w = (World) world;
		if (!w.blockExists(x, y, z))
			return getLightOpacity();
		int meta = world.getBlockMetadata(x,y,z);
		if(meta>=0&&meta<this.lightOpacities.length)
			return this.lightOpacities[meta];
        return getLightOpacity();
    }
	@Override
    public int colorMultiplier(IBlockAccess world, int x, int y, int z)
    {
		TileEntity tile = world.getTileEntity(x, y, z);
		if(tile instanceof IColouredTile)
			((IColouredTile)tile).getColour();
        return 16777215;
    }
	
	@Override
	public int damageDropped(int meta)
	{
		return meta;
	}
	/** Blocks that became blocks of their own leave an empty name */
	public boolean isUsed(int meta)
	{
		return meta<subNames.length && !subNames[meta].isEmpty();
	}
	@Override
	public void getSubBlocks(Item item, CreativeTabs tab, List list)
	{
		for(int i=0; i<subNames.length; i++)
			if(isUsed(i))
				list.add(new ItemStack(item, 1, i));
	}
	@Override
	public boolean isFlammable(IBlockAccess world, int x, int y, int z, ForgeDirection face)
	{
		return isFlammable;
	}
	@Override
	public int getFlammability(IBlockAccess world, int x, int y, int z, ForgeDirection face)
	{
		return isFlammable?20:0;
	}
	@Override
	public int getFireSpreadSpeed(IBlockAccess world, int x, int y, int z, ForgeDirection face)
	{
		return isFlammable?5:0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta)
	{
		if(meta<icons.length)
			return icons[meta][getSideForTexture(side)];
		return null;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side)
	{
		return getIcon(world, x, y, z, side, world.getBlockMetadata(x, y, z));
	}
	/** The icon that the given metadata would show at this position, also used by the slabs, stairs and walls made of it */
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side, int meta)
	{
		if(meta<variants.length && variants[meta]!=null)
		{
			return variants[meta][getVariant(x, y, z, variants[meta].length)];
		}
		return getIcon(side, meta);
	}
	@SideOnly(Side.CLIENT)
	protected void registerVariants(IIconRegister iconRegister)
	{
		for(int i=0; i<variants.length; i++)
			if(variants[i]!=null)
			{
				for(int j=0; j<variants[i].length; j++)
					variants[i][j] = iconRegister.registerIcon("immersiveengineering:"+variantTextures[i]+j);
				java.util.Arrays.fill(icons[i], variants[i][0]);
			}
	}
	protected int getSideForTexture(int side)
	{
		if(iconDimensions==2)
			return side==0||side==1?0: 1;
		if(iconDimensions==4)
			return side<2?side: side==2||side==3?2: 3;
		return Math.min(side, iconDimensions-1);
	}


	public abstract boolean allowHammerHarvest(int metadata);
	@Override
	public boolean isToolEffective(String type, int metadata)
	{
		if(Lib.TOOL_HAMMER.equals(type) && allowHammerHarvest(metadata))
			return true;
		return super.isToolEffective(type, metadata);
	}
	@Override
	public boolean canHarvestBlock(EntityPlayer player, int meta)
	{
		if (this.getMaterial().isToolNotRequired() || (metasWithoutTool>>meta&1)==1)
			return true;
		ItemStack stack = player.inventory.getCurrentItem();
		if(stack!=null && stack.getItem().getToolClasses(stack).contains(Lib.TOOL_HAMMER) && this.allowHammerHarvest(meta))
			return this.getHarvestLevel(meta)<stack.getItem().getHarvestLevel(stack, Lib.TOOL_HAMMER);
		return super.canHarvestBlock(player, meta);
	}


	@Override
	public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 vec0, Vec3 vec1)
	{
		this.setBlockBoundsBasedOnState(world, x, y, z);
		Vec3 playerVec = vec0;
		vec0 = vec0.addVector((double)(-x), (double)(-y), (double)(-z));
		vec1 = vec1.addVector((double)(-x), (double)(-y), (double)(-z));
		if(this instanceof ICustomBoundingboxes)
		{
			ArrayList<AxisAlignedBB> list = ((ICustomBoundingboxes)this).addCustomSelectionBoxesToList(world, x,y,z);
			if(list.isEmpty())
				return this.doRayTraceOnBox(world, x, y, z, vec0, vec1, AxisAlignedBB.getBoundingBox(minX,minY,minZ, maxX,maxY,maxZ));
			MovingObjectPosition hit = null;
			double dist = 0;
			for(AxisAlignedBB aabb : list)
			{
				MovingObjectPosition mop = this.doRayTraceOnBox(world, x, y, z, vec0, vec1, aabb);
				if(mop!=null)
				{
					double newDist = playerVec.distanceTo(mop.hitVec);
					if(hit==null||newDist<dist)
					{
						hit = mop;
						dist = newDist;
					}
				}
			}
			return hit;
		}
		else
			return this.doRayTraceOnBox(world, x, y, z, vec0, vec1, AxisAlignedBB.getBoundingBox(minX,minY,minZ, maxX,maxY,maxZ));
	}

	protected MovingObjectPosition doRayTraceOnBox(World world, int x, int y, int z,Vec3 vec0, Vec3 vec1, AxisAlignedBB box)
	{
		Vec3 vecMinX = vec0.getIntermediateWithXValue(vec1, box.minX);
		Vec3 vecMaxX = vec0.getIntermediateWithXValue(vec1, box.maxX);
		Vec3 vecMinY = vec0.getIntermediateWithYValue(vec1, box.minY);
		Vec3 vecMaxY = vec0.getIntermediateWithYValue(vec1, box.maxY);
		Vec3 vecMinZ = vec0.getIntermediateWithZValue(vec1, box.minZ);
		Vec3 vecMaxZ = vec0.getIntermediateWithZValue(vec1, box.maxZ);

		if (!this.isVecInsideYZBounds(world,x,y,z, vecMinX, box))
			vecMinX = null;
		if (!this.isVecInsideYZBounds(world,x,y,z, vecMaxX, box))
			vecMaxX = null;
		if (!this.isVecInsideXZBounds(world,x,y,z, vecMinY, box))
			vecMinY = null;
		if (!this.isVecInsideXZBounds(world,x,y,z, vecMaxY, box))
			vecMaxY = null;
		if (!this.isVecInsideXYBounds(world,x,y,z, vecMinZ, box))
			vecMinZ = null;
		if (!this.isVecInsideXYBounds(world,x,y,z, vecMaxZ, box))
			vecMaxZ = null;

		Vec3 vec38 = null;

		if (vecMinX != null && (vec38 == null || vec0.squareDistanceTo(vecMinX) < vec0.squareDistanceTo(vec38)))
			vec38 = vecMinX;
		if (vecMaxX != null && (vec38 == null || vec0.squareDistanceTo(vecMaxX) < vec0.squareDistanceTo(vec38)))
			vec38 = vecMaxX;
		if (vecMinY != null && (vec38 == null || vec0.squareDistanceTo(vecMinY) < vec0.squareDistanceTo(vec38)))
			vec38 = vecMinY;
		if (vecMaxY != null && (vec38 == null || vec0.squareDistanceTo(vecMaxY) < vec0.squareDistanceTo(vec38)))
			vec38 = vecMaxY;
		if (vecMinZ != null && (vec38 == null || vec0.squareDistanceTo(vecMinZ) < vec0.squareDistanceTo(vec38)))
			vec38 = vecMinZ;
		if (vecMaxZ != null && (vec38 == null || vec0.squareDistanceTo(vecMaxZ) < vec0.squareDistanceTo(vec38)))
			vec38 = vecMaxZ;

		if (vec38 == null)
			return null;
		else
		{
			byte b0 = -1;
			if (vec38 == vecMinX)
				b0 = 4;
			if (vec38 == vecMaxX)
				b0 = 5;
			if (vec38 == vecMinY)
				b0 = 0;
			if (vec38 == vecMaxY)
				b0 = 1;
			if (vec38 == vecMinZ)
				b0 = 2;
			if (vec38 == vecMaxZ)
				b0 = 3;
			return new MovingObjectPosition(x, y, z, b0, vec38.addVector((double)x, (double)y, (double)z));
		}
	}
	protected boolean isVecInsideYZBounds(World world, int x, int y, int z, Vec3 vec, AxisAlignedBB box)
	{
		return vec == null ? false : vec.yCoord>=box.minY && vec.yCoord<=box.maxY && vec.zCoord>=box.minZ && vec.zCoord<=box.maxZ;
	}
	protected boolean isVecInsideXZBounds(World world, int x, int y, int z, Vec3 vec, AxisAlignedBB box)
	{
		return vec == null ? false : vec.xCoord>=box.minX && vec.xCoord<=box.maxX && vec.zCoord>=box.minZ && vec.zCoord<=box.maxZ;
	}
	protected boolean isVecInsideXYBounds(World world, int x, int y, int z, Vec3 vec, AxisAlignedBB box)
	{
		return vec == null ? false : vec.xCoord>=box.minX && vec.xCoord<=box.maxX && vec.yCoord>=box.minY && vec.yCoord<=box.maxY;
	}
	protected void addCollisionBox(World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity ent)
	{
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x+this.minX, y+this.minY, z+this.minZ, x+this.maxX, y+this.maxY, z+this.maxZ);
		if (box != null && aabb.intersectsWith(box))
			list.add(box);
	}

	public static class BlockIESimple extends BlockIEBase
	{
		public BlockIESimple(String name, Material mat, Class<? extends ItemBlockIEBase> itemBlock, String... subNames)
		{
			super(name, mat, 1, itemBlock, subNames);
			for(int i=0;i<subNames.length;i++)
				this.setMetaLightOpacity(i, 255);
		}

		@Override
		public void registerBlockIcons(IIconRegister iconRegister)
		{
			for(int i=0;i<subNames.length;i++)
				icons[i][0] = iconRegister.registerIcon("immersiveengineering:"+name+"_"+subNames[i]);
		}

		@Override
		public boolean hasTileEntity(int metadata)
		{
			return false;
		}
		@Override
		public TileEntity createNewTileEntity(World p_149915_1_, int p_149915_2_)
		{
			return null;
		}
		@Override
		public boolean allowHammerHarvest(int metadata)
		{
			return false;
		}
	}
}