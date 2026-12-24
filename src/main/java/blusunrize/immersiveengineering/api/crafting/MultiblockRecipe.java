package blusunrize.immersiveengineering.api.crafting;

import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.api.ApiUtils;

/** What a machine can do to items and fluids in a while */
public abstract class MultiblockRecipe
{
	private static final Map<Class<?>, Double> TIME_MODIFIERS = new HashMap<Class<?>, Double>();
	private static final Map<Class<?>, Double> ENERGY_MODIFIERS = new HashMap<Class<?>, Double>();

	private String id;

	/** In ticks, before what the config says */
	public abstract int getBaseTime();
	/** In RF, for the whole time, before what the config says */
	public abstract int getBaseEnergy();
	public final int getTotalProcessTime()
	{
		Double modifier = TIME_MODIFIERS.get(getClass());
		return modifier==null?getBaseTime(): (int)Math.max(1, getBaseTime()*modifier);
	}
	public final int getTotalProcessEnergy()
	{
		Double modifier = ENERGY_MODIFIERS.get(getClass());
		return modifier==null?getBaseEnergy(): (int)Math.max(1, getBaseEnergy()*modifier);
	}
	/** For all recipes of a kind */
	public static void setModifiers(Class<? extends MultiblockRecipe> type, double time, double energy)
	{
		TIME_MODIFIERS.put(type, time);
		ENERGY_MODIFIERS.put(type, energy);
	}
	/** How many ticks the machine can do on top in one tick, if it gets more energy than it needs */
	public int getMultipleProcessTicks()
	{
		return 0;
	}

	public List<IngredientStack> getItemInputs()
	{
		return Collections.emptyList();
	}
	/** What always comes out */
	public List<ItemStack> getItemOutputs()
	{
		return Collections.emptyList();
	}
	/** What comes out this time */
	public List<ItemStack> getActualItemOutputs()
	{
		return getItemOutputs();
	}
	public List<FluidStack> getFluidInputs()
	{
		return Collections.emptyList();
	}
	public List<FluidStack> getFluidOutputs()
	{
		return Collections.emptyList();
	}
	/** Whether a machine should look if its slots still hold the inputs, while it works */
	public boolean shouldCheckItemAvailability()
	{
		return true;
	}

	protected static List<IngredientStack> ingredients(Object... inputs)
	{
		List<IngredientStack> list = new ArrayList<IngredientStack>();
		for(Object input : inputs)
			if(input!=null&&!(input instanceof List&&((List<?>)input).isEmpty()))
				list.add(IngredientStack.from(input));
		return list;
	}
	protected static List<ItemStack> stacks(ItemStack... stacks)
	{
		List<ItemStack> list = new ArrayList<ItemStack>();
		for(ItemStack stack : stacks)
			if(stack!=null)
				list.add(stack);
		return list;
	}

	/** The name that a machine writes down to find the recipe again */
	public String getId()
	{
		if(id==null)
		{
			StringBuilder name = new StringBuilder();
			for(IngredientStack input : getItemInputs())
			{
				ItemStack example = input.getExampleStack();
				name.append(input.getOreName()!=null?input.getOreName(): nameOf(example)).append('*').append(input.inputSize).append(';');
			}
			for(FluidStack input : getFluidInputs())
				name.append(nameOf(input)).append(';');
			name.append('>');
			for(ItemStack output : getItemOutputs())
				name.append(nameOf(output)).append(';');
			for(FluidStack output : getFluidOutputs())
				name.append(nameOf(output)).append(';');
			id = name.toString();
		}
		return id;
	}
	private static String nameOf(ItemStack stack)
	{
		return stack==null?"": ApiUtils.nameFromStack(stack)+":"+stack.getItemDamage()+"*"+stack.stackSize+(stack.hasTagCompound()?stack.getTagCompound(): "");
	}
	private static String nameOf(FluidStack stack)
	{
		return stack.getFluid().getName()+"*"+stack.amount+(stack.tag==null?"": stack.tag);
	}

	public static <R extends MultiblockRecipe> R findById(Collection<? extends R> recipes, String id)
	{
		for(R recipe : recipes)
			if(recipe.getId().equals(id))
				return recipe;
		return null;
	}
}
