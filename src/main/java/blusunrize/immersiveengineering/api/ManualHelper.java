package blusunrize.immersiveengineering.api;

import blusunrize.lib.manual.ManualInstance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The Engineer's Manual. Its entries are files, see {@link ManualInstance}; other mods add theirs by listing them in
 * assets/immersiveengineering/manual/autoload.json in their own JAR. Only for the client.
 *
 * @author BluSunrize - 04.07.2015
 */
public class ManualHelper
{
	public static String CAT_RESOURCES = "resources";
	public static String CAT_WORKBENCHES_STORAGE = "workbenches_storage";
	public static String CAT_CONSTRUCTION = "construction";
	public static String CAT_ELECTRICAL_GRIDS = "electrical_grids";
	public static String CAT_EXPLOSIVES_WEAPONRY = "explosives_weaponry";
	public static String CAT_TOOLS = "tools";
	public static String CAT_SIMPLE_MACHINERY = "simple_machinery";
	public static String CAT_LARGE_FURNACES_OVENS = "large_furnaces_ovens";
	public static String CAT_HEAVY_MACHINERY = "heavy_machinery";
	public static String CAT_UPDATE = "updates";

	/** Tables that are filled when the manual is opened, by the name that entries use */
	public static final Map<String, Supplier<String[][]>> DYNAMIC_TABLES = new HashMap<String, Supplier<String[][]>>();
	private static final List<Function<String, Object>> CONFIG_GETTERS = new ArrayList<Function<String, Object>>();

	public static ManualInstance ieManualInstance;

	public static ManualInstance getManual()
	{
		return ieManualInstance;
	}

	/** @param getter gives the value for a key in the text of an entry, or null if it does not know it. Lists are given as List */
	public static void addConfigGetter(Function<String, Object> getter)
	{
		CONFIG_GETTERS.add(getter);
	}
	/** @return null if there is no such key */
	public static Object getConfigValue(String key)
	{
		for(Function<String, Object> getter : CONFIG_GETTERS)
		{
			Object value = getter.apply(key);
			if(value!=null)
				return value;
		}
		return null;
	}
}
