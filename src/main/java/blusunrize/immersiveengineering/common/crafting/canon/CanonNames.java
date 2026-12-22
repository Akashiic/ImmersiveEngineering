package blusunrize.immersiveengineering.common.crafting.canon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeSet;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import cpw.mods.fml.common.registry.GameData;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.api.IEApi;

/** Translates the item, tag and fluid names of the canonical recipes to what is registered in this game */
public class CanonNames
{
	private static final String ORE = "ore:";
	private static final Map<String, String> TAG_PREFIXES = ImmutableMap.<String, String>builder()
			.put("ingots", "ingot").put("nuggets", "nugget").put("dusts", "dust").put("plates", "plate").put("gears", "gear")
			.put("rods", "stick").put("wires", "wire").put("ores", "ore").put("gems", "gem").put("raw_materials", "raw")
			.put("storage_blocks", "block").put("sheetmetals", "blockSheetmetal").put("dyes", "dye").put("fences", "fence").build();
	private static final Map<String, String> MATERIALS = ImmutableMap.of("hop_graphite", "HOPGraphite", "coal_coke", "Coke");
	/** Some mods register these under both spellings */
	private static final Map<String, String> SPELLINGS = ImmutableMap.of("Aluminum", "Aluminium", "Tungsten", "Wolfram");

	private final Map<String, String> items = new HashMap<String, String>();
	private final Map<String, List<String>> tags = new HashMap<String, List<String>>();
	private final Map<String, String> standIns = new HashMap<String, String>();

	/** What is ours, with its number, to the canonical name; -1 stands for any number */
	private Map<Item, Map<Integer, String>> canonicalNames;

	private static CanonNames instance;
	public static CanonNames instance()
	{
		if(instance==null)
			instance = new CanonNames(read("names"));
		return instance;
	}
	/** A bundled file with something canonical */
	public static JsonObject read(String file)
	{
		return CanonRecipes.read(file);
	}

	CanonNames(JsonObject names)
	{
		for(Entry<String, JsonElement> e : names.getAsJsonObject("items").entrySet())
			items.put(e.getKey(), e.getValue().getAsString());
		for(Entry<String, JsonElement> e : names.getAsJsonObject("tags").entrySet())
		{
			List<String> values = new ArrayList<String>();
			for(JsonElement value : e.getValue().getAsJsonArray())
				values.add(value.getAsString());
			tags.put(e.getKey(), values);
		}
		for(Entry<String, JsonElement> e : names.getAsJsonObject("stand_ins").entrySet())
			standIns.put(e.getKey(), e.getValue().getAsString());
	}

	/** @return one of the item, or null if this game does not have it */
	public ItemStack item(String canonicalName)
	{
		String name = items.get(canonicalName);
		return name==null?null: stack(name);
	}

	/** @return one of each item whose canonical name matches */
	public List<ItemStack> itemsLike(String regex)
	{
		List<ItemStack> found = new ArrayList<ItemStack>();
		for(String name : new TreeSet<String>(items.keySet()))
			if(name.matches(regex))
			{
				ItemStack stack = item(name);
				if(stack!=null)
					found.add(stack);
			}
		return found;
	}

	/** @return the canonical name of one of our items, or null */
	public String getCanonicalName(ItemStack stack)
	{
		if(canonicalNames==null)
		{
			canonicalNames = new HashMap<Item, Map<Integer, String>>();
			for(Entry<String, String> e : items.entrySet())
			{
				ItemStack ours = e.getValue().startsWith("ImmersiveEngineering:")?stack(e.getValue()): null;
				if(ours==null)
					continue;
				Map<Integer, String> names = canonicalNames.get(ours.getItem());
				if(names==null)
					canonicalNames.put(ours.getItem(), names = new HashMap<Integer, String>());
				names.put(ours.getItemDamage()==OreDictionary.WILDCARD_VALUE||ours.getItem().isDamageable()?-1: ours.getItemDamage(), e.getKey());
			}
		}
		Map<Integer, String> names = canonicalNames.get(stack.getItem());
		if(names==null)
			return null;
		String name = names.get(stack.getItemDamage());
		return name==null?names.get(-1): name;
	}
	/** @return the canonical text for an item in the language of the game, or the other one if there is none */
	public static String getDisplayName(ItemStack stack, String otherwise)
	{
		String name = instance().getCanonicalName(stack);
		if(name!=null)
			for(String kind : new String[]{"block.", "item."})
			{
				String key = kind+name.replace(':', '.');
				String text = StatCollector.translateToLocal(key);
				if(!text.equals(key))
					return text;
			}
		return otherwise;
	}

	/** @return what an ingredient that this game does not have is replaced with, or null if there is nothing for it */
	public ItemStack standIn(String canonicalName)
	{
		String name = standIns.get(canonicalName);
		return name==null?null: stack(name);
	}

	/** @return every stack in the tag; empty if nothing in this game belongs to it */
	public ArrayList<ItemStack> tag(String canonicalTag)
	{
		ArrayList<ItemStack> stacks = new ArrayList<ItemStack>();
		for(String entry : tagEntries(canonicalTag))
			if(entry.startsWith(ORE))
				stacks.addAll(ores(entry.substring(ORE.length())));
			else
			{
				ItemStack stack = stack(entry);
				if(stack!=null)
					stacks.add(stack);
			}
		return stacks;
	}

	public boolean tagContains(String canonicalTag, ItemStack stack)
	{
		for(ItemStack entry : tag(canonicalTag))
			if(OreDictionary.itemMatches(entry, stack, false))
				return true;
		return false;
	}

	/** @return the ore dictionary name that covers the whole tag, or null if it takes more than one entry */
	public String oreName(String canonicalTag)
	{
		String found = null;
		for(String entry : tagEntries(canonicalTag))
			if(!entry.startsWith(ORE))
				return null;
			else if(!ores(entry.substring(ORE.length())).isEmpty())
			{
				if(found!=null)
					return null;
				found = entry.substring(ORE.length());
			}
		return found;
	}

	/** @return the stack that recipes with the tag as their result produce, following the mod preference of the config */
	public ItemStack preferred(String canonicalTag)
	{
		ItemStack preferred = null;
		String ore = oreName(canonicalTag);
		if(ore!=null)
			preferred = IEApi.getPreferredOreStack(ore);
		if(preferred==null)
			preferred = IEApi.getPreferredStackbyMod(tag(canonicalTag));
		if(preferred!=null&&preferred.getItemDamage()==OreDictionary.WILDCARD_VALUE)
			preferred.setItemDamage(0);
		return preferred;
	}

	public static Fluid fluid(String canonicalName)
	{
		return FluidRegistry.getFluid(canonicalName.substring(canonicalName.indexOf(':')+1));
	}

	private List<String> tagEntries(String canonicalTag)
	{
		List<String> entries = tags.get(canonicalTag);
		return entries!=null?entries: oreEntries(canonicalTag);
	}

	static List<String> oreEntries(String canonicalTag)
	{
		List<String> entries = new ArrayList<String>();
		String[] path = canonicalTag.substring(canonicalTag.indexOf(':')+1).split("/");
		String prefix = path.length==2?TAG_PREFIXES.get(path[0]): null;
		if(prefix!=null)
		{
			String material = path[1];
			if(material.startsWith("raw_"))
			{
				prefix += "Raw";
				material = material.substring(4);
			}
			material = MATERIALS.containsKey(material)?MATERIALS.get(material): camelCase(material);
			entries.add(ORE+prefix+material);
			if(SPELLINGS.containsKey(material))
				entries.add(ORE+prefix+SPELLINGS.get(material));
		}
		return entries;
	}

	private static String camelCase(String name)
	{
		StringBuilder out = new StringBuilder();
		for(String part : name.split("_"))
			out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
		return out.toString();
	}

	private static List<ItemStack> ores(String name)
	{
		List<ItemStack> copies = new ArrayList<ItemStack>();
		if(OreDictionary.doesOreNameExist(name))
			for(ItemStack stack : OreDictionary.getOres(name))
				if(stack!=null&&stack.getItem()!=null)
					copies.add(stack.copy());
		return copies;
	}

	/** Parses modid:name, modid:name:meta or modid:name:* */
	private static ItemStack stack(String name)
	{
		String[] parts = name.split(":");
		Item item = GameData.getItemRegistry().getObject(parts[0]+":"+parts[1]);
		if(item==null)
			return null;
		int meta = parts.length<3?0: parts[2].equals("*")?OreDictionary.WILDCARD_VALUE: Integer.parseInt(parts[2]);
		return new ItemStack(item, 1, meta);
	}
}
