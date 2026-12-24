package blusunrize.immersiveengineering.common.util;

import net.minecraft.item.ItemDye;
import net.minecraft.util.StatCollector;

/** The colours of the 16 redstone channels, with the numbers of wool */
public class RedstoneChannels
{
	private static final int[] COLOURS = {0xf9fffe, 0xf9801d, 0xc74ebd, 0x3ab3da, 0xfed83d, 0x80c71f, 0xf38baa, 0x474f52,
			0x9d9d97, 0x169c9c, 0x8932b8, 0x3c44aa, 0x835432, 0x5e7c16, 0xb02e26, 0x1d1d21};
	/** Brighter ones, for GUIs */
	private static final int[] TEXT_COLOURS = {0xffffff, 0xff681f, 0xff00ff, 0x9ac0cd, 0xffff00, 0xbfff00, 0xff69b4, 0x808080,
			0xd3d3d3, 0x00ffff, 0xa020f0, 0x0000ff, 0x8b4513, 0x00ff00, 0xff0000, 0x000000};
	private static final int[] CABLE_COLOURS = {0xf0f0f0, 0xeb8844, 0xc354cd, 0x6689d3, 0xdecf2a, 0x41cd34, 0xd88198, 0x434343,
			0xababab, 0x287697, 0x7b2fbe, 0x253192, 0x51301a, 0x3b511a, 0xb3312c, 0x1e1b1b};

	public static int getColour(int channel)
	{
		return COLOURS[channel&15];
	}
	public static int getTextColour(int channel)
	{
		return TEXT_COLOURS[channel&15];
	}
	public static int getCableColour(int channel)
	{
		return CABLE_COLOURS[channel&15];
	}
	public static String getName(int channel)
	{
		return StatCollector.translateToLocal("item.fireworksCharge."+ItemDye.field_150923_a[15-(channel&15)]);
	}
	/** @param subtype what follows the key of the label, such as "_output" */
	public static String describe(String subtype, int channel)
	{
		return StatCollector.translateToLocal(Lib.GUI_CONFIG+"redstone_color"+subtype)+" "+getName(channel);
	}
}
