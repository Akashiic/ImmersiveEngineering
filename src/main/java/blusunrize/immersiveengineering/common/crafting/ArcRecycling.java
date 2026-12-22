package blusunrize.immersiveengineering.common.crafting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.util.IELogger;
import blusunrize.immersiveengineering.common.util.Utils;

/** Looks through the recipes of the game to find out what metal the arc furnace can get back from which items */
public class ArcRecycling
{
	/** From the canonical names, those that do not have an entry in the ore dictionary of their own */
	private static final String[] ALLOWED = {
			"hammer", "wirecutter", "screwdriver", "drillhead_iron", "drillhead_steel", "jerrycan",
			"gunpart_barrel", "gunpart_drum", "gunpart_hammer",
			"alu_wallmount", "steel_wallmount", "steel_slope", "alu_slope", "alu_post", "steel_post", "steel_trapdoor", "steel_door",
			"alu_catwalk", "alu_catwalk_stairs", "steel_catwalk", "steel_catwalk_stairs",
			"razor_wire", "metal_barrel", "fluid_pipe", "pipe_valve", "fluid_placer", "connector_structural"
	};
	private static final String[] ALLOWED_KINDS = {
			"sheetmetal_(?!colored_).*", "slab_sheetmetal_.*", "chute_.*",
			"(steel|alu)_scaffolding_.*", "(slab|stairs)_(steel|alu)_scaffolding_.*", "(steel|alu)_fence"
	};
	private static final String[] ALLOWED_VANILLA = {
			"heavy_weighted_pressure_plate", "light_weighted_pressure_plate", "hopper", "iron_trapdoor", "iron_door", "iron_bars",
			"cauldron", "chain", "minecart", "anvil", "chipped_anvil", "damaged_anvil", "lightning_rod"
	};
	private static final String[] ALLOWED_PREFIXES = {"plate", "rod", "stick", "wire", "gear", "scaffolding", "fence"};

	private final List<ItemStack> allowed = new ArrayList<ItemStack>();
	private final List<ItemStack> ignored = new ArrayList<ItemStack>();
	private final List<Calculation> finished = new ArrayList<Calculation>();
	private final List<Calculation> waiting = new ArrayList<Calculation>();

	private ArcRecycling()
	{
		CanonNames names = CanonNames.instance();
		for(String name : ALLOWED)
			add(allowed, names.item("immersiveengineering:"+name));
		for(String kind : ALLOWED_KINDS)
			allowed.addAll(names.itemsLike("immersiveengineering:"+kind));
		for(String name : ALLOWED_VANILLA)
		{
			ItemStack stack = names.item("minecraft:"+name);
			Item item = (Item)Item.itemRegistry.getObject("minecraft:"+name);
			add(allowed, stack!=null||item==null?stack: new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
		}
		add(ignored, new ItemStack(Items.brick));
		add(ignored, new ItemStack(Items.netherbrick));
		add(ignored, names.item("immersiveengineering:hammer"));
		add(ignored, names.item("immersiveengineering:screwdriver"));
		add(ignored, names.item("immersiveengineering:wirecutter"));
	}
	private static void add(List<ItemStack> list, ItemStack stack)
	{
		if(stack!=null)
			list.add(stack);
	}

	private static class Calculation
	{
		private final ItemStack stack;
		private final List<ItemStack> ingots = new ArrayList<ItemStack>();
		private final List<Double> amounts = new ArrayList<Double>();
		/** Parts that can be recycled themselves */
		private final List<ItemStack> parts = new ArrayList<ItemStack>();
		private final List<Double> partAmounts = new ArrayList<Double>();

		private Calculation(ItemStack stack)
		{
			this.stack = Utils.copyStackWithAmount(stack, 1);
		}
		private static void add(List<ItemStack> stacks, List<Double> amounts, ItemStack stack, double amount)
		{
			for(int i=0; i<stacks.size(); i++)
				if(isSame(stacks.get(i), stack))
				{
					amounts.set(i, amounts.get(i)+amount);
					return;
				}
			stacks.add(Utils.copyStackWithAmount(stack, 1));
			amounts.add(amount);
		}
		private void solve(Calculation part)
		{
			for(int i=parts.size()-1; i>=0; i--)
				if(isSame(parts.get(i), part.stack))
				{
					for(int j=0; j<part.ingots.size(); j++)
						add(ingots, amounts, part.ingots.get(j), part.amounts.get(j)*partAmounts.get(i));
					parts.remove(i);
					partAmounts.remove(i);
				}
		}
	}

	/** How worn out something is does not matter */
	private static boolean isSame(ItemStack a, ItemStack b)
	{
		return a.getItem()==b.getItem()&&(a.isItemStackDamageable()||a.getItemDamage()==b.getItemDamage()
				||a.getItemDamage()==OreDictionary.WILDCARD_VALUE||b.getItemDamage()==OreDictionary.WILDCARD_VALUE);
	}
	private static boolean isIn(List<ItemStack> list, ItemStack stack)
	{
		for(ItemStack entry : list)
			if(isSame(entry, stack))
				return true;
		return false;
	}

	private boolean isAllowed(ItemStack stack)
	{
		Item item = stack.getItem();
		if(item instanceof ItemTool||item instanceof ItemHoe||item instanceof ItemShears||item instanceof ItemSword||item instanceof ItemArmor||item instanceof ItemBucket)
			return true;
		if(item==Items.iron_horse_armor||item==Items.golden_horse_armor||item==Items.diamond_horse_armor)
			return true;
		if(isIn(allowed, stack))
			return true;
		for(int id : OreDictionary.getOreIDs(stack))
		{
			String name = OreDictionary.getOreName(id);
			for(String prefix : ALLOWED_PREFIXES)
				if(name.startsWith(prefix)&&name.length()>prefix.length()&&Character.isUpperCase(name.charAt(prefix.length())))
					return true;
		}
		for(Object other : ArcFurnaceRecipe.recyclingAllowed)
			if(ApiUtils.stackMatchesObject(stack, other))
				return true;
		return false;
	}
	private boolean isValidOutput(ItemStack stack)
	{
		if(isIn(ignored, stack))
			return false;
		for(Object invalid : ArcFurnaceRecipe.invalidRecyclingOutput)
			if(ApiUtils.stackMatchesObject(stack, invalid))
				return false;
		return true;
	}

	private void add(ItemStack result, List<ItemStack> inputs)
	{
		if(result==null||result.getItem()==null||result.stackSize<=0||!isAllowed(result))
			return;
		Calculation calculation = new Calculation(result);
		Object[] itself = ApiUtils.breakStackIntoPreciseIngots(result);
		if(isMetal(itself)&&isValidOutput((ItemStack)itself[0]))
			Calculation.add(calculation.ingots, calculation.amounts, (ItemStack)itself[0], (Double)itself[1]);
		else
		{
			if(inputs==null)
				return;
			for(ItemStack input : inputs)
			{
				double amount = Math.max(1, input.stackSize)/(double)result.stackSize;
				Object[] metal = ApiUtils.breakStackIntoPreciseIngots(input);
				if(!isMetal(metal))
				{
					if(isAllowed(input)&&isValidOutput(input))
						Calculation.add(calculation.parts, calculation.partAmounts, input, amount);
				}
				else if(isValidOutput((ItemStack)metal[0]))
					Calculation.add(calculation.ingots, calculation.amounts, (ItemStack)metal[0], (Double)metal[1]*amount);
			}
		}
		if(!calculation.parts.isEmpty())
			waiting.add(calculation);
		else if(!calculation.ingots.isEmpty())
			finished.add(calculation);
	}
	private static boolean isMetal(Object[] brokenDown)
	{
		return brokenDown!=null&&brokenDown[0]!=null&&(Double)brokenDown[1]>0;
	}

	/** @return null if one of the inputs does not exist */
	private static List<ItemStack> getInputs(Object recipe)
	{
		Object[] inputs;
		if(recipe instanceof ShapedOreRecipe)
			inputs = ((ShapedOreRecipe)recipe).getInput();
		else if(recipe instanceof ShapelessOreRecipe)
			inputs = ((ShapelessOreRecipe)recipe).getInput().toArray();
		else if(recipe instanceof ShapedRecipes)
			inputs = ((ShapedRecipes)recipe).recipeItems;
		else if(recipe instanceof ShapelessRecipes)
			inputs = ((ShapelessRecipes)recipe).recipeItems.toArray();
		else
			return null;
		List<ItemStack> stacks = new ArrayList<ItemStack>();
		for(Object input : inputs)
		{
			if(input==null)
				continue;
			ItemStack stack = input instanceof ItemStack?(ItemStack)input: null;
			if(input instanceof List&&!((List<?>)input).isEmpty())
				stack = IEApi.getPreferredStackbyMod(new ArrayList<ItemStack>((List<ItemStack>)input));
			if(stack==null||stack.getItem()==null)
				return null;
			//Some mods leave a wrong size here
			stacks.add(Utils.copyStackWithAmount(stack, 1));
		}
		return stacks;
	}

	private void run()
	{
		for(Object recipe : CraftingManager.getInstance().getRecipeList())
			add(((IRecipe)recipe).getRecipeOutput(), getInputs(recipe));
		for(MetalPressRecipe recipe : MetalPressRecipe.recipeList.values())
		{
			IngredientStack input = recipe.getItemInputs().get(0);
			ItemStack example = input.getExampleStack();
			if(example!=null)
				add(recipe.output, Collections.singletonList(Utils.copyStackWithAmount(example, input.inputSize)));
		}

		//What waits for a part can go on once somebody knows the part
		List<Calculation> known = finished;
		while(!waiting.isEmpty()&&!known.isEmpty())
		{
			List<Calculation> solved = new ArrayList<Calculation>();
			for(Calculation calculation : waiting)
				for(Calculation part : known)
				{
					calculation.solve(part);
					if(calculation.parts.isEmpty())
					{
						solved.add(calculation);
						break;
					}
				}
			waiting.removeAll(solved);
			finished.addAll(solved);
			known = solved;
		}
		List<Calculation> all = new ArrayList<Calculation>(finished);
		for(Calculation calculation : waiting)
			if(!calculation.ingots.isEmpty())
			{
				IELogger.debug("Couldn't fully analyze "+calculation.stack+", missing knowledge for "+calculation.parts);
				all.add(calculation);
			}

		Set<String> done = new HashSet<String>();
		for(Calculation calculation : all)
		{
			ItemStack stack = calculation.stack;
			if(stack.isItemStackDamageable())
				stack.setItemDamage(OreDictionary.WILDCARD_VALUE);
			stack.setTagCompound(null);
			if(done.add(Item.getIdFromItem(stack.getItem())+":"+stack.getItemDamage())&&!ArcRecyclingRecipe.getOutputs(calculation.ingots, calculation.amounts, 1).isEmpty())
				ArcFurnaceRecipe.recipeList.add(new ArcRecyclingRecipe(calculation.ingots, calculation.amounts, stack, 100, 512));
		}
	}

	/** Replaces all recipes for recycling */
	public static void updateRecipes()
	{
		long start = System.currentTimeMillis();
		ArcFurnaceRecipe.recipeList.removeIf(recipe -> ArcFurnaceRecipe.RECYCLING.equals(recipe.specialRecipeType));
		int others = ArcFurnaceRecipe.recipeList.size();
		new ArcRecycling().run();
		IELogger.info("Found "+(ArcFurnaceRecipe.recipeList.size()-others)+" items for recycling in the arc furnace, took "+(System.currentTimeMillis()-start)+" milliseconds");
	}
}
