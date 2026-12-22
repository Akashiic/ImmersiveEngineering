package blusunrize.immersiveengineering.client.render;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.connectors.BlockFeedthrough;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityFeedthrough;

/** The middle is drawn by whatever draws the block that it was */
public class BlockRenderFeedthrough implements ISimpleBlockRenderingHandler
{
	public static final int renderID = RenderingRegistry.getNextAvailableRenderId();

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		if(!(tile instanceof TileEntityFeedthrough))
			return false;
		TileEntityFeedthrough feedthrough = (TileEntityFeedthrough)tile;
		int pass = ForgeHooksClient.getWorldRenderPass();
		if(feedthrough.offset!=0)
			return pass<=0 && BlockRenderCanon.renderLook(world, x, y, z, block, ((BlockFeedthrough)block).getLook(world, x, y, z), renderer);
		if(pass>=0 && !feedthrough.middle.canRenderInPass(pass))
			return false;
		RenderBlocks disguised = new RenderBlocks(new Disguise(world, feedthrough));
		disguised.overrideBlockTexture = renderer.overrideBlockTexture;
		disguised.renderAllFaces = true;
		return disguised.renderBlockByRenderType(feedthrough.middle, x, y, z);
	}
	@Override
	public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer)
	{
	}
	@Override
	public boolean shouldRender3DInInventory(int modelId)
	{
		return false;
	}
	@Override
	public int getRenderId()
	{
		return renderID;
	}

	/** The world with the original block at its place */
	private static class Disguise implements IBlockAccess
	{
		private final IBlockAccess world;
		private final TileEntityFeedthrough tile;

		Disguise(IBlockAccess world, TileEntityFeedthrough tile)
		{
			this.world = world;
			this.tile = tile;
		}
		private boolean isHere(int x, int y, int z)
		{
			return x==tile.xCoord && y==tile.yCoord && z==tile.zCoord;
		}

		@Override
		public Block getBlock(int x, int y, int z)
		{
			return isHere(x, y, z)?tile.middle: world.getBlock(x, y, z);
		}
		@Override
		public int getBlockMetadata(int x, int y, int z)
		{
			return isHere(x, y, z)?tile.middleMeta: world.getBlockMetadata(x, y, z);
		}
		@Override
		public TileEntity getTileEntity(int x, int y, int z)
		{
			return isHere(x, y, z)?null: world.getTileEntity(x, y, z);
		}
		@Override
		public int getLightBrightnessForSkyBlocks(int x, int y, int z, int min)
		{
			return world.getLightBrightnessForSkyBlocks(x, y, z, min);
		}
		@Override
		public int isBlockProvidingPowerTo(int x, int y, int z, int side)
		{
			return world.isBlockProvidingPowerTo(x, y, z, side);
		}
		@Override
		public boolean isAirBlock(int x, int y, int z)
		{
			return world.isAirBlock(x, y, z);
		}
		@Override
		public BiomeGenBase getBiomeGenForCoords(int x, int z)
		{
			return world.getBiomeGenForCoords(x, z);
		}
		@Override
		public int getHeight()
		{
			return world.getHeight();
		}
		@Override
		public boolean extendedLevelsInChunkCache()
		{
			return world.extendedLevelsInChunkCache();
		}
		@Override
		public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean _default)
		{
			return isHere(x, y, z)?tile.middle.isSideSolid(this, x, y, z, side): world.isSideSolid(x, y, z, side, _default);
		}
	}
}
