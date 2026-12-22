package blusunrize.immersiveengineering.api.energy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.common.IEContent;

/**
 * @author BluSunrize - 23.04.2015
 *
 * The Fuel Handler for the Diesel Generator. Use this to register custom fuels
 */
public class DieselHandler
{
	static HashMap<String, Integer> dieselGenBurnTime = new HashMap<String, Integer>();
	static Set<Fluid> drillFuel = new HashSet<Fluid>();
	/**
	 * @param fuel the fluid to be used as fuel
	 * @param time the total burn time gained from 1000 mB
	 */
	public static void registerFuel(Fluid fuel, int time)
	{
		if(fuel!=null)
			dieselGenBurnTime.put(fuel.getName(), time);
	}
	public static int getBurnTime(Fluid fuel)
	{
		if(fuel!=null)
			return dieselGenBurnTime.getOrDefault(fuel.getName(), 0);
		return 0;
	}
	public static boolean isValidFuel(Fluid fuel)
	{
		if(fuel!=null)
			return dieselGenBurnTime.containsKey(fuel.getName());
		return false;
	}
	public static HashMap<String, Integer> getFuelValues()
	{
		return dieselGenBurnTime;
	}
	public static Map<String, Integer> getFuelValuesSorted(boolean inverse)
	{
		return ApiUtils.sortMap(dieselGenBurnTime, inverse);
	}

	public static void registerDrillFuel(Fluid fuel)
	{
		if(fuel!=null)
			drillFuel.add(fuel);
	}
	public static boolean isValidDrillFuel(Fluid fuel)
	{
		return fuel!=null && drillFuel.contains(fuel);
	}

	/** What a squeezer or a fermenter does: it always takes 80 ticks */
	public static abstract class ExtractionRecipe extends MultiblockRecipe
	{
		private static final int PROCESS_TIME = 80;
		public final Object input;
		public final ItemStack output;
		/** How long the energy lasts at 80 RF per tick */
		public final int time;
		public final FluidStack fluid;
		private final List<IngredientStack> inputs;

		protected ExtractionRecipe(Object input, int time, FluidStack fluid, ItemStack itemOutput)
		{
			this.input = ApiUtils.convertToValidRecipeInput(input);
			this.output = itemOutput;
			this.time = time;
			this.fluid = fluid;
			this.inputs = ingredients(this.input);
		}
		@Override
		public int getTotalProcessTime()
		{
			return PROCESS_TIME;
		}
		@Override
		public int getTotalProcessEnergy()
		{
			return time*80;
		}
		@Override
		public List<IngredientStack> getItemInputs()
		{
			return inputs;
		}
		@Override
		public List<ItemStack> getItemOutputs()
		{
			return stacks(output);
		}
		@Override
		public List<FluidStack> getFluidOutputs()
		{
			return fluid==null?Collections.<FluidStack>emptyList(): Collections.singletonList(fluid);
		}
		/** @return if the stack has enough items */
		public boolean matches(ItemStack stack)
		{
			return stack!=null&&!inputs.isEmpty()&&stack.stackSize>=inputs.get(0).inputSize&&inputs.get(0).matchesItemStackIgnoringSize(stack);
		}
		private static <R extends ExtractionRecipe> R find(List<R> recipes, ItemStack stack)
		{
			for(R recipe : recipes)
				if(recipe.matches(stack))
					return recipe;
			return null;
		}
	}

	public static class SqueezerRecipe extends ExtractionRecipe
	{
		public SqueezerRecipe(Object input, int time, FluidStack fluid, ItemStack itemOutput)
		{
			super(input, time, fluid, itemOutput);
		}
	}
	public static ArrayList<SqueezerRecipe> squeezerList = new ArrayList<SqueezerRecipe>();
	public static void addSqueezerRecipe(Object input, int time, FluidStack fluid, ItemStack itemOutput)
	{
		if(input instanceof String && !OreDictionary.doesOreNameExist((String)input))
			return;
		squeezerList.add(new SqueezerRecipe(input, time, fluid, itemOutput));
	}
	public static SqueezerRecipe findSqueezerRecipe(ItemStack input)
	{
		return ExtractionRecipe.find(squeezerList, input);
	}
	public static List<SqueezerRecipe> removeSqueezerRecipes(ItemStack stack)
	{
		List<SqueezerRecipe> list = new ArrayList();
		Iterator<SqueezerRecipe> it = squeezerList.iterator();
		while(it.hasNext())
		{
			SqueezerRecipe ir = it.next();
			if(OreDictionary.itemMatches(ir.output, stack, true))
			{
				list.add(ir);
				it.remove();
			}
		}
		return list;
	}
	public static Map<String, Integer> getPlantoilValuesSorted(boolean inverse)
	{
		HashMap<String, Integer> map = new HashMap<String, Integer>();
		for(SqueezerRecipe recipe : squeezerList)
			if(recipe.fluid!=null && recipe.fluid.getFluid()==IEContent.fluidPlantoil)
			{
				ItemStack is = (ItemStack)(recipe.input instanceof ArrayList?((ArrayList)recipe.input).get(0): recipe.input instanceof ItemStack?recipe.input: null);
				map.put(is.getDisplayName(), recipe.fluid.amount);
			}
		return ApiUtils.sortMap(map, inverse);
	}

	public static class FermenterRecipe extends ExtractionRecipe
	{
		public FermenterRecipe(Object input, int time, FluidStack fluid, ItemStack itemOutput)
		{
			super(input, time, fluid, itemOutput);
		}
	}
	public static ArrayList<FermenterRecipe> fermenterList = new ArrayList<FermenterRecipe>();
	public static void addFermenterRecipe(Object input, int time, FluidStack fluid, ItemStack itemOutput)
	{
		if(input instanceof String && !OreDictionary.doesOreNameExist((String)input))
			return;
		fermenterList.add(new FermenterRecipe(input, time, fluid, itemOutput));
	}
	public static FermenterRecipe findFermenterRecipe(ItemStack input)
	{
		return ExtractionRecipe.find(fermenterList, input);
	}
	public static List<FermenterRecipe> removeFermenterRecipes(ItemStack stack)
	{
		List<FermenterRecipe> list = new ArrayList();
		Iterator<FermenterRecipe> it = fermenterList.iterator();
		while(it.hasNext())
		{
			FermenterRecipe ir = it.next();
			if(OreDictionary.itemMatches(ir.output, stack, true))
			{
				list.add(ir);
				it.remove();
			}
		}
		return list;
	}
	public static Map<String, Integer> getEthanolValuesSorted(boolean inverse)
	{
		HashMap<String, Integer> map = new HashMap<String, Integer>();
		for(FermenterRecipe recipe : fermenterList)
			if(recipe.fluid!=null && recipe.fluid.getFluid()==IEContent.fluidEthanol)
			{
				ItemStack is = (ItemStack)(recipe.input instanceof ArrayList?((ArrayList)recipe.input).get(0): recipe.input instanceof ItemStack?recipe.input: null);
				if(is!=null)
					map.put(is.getDisplayName(), recipe.fluid.amount);
			}
		return ApiUtils.sortMap(map, inverse);
	}

	public static class RefineryRecipe extends MultiblockRecipe
	{
		public final FluidStack input0;
		/** Can be null */
		public final FluidStack input1;
		public final FluidStack output;
		/** Has to be there but is not used up. Can be null, then its slot has to be empty. */
		public final IngredientStack catalyst;
		private final int energy;

		public RefineryRecipe(FluidStack input0, FluidStack input1, FluidStack output)
		{
			this(input0, input1, output, null, 80);
		}
		/** @param energy for one tick, which is all that the recipe takes */
		public RefineryRecipe(FluidStack input0, FluidStack input1, FluidStack output, Object catalyst, int energy)
		{
			this.input0 = input0;
			this.input1 = input1;
			this.output = output;
			this.catalyst = catalyst==null?null: IngredientStack.from(ApiUtils.convertToValidRecipeInput(catalyst));
			this.energy = energy;
		}
		@Override
		public int getTotalProcessTime()
		{
			return 1;
		}
		@Override
		public int getTotalProcessEnergy()
		{
			return energy;
		}
		@Override
		public List<FluidStack> getFluidInputs()
		{
			return input1==null?Collections.singletonList(input0): Arrays.asList(input0, input1);
		}
		@Override
		public List<FluidStack> getFluidOutputs()
		{
			return Collections.singletonList(output);
		}

		public boolean matchesCatalyst(ItemStack stack)
		{
			return catalyst==null?stack==null: stack!=null&&catalyst.matchesItemStackIgnoringSize(stack);
		}
		/** The fluids can be in either order */
		public boolean matches(FluidStack first, FluidStack second)
		{
			return covers(input0, first)&&covers(input1, second)||covers(input0, second)&&covers(input1, first);
		}
		private static boolean covers(FluidStack needed, FluidStack there)
		{
			return needed==null?there==null: there!=null&&there.containsFluid(needed);
		}
	}
	public static ArrayList<RefineryRecipe> refineryList = new ArrayList<RefineryRecipe>();
	public static void addRefineryRecipe(FluidStack input0, FluidStack input1, FluidStack output)
	{
		refineryList.add(new RefineryRecipe(input0, input1, output));
	}
	public static void addRefineryRecipe(FluidStack input0, FluidStack input1, FluidStack output, Object catalyst, int energy)
	{
		refineryList.add(new RefineryRecipe(input0, input1, output, catalyst, energy));
	}
	/** Finds a recipe for these fluids, whatever their amounts, while one of them can still be missing */
	public static RefineryRecipe findIncompleteRefineryRecipe(FluidStack input0, FluidStack input1)
	{
		if(input0==null&&input1==null)
			return null;
		for(RefineryRecipe recipe : refineryList)
			if(input0==null||input1==null)
			{
				FluidStack there = input0==null?input1: input0;
				if(there.isFluidEqual(recipe.input0)||there.isFluidEqual(recipe.input1))
					return recipe;
			}
			else if(input0.isFluidEqual(recipe.input0)&&input1.isFluidEqual(recipe.input1)||input0.isFluidEqual(recipe.input1)&&input1.isFluidEqual(recipe.input0))
				return recipe;
		return null;
	}
	/** Finds a recipe for these two fluids, whatever their amounts and the catalyst */
	public static RefineryRecipe findRefineryRecipe(FluidStack input0, FluidStack input1)
	{
		return input0==null||input1==null?null: findIncompleteRefineryRecipe(input0, input1);
	}
	/** Finds what can be made right now */
	public static RefineryRecipe findRefineryRecipe(FluidStack input0, FluidStack input1, ItemStack catalyst)
	{
		for(RefineryRecipe recipe : refineryList)
			if(recipe.matchesCatalyst(catalyst)&&recipe.matches(input0, input1))
				return recipe;
		return null;
	}
}
