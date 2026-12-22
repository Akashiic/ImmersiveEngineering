package blusunrize.immersiveengineering.api.energy;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

/** Makes windmills faster or slower in some biomes */
public class WindmillBiome
{
	private static final Map<BiomeDictionary.Type, Float> modifiers = new LinkedHashMap<BiomeDictionary.Type, Float>();

	public static void register(BiomeDictionary.Type biomes, float modifier)
	{
		modifiers.put(biomes, modifier);
	}
	public static float getModifier(BiomeGenBase biome)
	{
		for(Entry<BiomeDictionary.Type, Float> e : modifiers.entrySet())
			if(BiomeDictionary.isBiomeOfType(biome, e.getKey()))
				return e.getValue();
		return 1;
	}
}
