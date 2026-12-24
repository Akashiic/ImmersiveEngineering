package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.client.canon.CanonModels;
import blusunrize.immersiveengineering.client.render.BlockRenderCanon;
import blusunrize.immersiveengineering.common.blocks.BlockIEBase;
import blusunrize.immersiveengineering.common.blocks.ICanonBlock;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.ICustomBoundingboxes;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A block with a canonical model and a shape made of boxes */
public abstract class BlockIEShaped extends BlockIEBase implements ICanonBlock, ICustomBoundingboxes
{
	/** The values of canonical properties, by the numbers of our sides */
	public static final String[] SIDES = {"down", "up", "north", "south", "west", "east"};

	protected final String canonId;

	/** @param canonId the canonical name, without the domain */
	protected BlockIEShaped(String name, String canonId, Material material, SoundType sound, float hardness, float resistance)
	{
		this(name, canonId, material, sound, hardness, resistance, ItemBlockIEBase.class, canonId);
	}
	protected BlockIEShaped(String name, String canonId, Material material, SoundType sound, float hardness, float resistance, Class<? extends ItemBlockIEBase> itemBlock, String... subNames)
	{
		super(name, material, 1, itemBlock, subNames);
		this.canonId = canonId;
		this.setStepSound(sound);
		this.setStrength(hardness, resistance);
		this.setLightOpacity(0);
		if(material==Material.iron)
			this.setHarvestLevel("pickaxe", 0);
		else if(material==Material.wood)
			this.setHarvestLevel("axe", 0);
	}

	/**
	 * @param collision false for the shape to look at, true for the one to walk against
	 * @param boxes     to be filled with boxes from 0 to 1
	 */
	protected abstract void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes);

	/** The canonical properties of the block, such as "facing=north,open=true" */
	protected abstract String getProperties(IBlockAccess world, int x, int y, int z, int meta);

	/** Only the position with the block itself has a shape */
	public List<AxisAlignedBB> getShape(IBlockAccess world, int x, int y, int z, boolean collision)
	{
		List<AxisAlignedBB> boxes = new ArrayList<AxisAlignedBB>();
		if(world.getBlock(x, y, z)==this)
			addShape(world, x, y, z, world.getBlockMetadata(x, y, z), collision, boxes);
		return boxes;
	}

	protected static AxisAlignedBB box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ)
	{
		return AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
	}
	/** Turns a box that is meant for a block that faces north */
	protected static AxisAlignedBB turn(AxisAlignedBB box, int facing)
	{
		switch(facing)
		{
			case 3:
				return box(1-box.maxX, box.minY, 1-box.maxZ, 1-box.minX, box.maxY, 1-box.minZ);
			case 4:
				return box(box.minZ, box.minY, 1-box.maxX, box.maxZ, box.maxY, 1-box.minX);
			case 5:
				return box(1-box.maxZ, box.minY, box.minX, 1-box.minZ, box.maxY, box.maxX);
			default:
				return box;
		}
	}
	/** The horizontal side that an entity looks to */
	public static int getLookedAtSide(EntityLivingBase entity)
	{
		int quarter = MathHelper.floor_double(entity.rotationYaw*4/360+.5)&3;
		return quarter==0?3: quarter==1?4: quarter==2?2: 5;
	}
	public static int opposite(int side)
	{
		return side^1;
	}
	/** The next horizontal side, clockwise as seen from above */
	public static int clockwise(int side)
	{
		return side==2?5: side==5?3: side==3?4: 2;
	}

	private static AxisAlignedBB getUnion(List<AxisAlignedBB> boxes)
	{
		AxisAlignedBB union = null;
		for(AxisAlignedBB box : boxes)
			union = union==null?box.copy(): union.func_111270_a(box);
		return union;
	}

	@Override
	public ArrayList<AxisAlignedBB> addCustomSelectionBoxesToList(World world, int x, int y, int z)
	{
		return new ArrayList<AxisAlignedBB>(getShape(world, x, y, z, false));
	}
	@Override
	public boolean addSpecifiedSubBox(World world, int x, int y, int z, EntityPlayer player, AxisAlignedBB box, Vec3 hitVec, ArrayList<AxisAlignedBB> list)
	{
		return false;
	}
	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z)
	{
		AxisAlignedBB union = getUnion(getShape(world, x, y, z, false));
		if(union==null)
			this.setBlockBounds(0, 0, 0, 1, 1, 1);
		else
			this.setBlockBounds((float)union.minX, (float)union.minY, (float)union.minZ, (float)union.maxX, (float)union.maxY, (float)union.maxZ);
	}
	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list, Entity entity)
	{
		for(AxisAlignedBB box : getShape(world, x, y, z, true))
		{
			AxisAlignedBB placed = box.getOffsetBoundingBox(x, y, z);
			if(placed.intersectsWith(mask))
				list.add(placed);
		}
	}
	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z)
	{
		List<AxisAlignedBB> shape = getShape(world, x, y, z, true);
		AxisAlignedBB union = getUnion(shape);
		if(union==null)
			return null;
		//Items are pushed out of blocks whose box is at least as big as a full one
		if(shape.size()>1 && union.getAverageEdgeLength()>=1)
			union = union.contract(.001, .001, .001);
		return union.getOffsetBoundingBox(x, y, z);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z)
	{
		AxisAlignedBB union = getUnion(getShape(world, x, y, z, false));
		return (union==null?box(0, 0, 0, 1, 1, 1): union).getOffsetBoundingBox(x, y, z);
	}
	@Override
	public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side)
	{
		for(AxisAlignedBB box : getShape(world, x, y, z, true))
		{
			boolean acrossX = side.offsetX!=0||box.minX<=0&&box.maxX>=1;
			boolean acrossY = side.offsetY!=0||box.minY<=0&&box.maxY>=1;
			boolean acrossZ = side.offsetZ!=0||box.minZ<=0&&box.maxZ>=1;
			boolean reaches = side==ForgeDirection.DOWN?box.minY<=0: side==ForgeDirection.UP?box.maxY>=1: side==ForgeDirection.NORTH?box.minZ<=0:
					side==ForgeDirection.SOUTH?box.maxZ>=1: side==ForgeDirection.WEST?box.minX<=0: box.maxX>=1;
			if(acrossX && acrossY && acrossZ && reaches)
				return true;
		}
		return false;
	}

	@Override
	public String getLook(IBlockAccess world, int x, int y, int z)
	{
		return canonId+"["+getProperties(world, x, y, z, world.getBlockMetadata(x, y, z))+"]";
	}
	@Override
	public String getItemLook(int damage)
	{
		return canonId;
	}
	@Override
	public int getTint(IBlockAccess world, int x, int y, int z, int index, String part)
	{
		return 0xffffff;
	}
	@Override
	public int getItemTint(ItemStack stack, int damage, int index, String part)
	{
		return 0xffffff;
	}

	@Override
	public int damageDropped(int meta)
	{
		return 0;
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
	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderType()
	{
		return BlockRenderCanon.renderID;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconRegister)
	{
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta)
	{
		return CanonModels.getIcon(canonId);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side)
	{
		return !world.getBlock(x, y, z).isOpaqueCube();
	}

	@Override
	public boolean hasTileEntity(int meta)
	{
		return false;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		return null;
	}
	@Override
	public boolean allowHammerHarvest(int meta)
	{
		return this.getMaterial()==Material.iron;
	}
}
