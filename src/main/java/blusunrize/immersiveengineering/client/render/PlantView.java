package blusunrize.immersiveengineering.client.render;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.crafting.ClocheRenderFunction.DrawnPlant;
import blusunrize.immersiveengineering.api.crafting.ClocheRenderFunction.Plant;
import blusunrize.immersiveengineering.common.util.IELogger;

/** A world with nothing but a plant, to draw it like the game would */
class PlantView implements IBlockAccess
{
	/** Grass and high flowers are not moved out of the middle of the block here */
	private static final int X;
	private static final int Z;
	static
	{
		int bestX = 0, bestZ = 0;
		for(int x=0; x<64; x++)
			for(int z=0; z<64; z++)
				if(isStraight(x, z))
				{
					bestX = x;
					bestZ = z;
				}
		X = bestX;
		Z = bestZ;
	}
	private static boolean isStraight(int x, int z)
	{
		long random = (long)(x*3129871)^(long)z*116129781L;
		random = random*random*42317861L+random*11L;
		return (random>>17&7)==3 && (random>>25&7)==3 && (random>>20&15)==15;
	}

	private final RenderBlocks renderer = new RenderBlocks(this);
	private final Set<Block> broken = new HashSet<Block>();
	private Plant plant;
	private BiomeGenBase biome;
	private int light;

	/** Draws the plant with its corner at the origin */
	public void draw(Plant plant, BiomeGenBase biome, int light)
	{
		if(broken.contains(plant.block))
			return;
		this.plant = plant;
		this.biome = biome;
		this.light = light;
		Tessellator tes = Tessellator.instance;
		tes.startDrawingQuads();
		tes.setTranslation(-X, 0, -Z);
		try
		{
			if(plant instanceof DrawnPlant)
				((DrawnPlant)plant).draw(renderer, X, 0, Z);
			else
				renderer.renderBlockByRenderType(plant.block, X, 0, Z);
		}
		catch(RuntimeException e)
		{
			//Renderers of other mods may need a real world. A missing plant is better than a crash.
			broken.add(plant.block);
			IELogger.error("The garden cloche can not show "+Block.blockRegistry.getNameForObject(plant.block)+": "+e);
		}
		finally
		{
			tes.setTranslation(0, 0, 0);
			tes.draw();
		}
	}
	/** @return -1 for the plant itself, the side of a neighbour, or -2 */
	private static int getPlace(int x, int y, int z)
	{
		if(x==X && y==0 && z==Z)
			return -1;
		for(int side=0; side<6; side++)
		{
			ForgeDirection dir = ForgeDirection.getOrientation(side);
			if(x==X+dir.offsetX && y==dir.offsetY && z==Z+dir.offsetZ)
				return side;
		}
		return -2;
	}
	@Override
	public Block getBlock(int x, int y, int z)
	{
		int place = getPlace(x, y, z);
		Block block = place==-1?plant.block: place<0?null: plant.neighbours[place];
		return block==null?Blocks.air: block;
	}
	@Override
	public int getBlockMetadata(int x, int y, int z)
	{
		int place = getPlace(x, y, z);
		return place==-1?plant.meta: place<0?0: plant.neighbourMetas[place];
	}
	@Override
	public TileEntity getTileEntity(int x, int y, int z)
	{
		return null;
	}
	@Override
	public int getLightBrightnessForSkyBlocks(int x, int y, int z, int min)
	{
		return light;
	}
	@Override
	public int isBlockProvidingPowerTo(int x, int y, int z, int side)
	{
		return 0;
	}
	@Override
	public boolean isAirBlock(int x, int y, int z)
	{
		return getBlock(x, y, z)==Blocks.air;
	}
	@Override
	public BiomeGenBase getBiomeGenForCoords(int x, int z)
	{
		return biome;
	}
	@Override
	public int getHeight()
	{
		return 256;
	}
	@Override
	public boolean extendedLevelsInChunkCache()
	{
		return false;
	}
	@Override
	public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean orElse)
	{
		return getBlock(x, y, z).isOpaqueCube();
	}
}
