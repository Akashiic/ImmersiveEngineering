package blusunrize.immersiveengineering.api.excavator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.NoiseGeneratorSimplex;

/**
 * @author BluSunrize - 03.06.2015
 *
 * Knows where the veins of minerals are in every dimension
 */
public class ExcavatorHandler
{
	private static final Map<Integer, List<MineralVein>> VEINS = new HashMap<Integer, List<MineralVein>>();
	private static final Map<Integer, Map<ChunkCoordIntPair, MineralWorldInfo>> CACHE = new HashMap<Integer, Map<ChunkCoordIntPair, MineralWorldInfo>>();
	/** The same places are likely in every world, as in later versions */
	private static final NoiseGeneratorSimplex NOISE = new NoiseGeneratorSimplex(new Random(1309));
	/** Called when the veins have to be saved */
	public static Runnable markDirty = () -> {
	};

	/** How often a vein can be dug; endless from 0 down */
	public static int mineralVeinYield = 0;
	/** The highest part of the yield that a new vein lacks */
	public static double initialVeinDepletion = 0;
	/** What the noise has to exceed for a vein */
	public static double mineralNoiseThreshold = 0;

	/** @return a vein below this place, or null */
	public static MineralVein getRandomMineral(World world, int x, int z)
	{
		MineralWorldInfo info = getMineralWorldInfo(world, x, z);
		return info==null?null: info.getRandomVein(world.rand);
	}
	/** @return null on the client, which knows nothing about the veins */
	public static MineralWorldInfo getMineralWorldInfo(World world, int x, int z)
	{
		if(world.isRemote)
			return null;
		int dimension = world.provider.dimensionId;
		//Not for a chunk but for a column of blocks
		ChunkCoordIntPair column = new ChunkCoordIntPair(x, z);
		Map<ChunkCoordIntPair, MineralWorldInfo> cache = CACHE.computeIfAbsent(dimension, d -> new HashMap<ChunkCoordIntPair, MineralWorldInfo>());
		MineralWorldInfo info = cache.get(column);
		if(info==null)
			cache.put(column, info = computeInfo(dimension, x, z));
		return info;
	}
	private static MineralWorldInfo computeInfo(int dimension, int x, int z)
	{
		List<MineralVein> inside = new ArrayList<MineralVein>();
		List<Double> saturations = new ArrayList<Double>();
		double total = 0;
		for(MineralVein vein : getVeins(dimension))
		{
			double distance = vein.getDistanceSq(x, z)/(double)(vein.radius*vein.radius);
			if(distance>=1)
				continue;
			total += 1-distance;
			if(vein.getMineral()==null)
				continue;
			inside.add(vein);
			saturations.add(1-distance);
		}
		int[] weights = new int[inside.size()];
		for(int i = 0; i<weights.length; i++)
			weights[i] = (int)(saturations.get(i)/total*1000);
		return new MineralWorldInfo(inside, weights);
	}

	public static Set<Integer> getDimensions()
	{
		return VEINS.keySet();
	}
	public static List<MineralVein> getVeins(int dimension)
	{
		List<MineralVein> veins = VEINS.get(dimension);
		return veins==null?Collections.<MineralVein>emptyList(): veins;
	}
	public static void addVein(int dimension, MineralVein vein)
	{
		VEINS.computeIfAbsent(dimension, d -> new ArrayList<MineralVein>()).add(vein);
		CACHE.clear();
	}
	/** Forgets the veins of another world */
	public static void clear()
	{
		VEINS.clear();
		CACHE.clear();
	}

	/** @return the rarest veins first */
	public static List<MineralVein> findVeinsForVillager(World world, int x, int z, long radius, Predicate<MineralVein> filter)
	{
		List<MineralVein> found = new ArrayList<MineralVein>();
		if(!world.isRemote)
			for(MineralVein vein : getVeins(world.provider.dimensionId))
				if(vein.getMineral()!=null && vein.getDistanceSq(x, z)<radius*radius && filter.test(vein))
					found.add(vein);
		Collections.sort(found, Comparator.comparingInt(vein -> vein.getMineral().weight));
		return found;
	}

	/** Adds a vein to a new chunk if the noise is strong enough and no other vein is near */
	public static void generatePotentialVein(World world, int chunkX, int chunkZ, Random random)
	{
		int x = 0, z = 0;
		double highest = 0;
		for(int xx = chunkX<<4; xx<(chunkX<<4)+16; xx++)
			for(int zz = chunkZ<<4; zz<(chunkZ<<4)+16; zz++)
			{
				double chance = Math.abs(NOISE.func_151605_a(xx*.0625+NOISE.field_151612_b, zz*.0625+NOISE.field_151613_c));
				if(chance>mineralNoiseThreshold && chance>highest)
				{
					x = xx;
					z = zz;
					highest = chance;
				}
			}
		if(highest==0)
			return;
		int dimension = world.provider.dimensionId;
		int radius = 12+random.nextInt(32);
		for(MineralVein vein : getVeins(dimension))
		{
			long distance = vein.getDistanceSq(x, z);
			if(distance<vein.radius*vein.radius || distance<radius*radius)
				return;
		}
		BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
		List<MineralMix> mixes = new ArrayList<MineralMix>();
		int weight = 0;
		for(MineralMix mix : MineralMix.getAll())
			if(mix.dimensions.test(dimension) && mix.biomes.test(biome))
			{
				mixes.add(mix);
				weight += mix.weight;
			}
		if(weight<=0)
			return;
		weight = random.nextInt(weight);
		for(MineralMix mix : mixes)
			if((weight -= mix.weight)<0)
			{
				MineralVein vein = new MineralVein(x, z, mix.id, radius);
				if(initialVeinDepletion>0)
					vein.setDepletion((int)(mineralVeinYield*random.nextDouble()*initialVeinDepletion));
				addVein(dimension, vein);
				markDirty.run();
				return;
			}
	}
}
