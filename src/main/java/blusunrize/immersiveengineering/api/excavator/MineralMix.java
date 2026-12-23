package blusunrize.immersiveengineering.api.excavator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.IntPredicate;
import java.util.function.Predicate;

import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.biome.BiomeGenBase;
import blusunrize.immersiveengineering.api.crafting.StackWithChance;
import blusunrize.immersiveengineering.common.util.Lib;

/** What an excavator finds in one kind of vein */
public class MineralMix
{
	private static final Map<String, MineralMix> MIXES = new LinkedHashMap<String, MineralMix>();

	/** Like immersiveengineering:mineral/galena */
	public final String id;
	public List<StackWithChance> outputs;
	/** What comes instead of the ores when a dig fails */
	public List<StackWithChance> spoils;
	public final int weight;
	public float failChance;
	/** Whether it can be found in a biome */
	public final Predicate<BiomeGenBase> biomes;
	/** What the manual says about them: one tag out of each list has to fit */
	public List<List<String>> biomeTags = new ArrayList<List<String>>();
	/** Whether it can be found in a dimension */
	public IntPredicate dimensions = dimension -> true;
	/** The stone in a core sample */
	public final ItemStack background;

	public MineralMix(String id, List<StackWithChance> outputs, List<StackWithChance> spoils, int weight, float failChance, Predicate<BiomeGenBase> biomes, ItemStack background)
	{
		this.id = id;
		this.outputs = normalize(outputs);
		this.spoils = normalize(spoils);
		this.weight = weight;
		this.failChance = failChance;
		this.biomes = biomes;
		this.background = background;
	}
	/** All chances together become 1 */
	public static List<StackWithChance> normalize(List<StackWithChance> stacks)
	{
		double total = 0;
		for(StackWithChance stack : stacks)
			total += stack.chance;
		List<StackWithChance> normalized = new ArrayList<StackWithChance>();
		for(StackWithChance stack : stacks)
			normalized.add(new StackWithChance(stack.stack, (float)(stack.chance/total)));
		return normalized;
	}

	public static void register(MineralMix mix)
	{
		MIXES.put(mix.id, mix);
	}
	public static MineralMix remove(String id)
	{
		return MIXES.remove(id);
	}
	/** @return null if there is no such mix, for example because its ores were removed from the game */
	public static MineralMix get(String id)
	{
		return MIXES.get(id);
	}
	/** @param name the id or the part after the last slash */
	public static MineralMix find(String name)
	{
		for(MineralMix mix : MIXES.values())
			if(mix.id.equalsIgnoreCase(name) || getPlainName(mix.id).equalsIgnoreCase(name))
				return mix;
		return null;
	}
	public static Collection<MineralMix> getAll()
	{
		return Collections.unmodifiableCollection(MIXES.values());
	}

	public static String getPlainName(String id)
	{
		return id.substring(Math.max(id.lastIndexOf('/'), id.lastIndexOf(':'))+1);
	}
	public static String getLocalizedName(String id)
	{
		String key = Lib.CANON_DESC+"info.mineral."+getPlainName(id);
		return StatCollector.canTranslate(key)?StatCollector.translateToLocal(key): getPlainName(id);
	}

	public ItemStack getRandomOre(Random random)
	{
		return getRandom(outputs, random);
	}
	public ItemStack getRandomSpoil(Random random)
	{
		return getRandom(spoils, random);
	}
	private static ItemStack getRandom(List<StackWithChance> stacks, Random random)
	{
		float r = random.nextFloat();
		for(StackWithChance stack : stacks)
			if((r -= stack.chance)<0)
				return stack.stack.copy();
		return null;
	}
}
