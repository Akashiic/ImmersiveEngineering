package blusunrize.immersiveengineering.api.crafting;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.item.ItemStack;

/** How a plant looks while it grows in the garden cloche */
public abstract class ClocheRenderFunction
{
	/** @param growth from 0 to 1 */
	public abstract float getScale(ItemStack seed, float growth);
	/** The blocks to draw, before everything is scaled */
	public abstract List<Plant> getPlants(ItemStack seed, float growth);

	public static class Plant
	{
		public final Block block;
		public final int meta;
		public final float x;
		public final float y;
		public final float z;
		public final float scale;
		/** Blocks around it that change how it looks: below, above, north, south, west, east */
		public final Block[] neighbours = new Block[6];
		public final int[] neighbourMetas = new int[6];

		public Plant(Block block, int meta, float x, float y, float z, float scale)
		{
			this.block = block;
			this.meta = meta;
			this.x = x;
			this.y = y;
			this.z = z;
			this.scale = scale;
		}
		public Plant(Block block, int meta)
		{
			this(block, meta, 0, 0, 0, 1);
		}
		public Plant next(int side, Block neighbour, int meta)
		{
			neighbours[side] = neighbour;
			neighbourMetas[side] = meta;
			return this;
		}
	}

	/** A plant that its own mod draws. Only made on the client. */
	public static abstract class DrawnPlant extends Plant
	{
		public DrawnPlant(Block block, int meta)
		{
			super(block, meta);
		}
		/** Adds the plant to the tessellator, which is drawing already. The world of the renderer has nothing but this plant. */
		public abstract void draw(RenderBlocks renderer, int x, int y, int z);
	}

	private static int getMaxAge(Block block)
	{
		return block instanceof BlockCrops && !(block instanceof BlockNetherWart)?7: 3;
	}

	/** Crops with an age */
	public static class Crop extends ClocheRenderFunction
	{
		protected final Block block;
		private final int maxAge;

		public Crop(Block block)
		{
			this(block, getMaxAge(block));
		}
		public Crop(Block block, int maxAge)
		{
			this.block = block;
			this.maxAge = maxAge;
		}
		protected int getAge(float growth)
		{
			return Math.min(maxAge, Math.round(maxAge*growth));
		}
		@Override
		public float getScale(ItemStack seed, float growth)
		{
			return .875f;
		}
		@Override
		public List<Plant> getPlants(ItemStack seed, float growth)
		{
			return Collections.singletonList(new Plant(block, getAge(growth)));
		}
	}
	/** Crops that become two blocks high */
	public static class DoubleCrop extends Crop
	{
		private final int doublingAge;
		private final int upperMeta;

		public DoubleCrop(Block block, int maxAge, int doublingAge, int upperMeta)
		{
			super(block, maxAge);
			this.doublingAge = doublingAge;
			this.upperMeta = upperMeta;
		}
		@Override
		public float getScale(ItemStack seed, float growth)
		{
			return .6875f;
		}
		@Override
		public List<Plant> getPlants(ItemStack seed, float growth)
		{
			if(getAge(growth)<doublingAge)
				return super.getPlants(seed, growth);
			return Arrays.asList(new Plant(block, getAge(growth)), new Plant(block, upperMeta, 0, 1, 0, 1));
		}
	}
	/** Plants that rise out of the soil, like cactus */
	public static class Stacking extends ClocheRenderFunction
	{
		private final Block block;
		private final int meta;

		public Stacking(Block block, int meta)
		{
			this.block = block;
			this.meta = meta;
		}
		@Override
		public float getScale(ItemStack seed, float growth)
		{
			return .6875f;
		}
		@Override
		public List<Plant> getPlants(ItemStack seed, float growth)
		{
			return Arrays.asList(new Plant(block, meta, 0, growth-1, 0, 1).next(1, block, meta), new Plant(block, meta, 0, growth, 0, 1).next(0, block, meta));
		}
	}
	/** Pumpkins and melons */
	public static class Stem extends ClocheRenderFunction
	{
		private final Block crop;
		private final Block stem;

		public Stem(Block crop, Block stem)
		{
			this.crop = crop;
			this.stem = stem;
		}
		@Override
		public float getScale(ItemStack seed, float growth)
		{
			return 1;
		}
		@Override
		public List<Plant> getPlants(ItemStack seed, float growth)
		{
			if(growth<.375)
				return Collections.singletonList(new Plant(stem, Math.round(7*growth/.375f), 0, .0625f, .25f, 1));
			float scale = (growth-.375f)/.625f*.3125f;
			return Arrays.asList(new Plant(stem, 7, 0, .0625f, .25f, 1).next(2, crop, 0),
					new Plant(crop, 0, .5f-scale/2, .5625f-scale, .25f-scale/2, scale));
		}
	}
	/** Everything else just becomes bigger */
	public static class Generic extends ClocheRenderFunction
	{
		protected final Block block;
		protected final int meta;

		public Generic(Block block, int meta)
		{
			this.block = block;
			this.meta = meta;
		}
		@Override
		public float getScale(ItemStack seed, float growth)
		{
			return .75f;
		}
		@Override
		public List<Plant> getPlants(ItemStack seed, float growth)
		{
			return Collections.singletonList(new Plant(block, meta, .5f-growth/2, 0, .5f-growth/2, growth));
		}
	}
	public static class DoubleFlower extends Generic
	{
		/** The damage value that every upper half has */
		private static final int UPPER = 8;

		public DoubleFlower(Block block, int meta)
		{
			super(block, meta);
		}
		@Override
		public List<Plant> getPlants(ItemStack seed, float growth)
		{
			float shift = .5f-growth/2;
			return Arrays.asList(new Plant(block, meta, shift, 0, shift, growth).next(1, block, UPPER),
					new Plant(block, UPPER, shift, growth, shift, growth).next(0, block, meta));
		}
	}
	public static class Chorus extends ClocheRenderFunction
	{
		private final Block plant;
		private final Block flower;

		public Chorus(Block plant, Block flower)
		{
			this.plant = plant;
			this.flower = flower;
		}
		@Override
		public float getScale(ItemStack seed, float growth)
		{
			return .5f;
		}
		@Override
		public List<Plant> getPlants(ItemStack seed, float growth)
		{
			growth *= 2;
			return Arrays.asList(new Plant(plant, 0, 0, growth-2, 0, 1).next(0, plant, 0).next(1, plant, 0),
					new Plant(plant, 0, 0, growth-1, 0, 1).next(0, plant, 0).next(1, plant, 0),
					new Plant(flower, 0, 0, growth, 0, 1).next(0, plant, 0));
		}
	}
}
