package blusunrize.immersiveengineering.common.blocks.devices;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.util.Utils;

/** All blocks that are not cubes of plain material; what they do is in their {@link TileEntityDevice} */
public class BlockDevice extends BlockIEShaped
{
	final Placement placement;
	private final Supplier<? extends TileEntityDevice> tile;
	private int parts = 1;
	private boolean solid = false;
	private boolean glass = false;
	private boolean comparator = false;

	public BlockDevice(String name, String canonId, Material material, SoundType sound, float hardness, float resistance, Supplier<? extends TileEntityDevice> tile, Placement placement)
	{
		this(name, canonId, material, sound, hardness, resistance, ItemBlockDevice.class, tile, placement);
	}
	public BlockDevice(String name, String canonId, Material material, SoundType sound, float hardness, float resistance, Class<? extends ItemBlockDevice> itemBlock,
			Supplier<? extends TileEntityDevice> tile, Placement placement)
	{
		super(name, canonId, material, sound, hardness, resistance, itemBlock, canonId);
		this.tile = tile;
		this.placement = placement;
	}
	public static BlockDevice metal(String name, String canonId, Supplier<? extends TileEntityDevice> tile, Placement placement)
	{
		return new BlockDevice(name, canonId, Material.iron, soundTypeMetal, 3, 15, tile, placement);
	}
	public static BlockDevice metal(String name, String canonId, Class<? extends ItemBlockDevice> itemBlock, Supplier<? extends TileEntityDevice> tile, Placement placement)
	{
		return new BlockDevice(name, canonId, Material.iron, soundTypeMetal, 3, 15, itemBlock, tile, placement);
	}
	public static BlockDevice wood(String name, String canonId, Supplier<? extends TileEntityDevice> tile, Placement placement)
	{
		BlockDevice block = new BlockDevice(name, canonId, Material.wood, soundTypeWood, 2, 5, tile, placement);
		block.setFlammable(true);
		return block;
	}
	/** A metal device of two blocks, with the second one before the first */
	public static BlockDevice metalAhead(String name, String canonId, Supplier<? extends TileEntityDevice> tile, Placement placement)
	{
		return new BlockDevice(name, canonId, Material.iron, soundTypeMetal, 3, 15, tile, placement)
		{
			@Override
			public int[] getPartOffset(int facing, int part)
			{
				ForgeDirection dir = ForgeDirection.getOrientation(facing);
				return new int[]{part*dir.offsetX, part*dir.offsetY, part*dir.offsetZ};
			}
		}.setParts(2);
	}
	/** For devices of several blocks, see {@link #getPartOffset} */
	public BlockDevice setParts(int parts)
	{
		this.parts = parts;
		return this;
	}
	/** For models that fill the whole block */
	public BlockDevice setSolid()
	{
		solid = true;
		setLightOpacity(255);
		setMetaLightOpacity(0, 255);
		return this;
	}
	/** For blocks that have another item */
	public BlockDevice setHidden()
	{
		setCreativeTab(null);
		return this;
	}
	/** For models with a part "glass" that is see-through */
	public BlockDevice setGlass()
	{
		glass = true;
		return this;
	}
	public BlockDevice setComparator()
	{
		comparator = true;
		return this;
	}
	public int getParts()
	{
		return parts;
	}
	/** Where a part is, from the first one. Usually, they are above each other. */
	public int[] getPartOffset(int facing, int part)
	{
		return new int[]{0, part, 0};
	}

	/** Where the first part goes. The block that was clicked must become one of the parts. */
	public int[] getOrigin(World world, int x, int y, int z, int facing, float hitX, float hitZ)
	{
		return new int[]{x, y, z};
	}

	/** Whether a part may go to a place besides the one that was clicked */
	public boolean canPlacePart(World world, int x, int y, int z)
	{
		return world.getBlock(x, y, z).isReplaceable(world, x, y, z);
	}

	protected static TileEntityDevice getTile(IBlockAccess world, int x, int y, int z)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TileEntityDevice && tile.getWorldObj()!=null?(TileEntityDevice)tile: null;
	}
	@Override
	public boolean hasTileEntity(int meta)
	{
		return true;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		return tile.get();
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		if(tile==null)
			return;
		if(collision)
			tile.addCollision(null, boxes);
		else
			tile.addShape(boxes);
	}
	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		if(tile!=null)
			tile.onEntityCollision(entity);
	}
	@Override
	public boolean isOpaqueCube()
	{
		return solid;
	}
	@Override
	public boolean renderAsNormalBlock()
	{
		return solid;
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "";
	}
	@Override
	public String getLook(IBlockAccess world, int x, int y, int z)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		return tile==null?null: tile.getLook(canonId);
	}
	@Override
	public int getTint(IBlockAccess world, int x, int y, int z, int index, String part)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		return tile==null?0xffffff: tile.getTint(part);
	}
	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z)
	{
		TileEntityDevice tile = world.getBlock(x, y, z)==this?getTile(world, x, y, z): null;
		return tile==null?0: tile.getLight();
	}
	/** Glass is drawn with the see-through blocks */
	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderBlockPass()
	{
		return glass?1: 0;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean canRenderInPass(int pass)
	{
		if(!glass)
			return pass==0;
		ForgeHooksClient.setRenderPass(pass);
		return true;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		ItemStack held = player.getCurrentEquippedItem();
		if(tile==null)
			return false;
		if(Utils.isHammer(held))
		{
			if(tile.useHammer(player, side, hitX, hitY, hitZ))
				return true;
			if(tile instanceof ISideConfig && ((ISideConfig)tile).toggleSide(player.isSneaking()?side^1: side, player))
				return true;
			if(tile.canHammerRotate(player, side))
			{
				int facing = placement.turn(tile.getFacing(), side, player.isSneaking());
				if(facing!=tile.getFacing() && !world.isRemote)
					rotate(world, x, y, z, tile, facing);
				if(facing!=tile.getFacing() || world.isRemote)
					return true;
			}
		}
		if(Utils.isScrewdriver(held) && tile.useScrewdriver(player, side))
			return true;
		return tile.activate(player, side, hitX, hitY, hitZ);
	}
	/** Turns all parts; the ones that would move must be free */
	protected boolean rotate(World world, int x, int y, int z, TileEntityDevice tile, int facing)
	{
		int old = tile.getFacing();
		TileEntityDevice[] all = new TileEntityDevice[parts];
		for(int i=0; i<parts; i++)
			all[i] = tile.getPart(i);
		for(TileEntityDevice part : all)
			if(part!=null)
				part.setFacing(facing);
		for(TileEntityDevice part : all)
			if(part!=null)
			{
				part.afterRotation(old, facing);
				part.markDirty();
				part.sendUpdate();
			}
		return true;
	}
	@Override
	public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		return tile!=null && !tile.canBeBrokenBy(player)?0: super.getPlayerRelativeBlockHardness(player, world, x, y, z);
	}
	@Override
	public boolean canEntityDestroy(IBlockAccess world, int x, int y, int z, Entity entity)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		return (tile==null || tile.canBeBrokenBy(entity)) && super.canEntityDestroy(world, x, y, z, entity);
	}
	/** For turntables and other mods */
	@Override
	public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection axis)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		if(tile==null || parts>1 || placement==Placement.NORTH || placement==Placement.DOWN || placement==Placement.VERTICAL || placement==Placement.POST)
			return false;
		int facing = Placement.turnAround(tile.getFacing(), axis.ordinal());
		if(facing==tile.getFacing() || facing<2 && placement.isHorizontal())
			return false;
		return world.isRemote || rotate(world, x, y, z, tile, facing);
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbour)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		if(tile!=null)
			tile.onNeighbourChange();
	}

	@Override
	public boolean canProvidePower()
	{
		return true;
	}
	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		return tile==null?0: tile.getWeakPower(side);
	}
	@Override
	public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		return tile==null?0: tile.getStrongPower(side);
	}
	@Override
	public boolean canConnectRedstone(IBlockAccess world, int x, int y, int z, int dir)
	{
		TileEntityDevice tile = dir<0?null: getTile(world, x, y, z);
		return tile!=null && tile.canConnectRedstone(new int[]{3, 4, 2, 5}[dir]);
	}
	@Override
	public boolean hasComparatorInputOverride()
	{
		return comparator;
	}
	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		return tile==null?0: Math.max(0, tile.getComparatorSignal());
	}

	/** The tile is needed for what is dropped, so the block goes after that */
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
		ItemStack drop = getDrop(world, x, y, z, harvesters.get());
		if(drop!=null)
			drops.add(drop);
		return drops;
	}
	private ItemStack getDrop(World world, int x, int y, int z, EntityPlayer player)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		TileEntityDevice first = tile==null?null: tile.getPart(0);
		ItemStack drop = first==null?null: first.getDrop(player);
		return drop==null?new ItemStack(this): drop;
	}
	/** Takes all parts away with the first */
	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		if(tile!=null)
			tile.onBroken();
		super.breakBlock(world, x, y, z, block, meta);
		if(tile==null || parts==1)
			return;
		int[] own = getPartOffset(meta&7, tile.dummy);
		for(int i=0; i<parts; i++)
		{
			int[] other = getPartOffset(meta&7, i);
			int px = x+other[0]-own[0], py = y+other[1]-own[1], pz = z+other[2]-own[2];
			if(i!=tile.dummy && world.getBlock(px, py, pz)==this)
				world.setBlockToAir(px, py, pz);
		}
	}
	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int value)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile!=null && tile.receiveClientEvent(id, value);
	}
	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player)
	{
		return getDrop(world, x, y, z, player);
	}
}
