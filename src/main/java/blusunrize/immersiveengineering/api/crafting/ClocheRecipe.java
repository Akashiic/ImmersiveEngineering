package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** What the garden cloche grows from a seed. Other mods may extend this for plants whose outcome depends on more than the item. */
public class ClocheRecipe
{
	public static final List<ClocheRecipe> recipeList = new ArrayList<ClocheRecipe>();
	private static final List<SoilHandler> soilHandlers = new ArrayList<SoilHandler>();
	private static final Random RANDOM = new Random();

	public static class ChanceOutput
	{
		public final ItemStack stack;
		public final float chance;

		public ChanceOutput(ItemStack stack, float chance)
		{
			this.stack = stack;
			this.chance = chance;
		}
	}
	/** Soils of other mods that take the place of dirt */
	public interface SoilHandler
	{
		boolean isDirt(ItemStack soil);
		/** @return how much faster the seed grows in it */
		float getGrowthModifier(ItemStack seed, ItemStack soil);
	}
	public static void registerSoil(SoilHandler handler)
	{
		soilHandlers.add(handler);
	}

	public final List<ChanceOutput> outputs;
	public final IngredientStack seed;
	public final IngredientStack soil;
	public final int time;
	public final Fluid fluid;
	public final ClocheRenderFunction renderFunction;

	/** @param fluid null for water */
	public ClocheRecipe(List<ChanceOutput> outputs, Object seed, Object soil, int time, Fluid fluid, ClocheRenderFunction renderFunction)
	{
		this.outputs = outputs;
		this.seed = IngredientStack.from(seed);
		this.soil = IngredientStack.from(soil);
		this.time = time;
		this.fluid = fluid==null?FluidRegistry.WATER: fluid;
		this.renderFunction = renderFunction;
	}

	public boolean isSeed(ItemStack stack)
	{
		return seed.matchesItemStackIgnoringSize(stack);
	}
	/** @param seed may be null if it is not known yet */
	public boolean isSoil(ItemStack seed, ItemStack stack)
	{
		if(soil.matchesItemStackIgnoringSize(stack))
			return true;
		if(soil.matchesItemStackIgnoringSize(new ItemStack(Blocks.dirt)))
			for(SoilHandler handler : soilHandlers)
				if(handler.isDirt(stack))
					return true;
		return false;
	}
	/** @return what comes out this time, with the chances applied */
	public List<ItemStack> getOutputs(ItemStack seed, ItemStack soil)
	{
		List<ItemStack> list = new ArrayList<ItemStack>();
		for(ChanceOutput output : outputs)
			if(RANDOM.nextFloat()<output.chance)
				list.add(output.stack.copy());
		return list;
	}
	public int getTime(ItemStack seed, ItemStack soil)
	{
		return Math.max(1, (int)(time/getSoilModifier(seed, soil)));
	}
	protected static float getSoilModifier(ItemStack seed, ItemStack soil)
	{
		for(SoilHandler handler : soilHandlers)
			if(handler.isDirt(soil))
				return handler.getGrowthModifier(seed, soil);
		return 1;
	}
	public boolean matches(ItemStack seed, ItemStack soil, FluidStack fluid)
	{
		return fluid!=null && fluid.getFluid()==this.fluid && isSeed(seed) && isSoil(seed, soil);
	}

	public static ClocheRecipe addRecipe(ClocheRecipe recipe)
	{
		recipeList.add(recipe);
		return recipe;
	}
	/** @param hint the last result, which likely still fits */
	public static ClocheRecipe findRecipe(ItemStack seed, ItemStack soil, FluidStack fluid, ClocheRecipe hint)
	{
		if(seed==null || soil==null || fluid==null)
			return null;
		if(hint!=null && hint.matches(seed, soil, fluid))
			return hint;
		for(ClocheRecipe recipe : recipeList)
			if(recipe.matches(seed, soil, fluid))
				return recipe;
		return null;
	}
	/** @return whether there is a recipe with these; one of them may be null */
	public static boolean isValidCombination(ItemStack seed, ItemStack soil)
	{
		for(ClocheRecipe recipe : recipeList)
			if((seed==null || recipe.isSeed(seed)) && (soil==null || recipe.isSoil(seed, soil)))
				return true;
		return false;
	}
	public static boolean isValidFluid(Fluid fluid)
	{
		for(ClocheRecipe recipe : recipeList)
			if(recipe.fluid==fluid)
				return true;
		return false;
	}

	//Soils that show the top of another block
	private static final List<Object[]> soilTextures = new ArrayList<Object[]>();
	public static void registerSoilTexture(ItemStack soil, Block shown, int meta)
	{
		soilTextures.add(new Object[]{IngredientStack.from(soil), shown, meta});
	}
	/** @return the name of a block, "/" and its damage value, or null if the soil is no block */
	public static String getSoilTexture(ItemStack soil)
	{
		for(Object[] entry : soilTextures)
			if(((IngredientStack)entry[0]).matchesItemStackIgnoringSize(soil))
				return Block.blockRegistry.getNameForObject(entry[1])+"/"+entry[2];
		for(SoilHandler handler : soilHandlers)
			if(handler.isDirt(soil))
				return getSoilTexture(new ItemStack(Blocks.dirt));
		Item item = soil.getItem();
		Block block = Block.getBlockFromItem(item);
		return block==Blocks.air?null: Block.blockRegistry.getNameForObject(block)+"/"+item.getMetadata(soil.getItemDamage());
	}
}
