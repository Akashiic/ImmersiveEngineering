package blusunrize.immersiveengineering.api.tool;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** What a machine interface can find out about machines */
public class MachineInterfaceHandler
{
	public static final String ACTIVE = "basic/active";
	public static final String ITEM_INPUT = "basic/item_input";
	public static final String ITEM_OUTPUT = "basic/item_output";
	public static final String FLUID_INPUT = "basic/fluid_input";
	public static final String FLUID_OUTPUT = "basic/fluid_output";
	public static final String ENERGY = "basic/energy_storage";

	private static final Map<String, CheckOption<?>[]> CHECKS = new HashMap<String, CheckOption<?>[]>();

	static
	{
		register(ACTIVE,
				new CheckOption<BooleanSupplier>("yes", state -> state.getAsBoolean()?15: 0),
				new CheckOption<BooleanSupplier>("no", state -> state.getAsBoolean()?0: 15));
		for(String key : new String[]{ITEM_INPUT, ITEM_OUTPUT, FLUID_INPUT, FLUID_OUTPUT, ENERGY})
			register(key, buildComparativeOptions(DoubleSupplier::getAsDouble));
	}

	public static void register(String key, CheckOption<?>... options)
	{
		CHECKS.put(key, options);
	}
	/** Options for something that can be filled in part, from 0 to 1 */
	@SuppressWarnings("unchecked")
	public static <T> CheckOption<T>[] buildComparativeOptions(Function<T, Double> fill)
	{
		return new CheckOption[]{
				new CheckOption<T>("comparator", value -> (int)Math.ceil(Math.max(fill.apply(value), 0)*15)),
				new CheckOption<T>("empty", value -> fill.apply(value)<=0?15: 0),
				new CheckOption<T>("quarter", value -> fill.apply(value)>.25?15: 0),
				new CheckOption<T>("half", value -> fill.apply(value)>.5?15: 0),
				new CheckOption<T>("three_quarter", value -> fill.apply(value)>.75?15: 0),
				new CheckOption<T>("full", value -> fill.apply(value)>=1?15: 0)
		};
	}

	/** One of the questions about a part of a machine; the answer is a redstone signal */
	public static class CheckOption<T>
	{
		private final String name;
		private final ToIntFunction<T> condition;

		public CheckOption(String name, ToIntFunction<T> condition)
		{
			this.name = name;
			this.condition = condition;
		}
		/** The end of its key in the lang file */
		public String getName()
		{
			return name;
		}
		public int getValue(T instance)
		{
			return condition.applyAsInt(instance);
		}
	}

	/** A part of a machine that can be asked about */
	public static class MachineCheck<T>
	{
		private final T instance;
		private final String key;
		private final CheckOption<T>[] options;

		public MachineCheck(T instance, String key, CheckOption<T>[] options)
		{
			this.instance = instance;
			this.key = key;
			this.options = options;
		}
		/** With the options that are registered for the key */
		@SuppressWarnings("unchecked")
		public MachineCheck(T instance, String key)
		{
			this(instance, key, (CheckOption<T>[])CHECKS.get(key));
		}
		/** The end of its key in the lang file */
		public String getName()
		{
			return key.replace('/', '.');
		}
		public CheckOption<T>[] getOptions()
		{
			return options;
		}
		/** @return the signal for one of the options, or 0 if there is none */
		public int getValue(int option)
		{
			return option>=0 && option<options.length?options[option].getValue(instance): 0;
		}
	}

	/** For tiles that a machine interface can be attached to */
	public interface IMachineInterfaceConnection
	{
		/** @return null if this is not a place for one */
		MachineCheck<?>[] getAvailableChecks();
	}
}
