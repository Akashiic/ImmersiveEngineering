package blusunrize.immersiveengineering.common.blocks.devices;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.common.util.Lib;

/** A device with sides that a hammer opens for input, for output, or closes */
public interface ISideConfig
{
	int NONE = -1;
	int INPUT = 0;
	int OUTPUT = 1;

	int getSideConfig(int side);
	/** @return false if the side can not be changed */
	boolean toggleSide(int side, EntityPlayer player);

	static int next(int config)
	{
		return config==INPUT?OUTPUT: config==OUTPUT?NONE: INPUT;
	}
	static String getName(int config)
	{
		return config==INPUT?"in": config==OUTPUT?"out": "none";
	}
	static String getKey(int config)
	{
		return config==INPUT?"input": config==OUTPUT?"output": "none";
	}
	/** The properties of the canonical models */
	static String getLook(ISideConfig tile)
	{
		return "down="+getName(tile.getSideConfig(0))+",up="+getName(tile.getSideConfig(1))+",north="+getName(tile.getSideConfig(2))
				+",south="+getName(tile.getSideConfig(3))+",west="+getName(tile.getSideConfig(4))+",east="+getName(tile.getSideConfig(5));
	}
	/** What a hammer shows about a side and the one behind it */
	static String[] getOverlay(ISideConfig tile, int side, String kind)
	{
		String text = Lib.CANON_DESC+"info.blockSide.";
		return new String[]{
				StatCollector.translateToLocal(text+"facing")+": "+StatCollector.translateToLocal(text+kind+"."+getKey(tile.getSideConfig(side))),
				StatCollector.translateToLocal(text+"opposite")+": "+StatCollector.translateToLocal(text+kind+"."+getKey(tile.getSideConfig(side^1)))
		};
	}
}
