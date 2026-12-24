package blusunrize.immersiveengineering.common.util.compat.computers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

/** What programs can do with a block, whichever mod the computer comes from */
public class ComputerDevice<T extends TileEntity>
{
	public final String name;
	private final Class<T> type;
	private final Predicate<T> connects;
	private final Function<T, T> resolve;
	private final Map<String, Method<T>> methods = new LinkedHashMap<String, Method<T>>();
	private Attachment<T> attachment = (tile, attached) -> {
	};

	public ComputerDevice(String name, Class<T> type, Predicate<T> connects)
	{
		this(name, type, connects, tile -> tile);
	}
	/** @param resolve finds the part that knows everything, given the part next to the computer */
	public ComputerDevice(String name, Class<T> type, Predicate<T> connects, Function<T, T> resolve)
	{
		this.name = name;
		this.type = type;
		this.connects = connects;
		this.resolve = resolve;
	}

	public boolean fits(TileEntity tile)
	{
		return type.isInstance(tile)&&connects.test(type.cast(tile));
	}

	public ComputerDevice<T> onAttach(Attachment<T> attachment)
	{
		this.attachment = attachment;
		return this;
	}
	/** Called on the thread of the server */
	public void setAttached(TileEntity tile, boolean attached)
	{
		T main = resolve.apply(type.cast(tile));
		if(main!=null)
			attachment.set(main, attached);
	}

	/* Methods */

	public ComputerDevice<T> add(String name, Call<T> call, Parameter... parameters)
	{
		if(methods.put(name, new Method<T>(call, null, parameters))!=null)
			throw new IllegalArgumentException("Duplicate method name "+name);
		return this;
	}
	/** Adds a method that pauses the program for some ticks */
	public ComputerDevice<T> addPause(String name, ToIntFunction<T> ticks, String event)
	{
		methods.put(name, new Method<T>((tile, arguments) -> ticks.applyAsInt(tile), event));
		return this;
	}
	public ComputerDevice<T> addEnergy(Function<T, IEnergyStorage> getStorage)
	{
		add("getMaxEnergyStored", (tile, arguments) -> getStorage.apply(tile).getMaxEnergyStored());
		return add("getEnergyStored", (tile, arguments) -> getStorage.apply(tile).getEnergyStored());
	}
	public ComputerDevice<T> addTank(String kind, Function<T, FluidTank> getTank)
	{
		add("get"+kind+"Fluid", (tile, arguments) -> getTank.apply(tile).getFluid());
		return add("get"+kind+"TankSize", (tile, arguments) -> getTank.apply(tile).getCapacity());
	}
	public ComputerDevice<T> addSlots(String kind, Function<T, ItemStack[]> getStacks, int first, int count)
	{
		add("get"+kind+"SlotCount", (tile, arguments) -> count);
		return add("get"+kind+"Stack", (tile, arguments) -> {
			int slot = (Integer)arguments[0];
			if(slot<0||slot>=count)
				throw new IllegalArgumentException("Index is out of bounds, only "+count+" "+kind.toLowerCase()+" slots are available");
			return getStacks.apply(tile)[first+slot];
		}, Parameter.INDEX);
	}

	public String[] getMethodNames()
	{
		return methods.keySet().toArray(new String[0]);
	}
	/** @return what a program waits for after calling this, or null if it goes on at once */
	public String getEvent(String method)
	{
		return methods.get(method).event;
	}
	/**
	 * Called on the thread of the server
	 *
	 * @return something that Lua knows
	 * @throws RuntimeException if the program did something wrong
	 */
	public Object call(TileEntity tile, String name, Object[] arguments)
	{
		Method<T> method = methods.get(name);
		if(method==null)
			throw new IllegalArgumentException("No such method: "+name);
		T main = tile.isInvalid()?null: resolve.apply(type.cast(tile));
		if(main==null)
			throw new IllegalStateException("The block was removed");
		if(arguments.length!=method.parameters.length)
			throw new IllegalArgumentException("Unexpected number of arguments: Expected "+method.parameters.length+", got "+arguments.length);
		Object[] converted = new Object[arguments.length];
		for(int i = 0; i < arguments.length; i++)
			converted[i] = method.parameters[i].convert(arguments[i], i+1);
		return toLua(method.call.apply(main, converted));
	}

	private static Object toLua(Object value)
	{
		if(value instanceof ItemStack)
		{
			ItemStack stack = (ItemStack)value;
			Map<String, Object> details = new HashMap<String, Object>();
			details.put("name", Item.itemRegistry.getNameForObject(stack.getItem()));
			details.put("count", stack.stackSize);
			details.put("maxCount", stack.getMaxStackSize());
			details.put("displayName", stack.getDisplayName());
			details.put("damage", stack.getItemDamage());
			if(stack.isItemStackDamageable())
				details.put("maxDamage", stack.getMaxDamage());
			return details;
		}
		if(value instanceof FluidStack)
		{
			FluidStack stack = (FluidStack)value;
			Map<String, Object> details = new HashMap<String, Object>();
			details.put("name", stack.getFluid().getName());
			details.put("amount", stack.amount);
			details.put("displayName", stack.getLocalizedName());
			return details;
		}
		if(value instanceof List)
		{
			//Lists start at 1 there
			Map<Integer, Object> list = new HashMap<Integer, Object>();
			for(Object entry : (List<?>)value)
				list.put(list.size()+1, toLua(entry));
			return list;
		}
		return value;
	}
	/** @return null for null */
	static <A, B> List<B> map(List<A> list, Function<A, B> property)
	{
		if(list==null)
			return null;
		List<B> mapped = new ArrayList<B>();
		for(A entry : list)
			mapped.add(property.apply(entry));
		return mapped;
	}

	public enum Parameter
	{
		FLAG,
		/** Programs count from 1, but methods get it from 0 */
		INDEX;

		private Object convert(Object argument, int position)
		{
			if(this==FLAG&&argument instanceof Boolean)
				return argument;
			if(this==INDEX&&argument instanceof Number)
				return ((Number)argument).intValue()-1;
			throw new IllegalArgumentException("Unexpected argument type at argument "+position+": Expected "+(this==FLAG?"Boolean": "Integer")
					+", got "+(argument==null?"nil": argument.getClass().getSimpleName()));
		}
	}

	public interface Call<T>
	{
		Object apply(T tile, Object[] arguments);
	}

	public interface Attachment<T>
	{
		void set(T tile, boolean attached);
	}

	private static class Method<T>
	{
		private final Call<T> call;
		private final String event;
		private final Parameter[] parameters;

		private Method(Call<T> call, String event, Parameter... parameters)
		{
			this.call = call;
			this.event = event;
			this.parameters = parameters;
		}
	}
}
