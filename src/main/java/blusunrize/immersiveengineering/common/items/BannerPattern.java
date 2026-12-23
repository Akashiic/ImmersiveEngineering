package blusunrize.immersiveengineering.common.items;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;

import cpw.mods.fml.common.Loader;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.EnumHelper;
import org.apache.logging.log4j.Level;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.IELogger;

/** What the banners of Et Futurum can show with our pattern items. The first design of each group has the name of the item. */
public enum BannerPattern
{
	HAMMER("hmr"), HAMMER_HEAD(HAMMER), HAMMER_GRIP(HAMMER),
	WIRECUTTER("wct"), WIRECUTTER_HEAD(WIRECUTTER), WIRECUTTER_GRIP(WIRECUTTER),
	SCREWDRIVER("scd"), SCREWDRIVER_HEAD(SCREWDRIVER), SCREWDRIVER_GRIP(SCREWDRIVER),
	BEVELS("bvl"),
	ORNATE("orn"),
	TREATED_WOOD("twd"),
	WINDMILL("wnd"),
	WARNING("wrn"), WARNING_MAGNET(WARNING), WARNING_COLD(WARNING), WARNING_ELECTRIC(WARNING), WARNING_HOT(WARNING), WARNING_FIRE(WARNING),
	WARNING_FALLING(WARNING), WARNING_SOUND(WARNING), WARNING_EAR_DEFENDERS(WARNING), WARNING_CAT(WARNING), WARNING_TURRET(WARNING), WARNING_WARDEN(WARNING),
	WOLF("wlf"), WOLF_R(WOLF), WOLF_L(WOLF);

	private static final String TEXTURE_START = "ie_";
	private static final String TOOLTIP_START = "item.banner."+TEXTURE_START;

	/** The first design of the same item */
	public final BannerPattern group;
	/** The short name that banners save */
	public final String id;
	/** The name of the file in the folder of the game */
	public final String texture;

	BannerPattern(String id)
	{
		group = this;
		this.id = id;
		texture = TEXTURE_START+getName();
	}
	BannerPattern(BannerPattern group)
	{
		this.group = group;
		id = group.id+"_"+getName().substring(group.getName().length()+1);
		texture = TEXTURE_START+getName();
	}

	public String getName()
	{
		return name().toLowerCase(Locale.US);
	}
	/** @return the next one of the same item */
	public BannerPattern getNextDesign()
	{
		int next = ordinal()+1;
		return next < values().length&&values()[next].group==group?values()[next]: group;
	}

	/** @return whether there are banners at all */
	public static boolean isAvailable()
	{
		return Loader.isModLoaded("etfuturum");
	}
	/** Adds these to Et Futurum, which then has the recipes, the pictures and the pages in NEI */
	public static void register()
	{
		try
		{
			Method addPattern = Class.forName("ganymedes01.etfuturum.api.BannerPatternHelper").getMethod("addPattern", String.class, String.class, ItemStack.class);
			for(BannerPattern pattern : values())
				addPattern.invoke(null, pattern.texture, pattern.id, new ItemStack(IEContent.itemBannerPattern, 1, pattern.ordinal()));
			//Its recipe looks only at a copy of the list from before
			Class<?> patterns = Class.forName("ganymedes01.etfuturum.tileentities.TileEntityBanner$EnumBannerPattern");
			EnumHelper.setFailsafeFieldValue(patterns.getField("VALUES"), null, patterns.getMethod("values").invoke(null));
		} catch(Exception e)
		{
			IELogger.log(Level.WARN, "Et Futurum takes no banner patterns: "+e);
		}
	}
	/** Banners name their patterns by the names of the textures */
	public static void translateTooltip(List<String> tooltip)
	{
		for(int i = 0; i < tooltip.size(); i++)
			if(tooltip.get(i)!=null&&tooltip.get(i).startsWith(TOOLTIP_START))
				tooltip.set(i, StatCollector.translateToLocal("block.minecraft.banner.immersiveengineering."+tooltip.get(i).substring(TOOLTIP_START.length())));
	}
}
