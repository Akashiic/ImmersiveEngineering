package blusunrize.immersiveengineering.api.tool;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import blusunrize.immersiveengineering.api.wires.IWireCoil;

/** Decides which items go into which part of a toolbox */
public class ToolboxHandler
{
	public enum ToolboxCategory
	{
		FOOD("food", 0, 2, ToolboxHandler::isFood),
		TOOL("tool", 3, 9, ToolboxHandler::isTool),
		WIRING("wire", 10, 15, ToolboxHandler::isWiring),
		ANY("any", 16, 22, stack -> true);

		public final String name;
		private final int first;
		private final int last;
		private final Predicate<ItemStack> filter;

		ToolboxCategory(String name, int first, int last, Predicate<ItemStack> filter)
		{
			this.name = name;
			this.first = first;
			this.last = last;
			this.filter = filter;
		}
		public int getFirstSlot()
		{
			return first;
		}
		public int getLastSlot()
		{
			return last;
		}
		public boolean accepts(ItemStack stack)
		{
			return filter.test(stack);
		}
		public static ToolboxCategory ofSlot(int slot)
		{
			for(ToolboxCategory category : values())
				if(slot<=category.last)
					return category;
			return ANY;
		}
	}

	private static final List<Predicate<ItemStack>> tools = new ArrayList<Predicate<ItemStack>>();
	private static final List<Predicate<ItemStack>> foods = new ArrayList<Predicate<ItemStack>>();
	private static final List<Predicate<ItemStack>> wiring = new ArrayList<Predicate<ItemStack>>();

	static
	{
		tools.add(stack -> stack.getItem() instanceof ITool && ((ITool)stack.getItem()).isTool(stack));
		tools.add(stack -> stack.getItem() instanceof ItemTool || stack.getItem() instanceof ItemHoe || stack.getItem() instanceof ItemShears);
		tools.add(stack -> !stack.getItem().getToolClasses(stack).isEmpty());
		foods.add(stack -> stack.getItem() instanceof ItemFood);
		wiring.add(stack -> stack.getItem() instanceof IWireCoil);
	}

	public static boolean isTool(ItemStack stack)
	{
		return matches(tools, stack);
	}
	public static void addToolType(Predicate<ItemStack> filter)
	{
		tools.add(filter);
	}
	public static boolean isFood(ItemStack stack)
	{
		return matches(foods, stack);
	}
	public static void addFoodType(Predicate<ItemStack> filter)
	{
		foods.add(filter);
	}
	public static boolean isWiring(ItemStack stack)
	{
		return matches(wiring, stack);
	}
	public static void addWiringType(Predicate<ItemStack> filter)
	{
		wiring.add(filter);
	}
	private static boolean matches(List<Predicate<ItemStack>> filters, ItemStack stack)
	{
		for(Predicate<ItemStack> filter : filters)
			if(filter.test(stack))
				return true;
		return false;
	}
}
