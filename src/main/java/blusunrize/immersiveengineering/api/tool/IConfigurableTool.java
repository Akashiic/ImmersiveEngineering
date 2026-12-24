package blusunrize.immersiveengineering.api.tool;

import net.minecraft.item.ItemStack;

/**
 * @author BluSunrize - 24.07.2017
 * <p>
 * Tools whose settings can be changed in the Engineer's Workbench
 */
public interface IConfigurableTool
{
	/**
	 * @return false for items that can not go into the workbench
	 */
	boolean canConfigure(ItemStack stack);

	/**
	 * @return the settings that are on or off, with where to draw them. Only used for the GUI, so this is called on the client
	 */
	ToolConfigBoolean[] getBooleanOptions(ItemStack stack);

	/**
	 * @return the settings that are numbers, with where to draw them. Only used for the GUI, so this is called on the client
	 */
	ToolConfigFloat[] getFloatOptions(ItemStack stack);

	/**
	 * Called on both sides when a setting was changed
	 *
	 * @param value a Boolean or a Float
	 */
	void applyConfigOption(ItemStack stack, String key, Object value);

	/** @return the translated name of the setting */
	String fomatConfigName(ItemStack stack, ToolConfig config);

	/** @return the translated tooltip of the setting */
	String fomatConfigDescription(ItemStack stack, ToolConfig config);

	abstract class ToolConfig
	{
		public final int x;
		public final int y;
		public final String name;

		protected ToolConfig(String name, int x, int y)
		{
			this.name = name;
			this.x = x;
			this.y = y;
		}
	}

	class ToolConfigBoolean extends ToolConfig
	{
		public final boolean value;

		public ToolConfigBoolean(String name, int x, int y, boolean value)
		{
			super(name, x, y);
			this.value = value;
		}
	}

	class ToolConfigFloat extends ToolConfig
	{
		public final float value;
		public final float min;
		public final float max;

		public ToolConfigFloat(String name, int x, int y, float value)
		{
			this(name, x, y, value, 0, 1);
		}
		public ToolConfigFloat(String name, int x, int y, float value, float min, float max)
		{
			super(name, x, y);
			this.value = value;
			this.min = min;
			this.max = max;
		}
	}
}
