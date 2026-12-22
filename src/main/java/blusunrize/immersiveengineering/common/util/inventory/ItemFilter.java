package blusunrize.immersiveengineering.common.util.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.common.util.Lib;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.registry.GameRegistry;

/** How a side of a sorter compares items with the ones in its filter */
public class ItemFilter
{
	/** In front of the id of a mod; other tags are names of the ore dictionary */
	private static final String MOD = "modid:";

	public boolean allowTags = false;
	public boolean considerNBT = false;
	public boolean ignoreDamage = false;

	public byte save()
	{
		return (byte)((allowTags?1: 0)|(considerNBT?2: 0)|(ignoreDamage?4: 0));
	}
	public void load(byte saved)
	{
		allowTags = (saved&1)!=0;
		considerNBT = (saved&2)!=0;
		ignoreDamage = (saved&4)!=0;
	}

	/** @param tag what is compared instead of the item if tags are allowed, or null */
	public boolean test(ItemStack stack, ItemStack filter, String tag)
	{
		if(allowTags && tag!=null)
		{
			if(!hasTag(stack, tag))
				return false;
		}
		else if(!isSameItem(stack, filter))
			return false;
		if(!ignoreDamage && (stack.isItemStackDamageable() || filter.isItemStackDamageable()) && stack.getItemDamage()!=filter.getItemDamage())
			return false;
		return !considerNBT || ItemStack.areItemStackTagsEqual(stack, filter);
	}
	/** Damage doesn't count, but other metadata does */
	public static boolean isSameItem(ItemStack a, ItemStack b)
	{
		return a!=null && b!=null && a.getItem()==b.getItem() && (a.getItem().isDamageable() || a.getItemDamage()==b.getItemDamage());
	}

	private static String getModId(ItemStack stack)
	{
		GameRegistry.UniqueIdentifier id = GameRegistry.findUniqueIdentifierFor(stack.getItem());
		return id==null?"minecraft": id.modId;
	}
	public static boolean hasTag(ItemStack stack, String tag)
	{
		if(tag.startsWith(MOD))
			return tag.substring(MOD.length()).equals(getModId(stack));
		for(int id : OreDictionary.getOreIDs(stack))
			if(OreDictionary.getOreName(id).equals(tag))
				return true;
		return false;
	}
	public static List<String> getTags(ItemStack stack)
	{
		List<String> tags = new ArrayList<String>();
		if(stack==null)
			return tags;
		for(int id : OreDictionary.getOreIDs(stack))
			if(!tags.contains(OreDictionary.getOreName(id)))
				tags.add(OreDictionary.getOreName(id));
		Collections.sort(tags);
		tags.add(MOD+getModId(stack));
		return tags;
	}
	public static String getTagName(String tag)
	{
		if(!tag.startsWith(MOD))
			return "#"+tag;
		String id = tag.substring(MOD.length());
		ModContainer mod = Loader.instance().getIndexedModList().get(id);
		return StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.filter.tag.from_mod", mod==null?id.equals("minecraft")?"Minecraft": id: mod.getName());
	}
}
