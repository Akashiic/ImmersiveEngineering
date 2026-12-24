package blusunrize.immersiveengineering.common.util.compat.agricraft;

import blusunrize.immersiveengineering.api.crafting.StackWithChance;
import blusunrize.immersiveengineering.api.crafting.ClocheRenderFunction.DrawnPlant;
import blusunrize.immersiveengineering.api.crafting.ClocheRenderFunction.Plant;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import com.google.common.base.Optional;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import blusunrize.immersiveengineering.api.crafting.ClocheRecipe;
import blusunrize.immersiveengineering.api.crafting.ClocheRenderFunction;
import blusunrize.immersiveengineering.common.util.IELogger;
import blusunrize.immersiveengineering.common.util.compat.IECompatModule;

/**
 * Lets the garden cloche grow everything that AgriCraft can plant. Seeds without stats count as 1/1/1, like in AgriCraft,
 * unless the cloche has a recipe of its own for them.
 */
public class AgriCraftHelper extends IECompatModule
{
	/** How long the crops of the game take in the cloche */
	private static final int BASE_TIME = 800;
	private final Random random = new Random();

	private Object apiV2;
	private Method apiIsHandled;
	private Method plantStatsFromStack;
	private Method statsGetGrowth;
	private Method statsGetGain;
	private Method statsGetStrength;
	private Method isValidSeed;
	private Method getPlantFromStack;
	private Method plantGetGrowthRate;
	private Method plantGetFruitsOnHarvest;
	private Method plantGetBlock;
	private Method plantGetSeed;
	private Method plantGetAllFruits;
	private Method getPlants;
	private Method requirementGetSoil;
	private Method blockWithMetaToStack;
	/** The recipes that plants have without this module */
	private final Map<Object, Optional<ClocheRecipe>> ownRecipes = new ConcurrentHashMap<Object, Optional<ClocheRecipe>>();
	private Method plantGetGrowthRequirement;
	private Method requirementIsValidSoil;
	private Constructor<?> blockWithMetaConstructor;
	private java.lang.reflect.Field growthMultiplierField;

	@Override
	public void preInit()
	{
	}

	@Override
	public void init()
	{
	}

	@Override
	public void postInit()
	{
		try
		{
			resolveReflection();
			ClocheRecipe.recipeList.add(0, new GeneticRecipe(true));
			ClocheRecipe.recipeList.add(new GeneticRecipe(false));
			IELogger.info("Garden Cloche AgriCraft compat: genetic seed handler registered.");
		}
		catch(Exception e)
		{
			IELogger.error("Garden Cloche AgriCraft compat could not resolve API v2/runtime crop methods: "+e.getMessage());
		}
	}

	private void resolveReflection() throws Exception
	{
		Class<?> apiEntry = Class.forName("com.InfinityRaider.AgriCraft.api.API");
		apiV2 = apiEntry.getMethod("getAPI", int.class).invoke(null, 2);
		apiIsHandled = apiV2.getClass().getMethod("isHandledByAgricraft", ItemStack.class);

		Class<?> plantStats = Class.forName("com.InfinityRaider.AgriCraft.farming.PlantStats");
		plantStatsFromStack = plantStats.getMethod("getStatsFromStack", ItemStack.class);
		statsGetGrowth = plantStats.getMethod("getGrowth");
		statsGetGain = plantStats.getMethod("getGain");
		statsGetStrength = plantStats.getMethod("getStrength");

		Class<?> cropPlantHandler = Class.forName("com.InfinityRaider.AgriCraft.farming.CropPlantHandler");
		Class<?> cropPlant = Class.forName("com.InfinityRaider.AgriCraft.farming.cropplant.CropPlant");
		isValidSeed = cropPlantHandler.getMethod("isValidSeed", ItemStack.class);
		getPlantFromStack = cropPlantHandler.getMethod("getPlantFromStack", ItemStack.class);
		plantGetGrowthRate = cropPlant.getMethod("getGrowthRate");
		plantGetFruitsOnHarvest = cropPlant.getMethod("getFruitsOnHarvest", int.class, Random.class);
		plantGetBlock = cropPlant.getMethod("getBlock");
		plantGetSeed = cropPlant.getMethod("getSeed");
		plantGetAllFruits = cropPlant.getMethod("getAllFruits");
		getPlants = cropPlantHandler.getMethod("getPlants");
		plantGetGrowthRequirement = cropPlant.getMethod("getGrowthRequirement");

		Class<?> blockWithMeta = Class.forName("com.InfinityRaider.AgriCraft.api.v1.BlockWithMeta");
		Class<?> growthRequirement = Class.forName("com.InfinityRaider.AgriCraft.api.v1.IGrowthRequirement");
		requirementIsValidSoil = growthRequirement.getMethod("isValidSoil", blockWithMeta);
		requirementGetSoil = growthRequirement.getMethod("getSoil");
		blockWithMetaToStack = blockWithMeta.getMethod("toStack");
		blockWithMetaConstructor = blockWithMeta.getConstructor(Block.class, int.class);

		Class<?> configuration = Class.forName("com.InfinityRaider.AgriCraft.handler.ConfigurationHandler");
		growthMultiplierField = configuration.getField("growthMultiplier");
	}

	private boolean hasGeneticStats(ItemStack seed)
	{
		if(seed==null || !seed.hasTagCompound())
			return false;
		return seed.getTagCompound().hasKey("growth")
				&& seed.getTagCompound().hasKey("gain")
				&& seed.getTagCompound().hasKey("strength");
	}

	private boolean isAgriCraftSeed(ItemStack seed)
	{
		if(seed==null || seed.getItem()==null)
			return false;
		try
		{
			return Boolean.TRUE.equals(isValidSeed.invoke(null, seed)) && Boolean.TRUE.equals(apiIsHandled.invoke(apiV2, seed));
		}
		catch(Exception e)
		{
			return false;
		}
	}

	private Collection<?> getAllPlants()
	{
		try
		{
			return (Collection<?>)getPlants.invoke(null);
		}
		catch(Exception e)
		{
			return Collections.emptyList();
		}
	}

	/** @return the recipe that the cloche has for the plain seed, or null */
	private ClocheRecipe getOwnRecipe(Object plant)
	{
		if(plant==null)
			return null;
		Optional<ClocheRecipe> known = ownRecipes.get(plant);
		if(known==null)
		{
			known = Optional.absent();
			try
			{
				ItemStack seed = (ItemStack)plantGetSeed.invoke(plant);
				for(ClocheRecipe recipe : ClocheRecipe.recipeList)
					if(!(recipe instanceof GeneticRecipe) && recipe.isSeed(seed))
					{
						known = Optional.of(recipe);
						break;
					}
			}
			catch(Exception e)
			{
				IELogger.error("The seed of an AgriCraft plant could not be read: "+e);
			}
			ownRecipes.put(plant, known);
		}
		return known.orNull();
	}

	private Object getPlant(ItemStack seed)
	{
		try
		{
			return getPlantFromStack.invoke(null, seed);
		}
		catch(Exception e)
		{
			return null;
		}
	}

	private Object getStats(ItemStack seed)
	{
		try
		{
			return plantStatsFromStack.invoke(null, seed);
		}
		catch(Exception e)
		{
			return null;
		}
	}

	private int getStat(ItemStack seed, Method getter)
	{
		Object stats = getStats(seed);
		if(stats==null)
			return 1;
		try
		{
			return Math.max(1, ((Number)getter.invoke(stats)).intValue());
		}
		catch(Exception e)
		{
			return 1;
		}
	}

	private float getGlobalGrowthMultiplier()
	{
		try
		{
			return Math.max(0f, growthMultiplierField.getFloat(null));
		}
		catch(Exception e)
		{
			return 1f;
		}
	}

	private static Block itemBlock(ItemStack stack)
	{
		return stack!=null && stack.getItem()!=null?Block.getBlockFromItem(stack.getItem()):null;
	}

	private static int itemBlockMetadata(ItemStack stack)
	{
		if(stack==null || stack.getItem()==null)
			return 0;
		int metadata = stack.getItemDamage();
		if(stack.getItem() instanceof ItemBlock)
			metadata = ((ItemBlock)stack.getItem()).getMetadata(metadata);
		return metadata;
	}

	private boolean testSoil(Object requirement, Block block, int metadata)
	{
		if(requirement==null || block==null || block==Blocks.air)
			return false;
		try
		{
			Object blockWithMeta = blockWithMetaConstructor.newInstance(block, metadata);
			return Boolean.TRUE.equals(requirementIsValidSoil.invoke(requirement, blockWithMeta));
		}
		catch(Exception e)
		{
			return false;
		}
	}

	private boolean isCorrectSoil(Object plant, ItemStack soil)
	{
		if(plant==null || soil==null)
			return false;
		try
		{
			Object requirement = plantGetGrowthRequirement.invoke(plant);
			if(requirement==null)
				return isDirt(soil);

			Block actualBlock = itemBlock(soil);
			int actualMeta = itemBlockMetadata(soil);
			if(testSoil(requirement, actualBlock, actualMeta))
				return true;

			return isDirt(soil)
					&& testSoil(requirement, Blocks.farmland, 0);
		}
		catch(Exception e)
		{
			return false;
		}
	}

	private boolean isSoilOfAnyPlant(ItemStack soil)
	{
		if(soil==null)
			return false;
		if(isDirt(soil))
			return true;
		for(Object plant : getAllPlants())
			if(isCorrectSoil(plant, soil))
				return true;
		return false;
	}

	/** @return the item to put into the cloche for a plant */
	private ItemStack getSoil(Object plant)
	{
		try
		{
			Object soil = requirementGetSoil.invoke(plantGetGrowthRequirement.invoke(plant));
			ItemStack stack = soil==null?null: (ItemStack)blockWithMetaToStack.invoke(soil);
			if(stack!=null && stack.getItem()!=null && Block.getBlockFromItem(stack.getItem())!=Blocks.farmland)
				return stack;
		}
		catch(Exception ignored)
		{
		}
		return new ItemStack(Blocks.dirt);
	}

	private static boolean isDirt(ItemStack soil)
	{
		return ClocheRecipe.isValidCombination(new ItemStack(Items.wheat_seeds), soil);
	}

	/** Shows plants the way AgriCraft does, unless the cloche knows them */
	private final class PlantLook extends ClocheRenderFunction
	{
		/** AgriCraft lets everything grow in this many steps */
		private static final int MAX_STAGE = 7;
		private Method renderPlantInCrop;
		private Method getHeight;

		@Override
		public float getScale(ItemStack seed, float growth)
		{
			Object plant = getPlant(seed);
			ClocheRecipe own = getOwnRecipe(plant);
			if(own!=null && own.renderFunction!=null)
				return own.renderFunction.getScale(seed, growth);
			//Plants of two blocks have to fit below the glass
			return isTall(plant)?.6875f: .875f;
		}
		private boolean isTall(Object plant)
		{
			try
			{
				if(getHeight==null)
					getHeight = Class.forName("com.InfinityRaider.AgriCraft.farming.cropplant.CropPlant").getMethod("getHeight", int.class);
				return ((Number)getHeight.invoke(plant, MAX_STAGE)).floatValue()>1;
			}
			catch(Exception e)
			{
				return false;
			}
		}
		@Override
		public List<Plant> getPlants(ItemStack seed, float growth)
		{
			final Object plant = getPlant(seed);
			ClocheRecipe own = getOwnRecipe(plant);
			if(own!=null && own.renderFunction!=null)
				return own.renderFunction.getPlants(seed, growth);
			try
			{
				Block block = (Block)plantGetBlock.invoke(plant);
				if(block==null || block==Blocks.air)
					return Collections.emptyList();
				if(renderPlantInCrop==null)
					renderPlantInCrop = Class.forName("com.InfinityRaider.AgriCraft.farming.cropplant.CropPlant")
							.getMethod("renderPlantInCrop", IBlockAccess.class, int.class, int.class, int.class, RenderBlocks.class);
				int stage = Math.max(0, Math.min(MAX_STAGE, Math.round(MAX_STAGE*growth)));
				return Collections.<Plant>singletonList(new DrawnPlant(block, stage)
				{
					@Override
					public void draw(RenderBlocks renderer, int x, int y, int z)
					{
						try
						{
							renderPlantInCrop.invoke(plant, renderer.blockAccess, x, y, z, renderer);
						}
						catch(Exception e)
						{
							throw new IllegalStateException(e.getCause()==null?e: e.getCause());
						}
					}
				});
			}
			catch(Exception e)
			{
				return Collections.emptyList();
			}
		}
	}

	/** One recipe for all seeds with stats, on which the outcome depends, and one for all others that have no recipe yet */
	private final class GeneticRecipe extends ClocheRecipe
	{
		private final boolean withStats;
		private List<ClocheRecipe> shown;

		private GeneticRecipe(boolean withStats)
		{
			super(new ArrayList<StackWithChance>(), new ItemStack(Items.wheat_seeds), new ItemStack(Blocks.dirt), BASE_TIME, null, new PlantLook());
			this.withStats = withStats;
		}
		@Override
		public boolean isSeed(ItemStack stack)
		{
			return hasGeneticStats(stack)==withStats && isAgriCraftSeed(stack) && (withStats || getOwnRecipe(getPlant(stack))==null);
		}
		@Override
		public boolean isSoil(ItemStack seed, ItemStack stack)
		{
			return seed==null?isSoilOfAnyPlant(stack): isCorrectSoil(getPlant(seed), stack);
		}
		/** The seeds without stats, one by one */
		@Override
		@SuppressWarnings("unchecked")
		public List<ClocheRecipe> getShownRecipes()
		{
			if(withStats)
				return Collections.emptyList();
			if(shown!=null)
				return shown;
			List<ClocheRecipe> list = new ArrayList<ClocheRecipe>();
			for(Object plant : getAllPlants())
				try
				{
					ItemStack seed = (ItemStack)plantGetSeed.invoke(plant);
					if(!isSeed(seed))
						continue;
					List<ItemStack> fruits = new ArrayList<ItemStack>();
					List<ItemStack> all = (List<ItemStack>)plantGetAllFruits.invoke(plant);
					if(all!=null)
						for(ItemStack fruit : all)
							if(fruit!=null && fruit.getItem()!=null && fruits.size()<4)
								fruits.add(fruit);
					if(fruits.isEmpty())
						continue;
					List<StackWithChance> outputs = new ArrayList<StackWithChance>();
					for(ItemStack fruit : fruits)
						outputs.add(new StackWithChance(fruit, 1f/all.size()));
					ItemStack soil = getSoil(plant);
					list.add(new ClocheRecipe(outputs, seed, soil, getTime(seed, soil), fluid, renderFunction));
				}
				catch(Exception e)
				{
					IELogger.error("An AgriCraft plant can not be shown for the garden cloche: "+e);
				}
			return shown = list;
		}
		@Override
		public int getTime(ItemStack seed, ItemStack soil)
		{
			try
			{
				float growthRate = ((Number)plantGetGrowthRate.invoke(getPlant(seed))).floatValue();
				float growthBonus = 1f+getStat(seed, statsGetGrowth)/10f;
				float probability = growthRate*growthBonus*getGlobalGrowthMultiplier()/100f;
				return probability>0?Math.max(1, (int)(BASE_TIME/probability/getSoilModifier(seed, soil))): Integer.MAX_VALUE;
			}
			catch(Exception e)
			{
				return Integer.MAX_VALUE;
			}
		}
		@Override
		@SuppressWarnings("unchecked")
		public List<ItemStack> getOutputs(ItemStack seed, ItemStack soil)
		{
			List<ItemStack> outputs = new ArrayList<ItemStack>();
			try
			{
				List<ItemStack> harvested = (List<ItemStack>)plantGetFruitsOnHarvest.invoke(getPlant(seed), getStat(seed, statsGetGain), random);
				if(harvested!=null)
					for(ItemStack stack : harvested)
						if(stack!=null && stack.getItem()!=null && stack.stackSize>0)
							outputs.add(stack.copy());
			}
			catch(Exception e)
			{
				IELogger.error("The harvest of "+seed+" failed: "+e);
			}
			return outputs;
		}
	}
}
