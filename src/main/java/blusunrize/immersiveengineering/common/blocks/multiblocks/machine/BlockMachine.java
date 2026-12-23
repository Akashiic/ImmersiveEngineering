package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.ForgeHooksClient;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;

/** Every block of a formed multiblock. The metadata is front-2 | mirrored&lt;&lt;2 | active&lt;&lt;3. */
public class BlockMachine extends BlockIEShaped
{
	public final MultiblockTemplate template;
	/** Whether it looks different while it works */
	private final boolean showsActivity;
	private boolean translucent;
	/** The parts of the model for a picture, or null for all */
	private String wholeParts;

	/** Of metal, with a model that may leave gaps */
	public static BlockMachine metal(String canonId, MultiblockTemplate template)
	{
		return new BlockMachine(canonId, template, Material.iron, soundTypeMetal, 3, 15, false, false);
	}
	/** Of stone */
	public static BlockMachine stone(String canonId, MultiblockTemplate template, boolean solid)
	{
		return new BlockMachine(canonId, template, Material.rock, soundTypeStone, 2, 20, solid, true);
	}

	private BlockMachine(String canonId, MultiblockTemplate template, Material material, SoundType sound, float hardness, float resistance, boolean solid, boolean showsActivity)
	{
		super(canonId, canonId, material, sound, hardness, resistance, ItemBlockMachine.class, canonId);
		this.template = template;
		this.showsActivity = showsActivity;
		template.setBlock(this);
		this.setHarvestLevel("pickaxe", 0);
		this.setLightOpacity(solid?255: 0);
		this.lightOpacities[0] = solid?255: 0;
	}

	/** Only seen by those who look at a machine with another mod */
	public static class ItemBlockMachine extends ItemBlockIEBase
	{
		public ItemBlockMachine(Block block)
		{
			super(block);
		}
		@Override
		public String getItemStackDisplayName(ItemStack stack)
		{
			return StatCollector.translateToLocal("block.immersiveengineering."+((BlockMachine)field_150939_a).subNames[0]);
		}
	}

	/** Only shows some parts of the model in a picture */
	public BlockMachine showing(String parts)
	{
		this.wholeParts = parts;
		return this;
	}
	/** Has parts that belong to the second render pass; to be told apart by {@link TileEntityMachine#getVisibleParts} */
	public BlockMachine translucent()
	{
		this.translucent = true;
		return this;
	}

	static int getMeta(Orientation orientation, boolean active)
	{
		return orientation.index()|(active?8: 0);
	}
	private static TileEntityMachine getPart(IBlockAccess world, int x, int y, int z)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TileEntityMachine&&((TileEntityMachine)tile).pos>=0?(TileEntityMachine)tile: null;
	}

	@Override
	public void getSubBlocks(Item item, CreativeTabs tab, List list)
	{
		//Only to be built
	}
	@Override
	public boolean hasTileEntity(int meta)
	{
		return true;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		TileEntityMachine tile = template.createTile();
		tile.setPlace(meta);
		return tile;
	}
	@Override
	public int getLightOpacity(IBlockAccess world, int x, int y, int z)
	{
		return getLightOpacity();
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		TileEntityMachine tile = getPart(world, x, y, z);
		if(tile==null)
			boxes.add(box(0, 0, 0, 1, 1, 1));
		else
			boxes.addAll(tile.getShape(!collision).boxes);
	}
	@Override
	public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, net.minecraft.util.Vec3 from, net.minecraft.util.Vec3 to)
	{
		//Without any box, the usual way would take the whole block
		return getShape(world, x, y, z, false).isEmpty()?null: super.collisionRayTrace(world, x, y, z, from, to);
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		String properties = "facing="+SIDES[(meta&3)+2];
		if(template.isMirrorable())
			properties += ",mirrored="+((meta&4)!=0);
		if(showsActivity)
			properties += ",active="+((meta&8)!=0);
		return properties;
	}
	@Override
	public String getLook(IBlockAccess world, int x, int y, int z)
	{
		TileEntityMachine tile = getPart(world, x, y, z);
		if(tile==null)
			return null;
		Cell offset = tile.getCell().minus(template.master);
		TileEntityMachine master = tile.master();
		String parts = master==null?null: master.getVisibleParts(tile.getCell(), translucent?ForgeHooksClient.getWorldRenderPass(): 0);
		return super.getLook(world, x, y, z)+(parts==null?"": "{"+parts+"}")+"@"+(tile.mirrored?-offset.x: offset.x)+","+offset.y+","+offset.z;
	}

	/** For a picture of the whole machine */
	public String getWholeLook()
	{
		return canonId+"[facing=north,mirrored=false,active=false]"+(wholeParts==null?"": "{"+wholeParts+"}");
	}
	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderBlockPass()
	{
		return translucent?1: 0;
	}
	@Override
	public boolean canRenderInPass(int pass)
	{
		return pass==0||translucent;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		TileEntityMachine tile = getPart(world, x, y, z);
		return tile!=null&&tile.onActivated(player, side, hitX, hitY, hitZ);
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor)
	{
		TileEntityMachine tile = getPart(world, x, y, z);
		if(tile!=null)
			tile.onNeighborChange();
	}
	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity)
	{
		TileEntityMachine tile = getPart(world, x, y, z);
		TileEntityMachine master = tile==null?null: tile.master();
		if(master!=null)
			master.onEntityInside(tile.getCell(), entity);
	}
	@Override
	public boolean hasComparatorInputOverride()
	{
		return true;
	}
	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side)
	{
		TileEntityMachine tile = getPart(world, x, y, z);
		return tile==null?0: tile.getComparatorValue();
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune)
	{
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		TileEntityMachine tile = getPart(world, x, y, z);
		if(tile!=null)
			tile.addAllDrops(drops);
		return drops;
	}
	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest)
	{
		//The tile has to stay until the drops are known
		return willHarvest||super.removedByPlayer(world, player, x, y, z, false);
	}
	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta)
	{
		super.harvestBlock(world, player, x, y, z, meta);
		world.setBlockToAir(x, y, z);
	}
	@Override
	protected boolean canSilkHarvest()
	{
		return false;
	}
	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta)
	{
		TileEntityMachine tile = getPart(world, x, y, z);
		if(tile!=null)
			tile.disassemble();
		super.breakBlock(world, x, y, z, block, meta);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public Item getItem(World world, int x, int y, int z)
	{
		ItemStack stack = getPickBlock(null, world, x, y, z);
		return stack==null?null: stack.getItem();
	}
	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z)
	{
		TileEntityMachine tile = getPart(world, x, y, z);
		return tile==null?null: tile.getOriginalBlock();
	}
	@Override
	public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z)
	{
		return false;
	}
	@Override
	public boolean allowHammerHarvest(int meta)
	{
		return true;
	}
}
