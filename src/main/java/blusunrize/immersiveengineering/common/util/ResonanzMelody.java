package blusunrize.immersiveengineering.common.util;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.minecraft.entity.player.EntityPlayer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/** Three notes from resonant note blocks that are worth an achievement */
public class ResonanzMelody
{
	private static final List<Integer> TARGET = Arrays.asList(5, 11, 15);
	private static final Cache<UUID, List<Integer>> HEARD = CacheBuilder.newBuilder().maximumSize(100).expireAfterAccess(30, TimeUnit.SECONDS).build();

	public static void hear(EntityPlayer player, int note)
	{
		if(IEAchievements.has(player, "main/secret_achtung"))
			return;
		List<Integer> notes = HEARD.getIfPresent(player.getUniqueID());
		if(notes==null||notes.size() >= TARGET.size())
			HEARD.put(player.getUniqueID(), notes = new ArrayList<Integer>());
		notes.add(note);
		if(notes.equals(TARGET))
			IEAchievements.unlock(player, "main/secret_achtung");
	}
}
