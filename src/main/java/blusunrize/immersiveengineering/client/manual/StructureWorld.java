package blusunrize.immersiveengineering.client.manual;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.profiler.Profiler;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntPredicate;

/** Holds nothing but the blocks of a structure, in full light. The first corner is at 0, 0, 0 */
class StructureWorld extends World
{
	private static class Content
	{
		private final Block block;
		private int meta;
		private TileEntity tile;

		private Content(Block block, int meta)
		{
			this.block = block;
			this.meta = meta;
		}
	}

	private final Map<ChunkCoordinates, Content> blocks = new HashMap<ChunkCoordinates, Content>();
	int width;
	int height;
	int depth;
	/** Which blocks are visible */
	IntPredicate filter = index -> true;

	StructureWorld()
	{
		super(null, "structure", new WorldProviderSurface(), new WorldSettings(0, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT), new Profiler());
		provider.worldObj = this;
		isRemote = true;
	}

	int indexOf(int x, int y, int z)
	{
		return (y*width+x)*depth+z;
	}
	boolean isEmpty(int index)
	{
		return !blocks.containsKey(new ChunkCoordinates(index/depth%width, index/depth/width, index%depth));
	}
	private Content get(int x, int y, int z)
	{
		Content content = blocks.get(new ChunkCoordinates(x, y, z));
		return content!=null&&filter.test(indexOf(x, y, z))?content: null;
	}

	@Override
	public Block getBlock(int x, int y, int z)
	{
		Content content = get(x, y, z);
		return content==null?Blocks.air: content.block;
	}
	@Override
	public int getBlockMetadata(int x, int y, int z)
	{
		Content content = get(x, y, z);
		return content==null?0: content.meta;
	}
	@Override
	public TileEntity getTileEntity(int x, int y, int z)
	{
		Content content = get(x, y, z);
		if(content==null)
			return null;
		if(content.tile==null&&content.block.hasTileEntity(content.meta))
			setTileEntity(x, y, z, content.block.createTileEntity(this, content.meta));
		return content.tile;
	}

	@Override
	public boolean setBlock(int x, int y, int z, Block block, int meta, int flags)
	{
		if(block==null||block==Blocks.air)
			return blocks.remove(new ChunkCoordinates(x, y, z))!=null;
		blocks.put(new ChunkCoordinates(x, y, z), new Content(block, meta));
		width = Math.max(width, x+1);
		height = Math.max(height, y+1);
		depth = Math.max(depth, z+1);
		return true;
	}
	@Override
	public boolean setBlockMetadataWithNotify(int x, int y, int z, int meta, int flags)
	{
		Content content = get(x, y, z);
		if(content==null)
			return false;
		content.meta = meta;
		return true;
	}
	@Override
	public void setTileEntity(int x, int y, int z, TileEntity tile)
	{
		Content content = get(x, y, z);
		if(content==null)
			return;
		content.tile = tile;
		if(tile!=null)
		{
			tile.setWorldObj(this);
			tile.xCoord = x;
			tile.yCoord = y;
			tile.zCoord = z;
			//Validating it would make it known to networks
		}
	}
	@Override
	public void removeTileEntity(int x, int y, int z)
	{
		Content content = get(x, y, z);
		if(content!=null)
			content.tile = null;
	}

	@Override
	public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean ifUnloaded)
	{
		return getBlock(x, y, z).isSideSolid(this, x, y, z, side);
	}
	@Override
	public boolean blockExists(int x, int y, int z)
	{
		return true;
	}
	@Override
	protected boolean chunkExists(int x, int z)
	{
		return true;
	}
	@Override
	public BiomeGenBase getBiomeGenForCoords(int x, int z)
	{
		return BiomeGenBase.plains;
	}
	@Override
	public BiomeGenBase getBiomeGenForCoordsBody(int x, int z)
	{
		return BiomeGenBase.plains;
	}
	@Override
	public int getLightBrightnessForSkyBlocks(int x, int y, int z, int min)
	{
		return 15<<20|15<<4;
	}
	@Override
	public float getLightBrightness(int x, int y, int z)
	{
		return 1;
	}
	@Override
	public int getBlockLightValue(int x, int y, int z)
	{
		return 15;
	}
	@Override
	public int getSavedLightValue(EnumSkyBlock kind, int x, int y, int z)
	{
		return 15;
	}
	@Override
	public boolean updateLightByType(EnumSkyBlock kind, int x, int y, int z)
	{
		return false;
	}
	@Override
	public void markBlockForUpdate(int x, int y, int z)
	{
	}
	@Override
	public void markTileEntityChunkModified(int x, int y, int z, TileEntity tile)
	{
	}
	@Override
	public void notifyBlocksOfNeighborChange(int x, int y, int z, Block block)
	{
	}
	@Override
	public void func_147453_f(int x, int y, int z, Block block)
	{
	}
	@Override
	public void addBlockEvent(int x, int y, int z, Block block, int id, int value)
	{
	}
	@Override
	public boolean spawnEntityInWorld(Entity entity)
	{
		return false;
	}
	@Override
	public Entity getEntityByID(int id)
	{
		return null;
	}
	@Override
	public ChunkCoordinates getSpawnPoint()
	{
		return new ChunkCoordinates(0, 0, 0);
	}
	@Override
	protected IChunkProvider createChunkProvider()
	{
		return null;
	}
	@Override
	protected int func_152379_p()
	{
		return 0;
	}
}
