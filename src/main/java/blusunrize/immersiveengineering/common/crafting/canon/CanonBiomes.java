package blusunrize.immersiveengineering.common.crafting.canon;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.BiomeDictionary;

/** The canonical tags of biomes that the mod asks for */
public final class CanonBiomes
{
	/** Added to the number of a biome for its rare variant */
	private static final int SUNFLOWERS = 128;

	private CanonBiomes()
	{
	}

	public static boolean isIn(BiomeGenBase biome, String tag)
	{
		switch(tag)
		{
			case "minecraft:is_overworld":
				return !is(biome, Type.NETHER) && !is(biome, Type.END);
			case "minecraft:is_nether":
				return is(biome, Type.NETHER);
			case "minecraft:is_river":
				return is(biome, Type.RIVER);
			case "minecraft:is_ocean":
				return is(biome, Type.OCEAN);
			case "minecraft:is_mountain":
				return is(biome, Type.MOUNTAIN);
			case "minecraft:is_badlands":
				return is(biome, Type.MESA);
			case "minecraft:is_taiga":
				return is(biome, Type.CONIFEROUS);
			case "c:is_swamp":
				return is(biome, Type.SWAMP);
			case "immersiveengineering:generate_ancient_seabed":
				return is(biome, Type.SWAMP) || is(biome, Type.BEACH);
			case "immersiveengineering:generate_hardened_clay_pan":
				return biome==BiomeGenBase.desert || biome==BiomeGenBase.plains || biome.biomeID==BiomeGenBase.plains.biomeID+SUNFLOWERS || biome==BiomeGenBase.mesa || biome==BiomeGenBase.savanna || biome==BiomeGenBase.icePlains;
			default:
				return false;
		}
	}
	private static boolean is(BiomeGenBase biome, Type type)
	{
		return BiomeDictionary.isBiomeOfType(biome, type);
	}
}
