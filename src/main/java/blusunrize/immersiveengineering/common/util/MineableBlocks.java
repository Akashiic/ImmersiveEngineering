package blusunrize.immersiveengineering.common.util;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import com.google.gson.JsonElement;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Which blocks the tools with a motor are made for. This version of the game has no tags to tell that. */
public class MineableBlocks
{
	private static final Set<Material> DRILL = new HashSet<Material>(Arrays.asList(Material.anvil, Material.clay, Material.grass, Material.ground, Material.ice,
			Material.iron, Material.packedIce, Material.piston, Material.rock, Material.sand, Material.snow, Material.craftedSnow));
	private static final Set<Material> AXE = new HashSet<Material>(Arrays.asList(Material.wood, Material.gourd, Material.vine));

	private static Matcher rockcutter;
	private static Matcher grindingDisk;
	private static Matcher concrete;

	/** To be used only where the block itself is not known */
	public static boolean isForDrill(Material material)
	{
		return DRILL.contains(material);
	}
	/** All that a pickaxe or shovel is for */
	public static boolean isForDrill(Block block, int meta)
	{
		String tool = block.getHarvestTool(meta);
		return "pickaxe".equals(tool)||"shovel".equals(tool)||tool==null&&isForDrill(block.getMaterial());
	}
	public static boolean isForAxe(Block block, int meta)
	{
		String tool = block.getHarvestTool(meta);
		return "axe".equals(tool)||tool==null&&AXE.contains(block.getMaterial());
	}
	public static boolean isForRockcutter(Block block, int meta)
	{
		if(rockcutter==null)
			rockcutter = new Matcher("rockcutter");
		return rockcutter.matches(block, meta);
	}
	public static boolean isForGrindingDisk(Block block, int meta)
	{
		if(grindingDisk==null)
			grindingDisk = new Matcher("grinding_disk");
		return grindingDisk.matches(block, meta);
	}

	/** What feet can get stuck in */
	public static boolean isConcrete(Block block, int meta)
	{
		if(concrete==null)
			concrete = new Matcher("concrete_for_feet");
		return concrete.matches(block, meta);
	}

	/** Knows the blocks from a list in the file with canonical names, patterns for names of other blocks and for names in the ore dictionary */
	private static class Matcher
	{
		private final Pattern blocks;
		private final Pattern ores;
		private final Map<Item, Set<Integer>> own = new HashMap<Item, Set<Integer>>();
		private final Map<Block, Boolean[]> known = new HashMap<Block, Boolean[]>();

		Matcher(String list)
		{
			StringBuilder blocks = new StringBuilder("-");
			StringBuilder ores = new StringBuilder("-");
			for(JsonElement element : CanonNames.read("mineable").getAsJsonArray(list))
			{
				String entry = element.getAsString();
				if(entry.startsWith("ore:"))
					ores.append('|').append(entry.substring(4));
				else if(!entry.startsWith("immersiveengineering:"))
					blocks.append('|').append(entry);
				else
				{
					ItemStack stack = CanonNames.instance().item(entry);
					if(stack!=null)
						own.computeIfAbsent(stack.getItem(), item -> new HashSet<Integer>()).add(stack.getItemDamage());
				}
			}
			this.blocks = Pattern.compile(blocks.toString());
			this.ores = Pattern.compile(ores.toString());
		}

		boolean matches(Block block, int meta)
		{
			Boolean[] results = known.computeIfAbsent(block, b -> new Boolean[16]);
			if(results[meta&15]==null)
				results[meta&15] = find(block, meta&15);
			return results[meta&15];
		}
		private boolean find(Block block, int meta)
		{
			String name = Block.blockRegistry.getNameForObject(block);
			if(name!=null&&blocks.matcher(name).matches())
				return true;
			Item item = Item.getItemFromBlock(block);
			if(item==null)
				return false;
			int damage = item.getHasSubtypes()?block.damageDropped(meta): 0;
			Set<Integer> damages = own.get(item);
			if(damages!=null&&(!item.getHasSubtypes()||damages.contains(damage)||damages.contains(OreDictionary.WILDCARD_VALUE)))
				return true;
			for(int id : OreDictionary.getOreIDs(new ItemStack(item, 1, damage)))
				if(ores.matcher(OreDictionary.getOreName(id)).matches())
					return true;
			return false;
		}
	}
}
