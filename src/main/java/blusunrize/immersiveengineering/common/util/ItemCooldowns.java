package blusunrize.immersiveengineering.common.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Keeps players from using an item again too soon. Has to be told on both sides, and ends when the player respawns */
public class ItemCooldowns
{
	//The player of the client and the one of the server are equal, so they can't share a map
	private static final Map<EntityPlayer, Map<Item, int[]>> CLIENT = new WeakHashMap<EntityPlayer, Map<Item, int[]>>();
	private static final Map<EntityPlayer, Map<Item, int[]>> SERVER = new WeakHashMap<EntityPlayer, Map<Item, int[]>>();

	private static Map<EntityPlayer, Map<Item, int[]>> of(EntityPlayer player)
	{
		return player.worldObj.isRemote?CLIENT: SERVER;
	}

	public static void add(EntityPlayer player, Item item, int ticks)
	{
		of(player).computeIfAbsent(player, p -> new HashMap<Item, int[]>()).put(item, new int[]{player.ticksExisted, player.ticksExisted+ticks});
	}
	public static boolean isActive(EntityPlayer player, Item item)
	{
		return getPart(player, item, 0)>0;
	}
	/** @return how much of the cooldown is left, from 1 to 0 */
	public static float getPart(EntityPlayer player, Item item, float partialTicks)
	{
		Map<Item, int[]> cooldowns = of(player).get(player);
		int[] times = cooldowns==null?null: cooldowns.get(item);
		if(times==null)
			return 0;
		//A new player object with the id of the old one starts to count again
		if(player.ticksExisted>=times[1]||player.ticksExisted<times[0])
		{
			cooldowns.remove(item);
			return 0;
		}
		return Math.max(0, times[1]-player.ticksExisted-partialTicks)/(times[1]-times[0]);
	}
}
