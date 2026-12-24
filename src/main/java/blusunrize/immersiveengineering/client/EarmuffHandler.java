package blusunrize.immersiveengineering.client;

import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemEarmuffs;
import blusunrize.immersiveengineering.common.util.AttachedItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.item.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** How much of each kind of sound comes through the earmuffs of the player */
public class EarmuffHandler
{
	/** No EnumMap: some mods add categories after it was made */
	private static final Map<SoundCategory, Float> MULTIPLIERS = new HashMap<SoundCategory, Float>();

	static void update(Minecraft mc)
	{
		ItemStack earmuffs = mc.thePlayer==null?null: AttachedItems.EARMUFFS.getWorn(mc.thePlayer, IEContent.itemEarmuffs);
		for(SoundCategory category : SoundCategory.values())
		{
			float multiplier = earmuffs!=null&&ItemEarmuffs.isMuted(earmuffs, category.getCategoryName())?Math.max(ItemEarmuffs.MIN_MULTIPLIER, ItemEarmuffs.getVolume(earmuffs)): 1;
			Float last = MULTIPLIERS.put(category, multiplier);
			//Only sounds that move are always updated, others have to be told
			if((last==null?1: last)!=multiplier)
				mc.getSoundHandler().setSoundLevel(category, mc.gameSettings.getSoundLevel(category));
		}
	}

	public static float getVolumeMultiplier(ISound sound, SoundCategory category)
	{
		Float multiplier = category==null?null: MULTIPLIERS.get(category);
		if(multiplier==null||multiplier==1||Arrays.asList(Config.getStringArray("earDefenders_SoundBlacklist")).contains(String.valueOf(sound.getPositionedSoundLocation())))
			return 1;
		return multiplier;
	}
}
