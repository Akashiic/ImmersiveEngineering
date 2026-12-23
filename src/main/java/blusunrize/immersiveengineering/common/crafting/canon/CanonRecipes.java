package blusunrize.immersiveengineering.common.crafting.canon;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.google.common.base.Charsets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import org.apache.logging.log4j.Level;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.crafting.AlloyRecipe;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.BlastFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.api.crafting.ClocheFertilizer;
import blusunrize.immersiveengineering.api.crafting.ClocheRecipe;
import blusunrize.immersiveengineering.api.crafting.ClocheRenderFunction;
import blusunrize.immersiveengineering.api.crafting.CokeOvenRecipe;
import blusunrize.immersiveengineering.api.crafting.CrusherRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.api.crafting.SawmillRecipe;
import blusunrize.immersiveengineering.api.crafting.StackWithChance;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.energy.ThermoelectricHandler;
import blusunrize.immersiveengineering.api.energy.WindmillBiome;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.IERecipes;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.BlockConveyor;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockStripCurtain;
import blusunrize.immersiveengineering.common.crafting.RecipeAttachment;
import blusunrize.immersiveengineering.common.crafting.RecipeColouring;
import blusunrize.immersiveengineering.common.crafting.RecipeJerrycan;
import blusunrize.immersiveengineering.common.crafting.RecipePotionBullet;
import blusunrize.immersiveengineering.common.crafting.RecipeRevolverCycle;
import blusunrize.immersiveengineering.common.crafting.RecipeSpeedloader;
import blusunrize.immersiveengineering.common.fluids.FluidPotion;
import blusunrize.immersiveengineering.common.items.ItemEarmuffs;
import blusunrize.immersiveengineering.common.items.bullets.FlareBullet;
import blusunrize.immersiveengineering.common.items.bullets.IEBullets;
import blusunrize.immersiveengineering.common.util.AttachedItems;
import blusunrize.immersiveengineering.common.util.IELogger;
import blusunrize.immersiveengineering.common.util.Utils;

/**
 * Registers the recipes of modern Immersive Engineering from its own recipe files, which are bundled by tools/parity/import_recipes.py.
 * A recipe is left out when an item, tag or fluid it needs does not exist in this game.
 */
public class CanonRecipes
{
	private static final String ROOT = "/assets/immersiveengineering/canon/";
	private static final String[] FOLDERS = {"crafting", "misc", "mineral", "smelting", "alloysmelter", "arcfurnace", "blastfurnace", "blueprint",
			"bottling", "cokeoven", "crusher", "fermenter", "generator_fuel", "metalpress", "mixer", "sawmill", "refinery", "squeezer", "thermoelectric", "windmill", "cloche", "fertilizer"};
	/** RF the squeezer and the fermenter are expected to use every tick; the canonical files only give the total */
	private static final int PRESS_ENERGY_PER_TICK = 80;
	/** The damage of its bottle */
	private static final int STRENGTH = 8201;

	private enum Outcome
	{
		LOADED,
		/** its own conditions ask for a material that no installed mod adds */
		CONDITIONS_NOT_MET,
		/** something it needs is not in this game */
		UNAVAILABLE,
		/** this version registers it in another way or has nothing that could run it */
		NOT_HANDLED
	}

	private final CanonNames names;
	private final ContainerlessCrafting containerless = new ContainerlessCrafting();
	private final List<IRecipe> crafting = new ArrayList<IRecipe>();
	/** The result of every canonical crafting recipe, with whether all recipes for it were loaded */
	private final Map<String, Boolean> craftingResults = new HashMap<String, Boolean>();
	private final List<String> unavailable = new ArrayList<String>();
	private final List<String> notHandled = new ArrayList<String>();

	private CanonRecipes(CanonNames names)
	{
		this.names = names;
	}

	/** @param replaceable crafting recipes that give way once every canonical recipe for the same result is loaded */
	public static void load(List<IRecipe> replaceable)
	{
		CanonRecipes recipes = new CanonRecipes(CanonNames.instance());
		int loaded = 0;
		for(String folder : FOLDERS)
			for(Entry<String, JsonElement> e : read("recipes/"+folder).entrySet())
				switch(recipes.add(e.getKey(), e.getValue().getAsJsonObject()))
				{
				case LOADED:
					loaded++;
					break;
				case CONDITIONS_NOT_MET:
					break;
				case UNAVAILABLE:
					recipes.unavailable.add(e.getKey());
					break;
				default:
					recipes.notHandled.add(e.getKey());
				}
		recipes.registerCrafting(replaceable);
		IELogger.info("Loaded "+loaded+" canonical recipes, "+recipes.unavailable.size()+" need content that is not in this game");
		IELogger.log(Level.DEBUG, "Canonical recipes without their content: "+recipes.unavailable);
		IELogger.log(Level.DEBUG, "Canonical recipes that are not read from the files: "+recipes.notHandled);
	}

	static JsonObject read(String file)
	{
		try(InputStream in = CanonRecipes.class.getResourceAsStream(ROOT+file+".json"))
		{
			return new JsonParser().parse(new InputStreamReader(in, Charsets.UTF_8)).getAsJsonObject();
		} catch(IOException e)
		{
			throw new RuntimeException("Could not read "+file, e);
		}
	}

	private Outcome add(String id, JsonObject json)
	{
		String type = json.get("type").getAsString();
		type = type.substring(type.indexOf(':')+1);
		if(!conditionsMet(json.get("neoforge:conditions")))
			return Outcome.CONDITIONS_NOT_MET;
		if(type.startsWith("crafting_shaped")||type.equals("shaped_fluid")||type.equals("turn_and_copy")||type.equals("revolver_assembly"))
			return addCrafting(json, shaped(json));
		if(type.equals("crafting_shapeless")||type.equals("shapeless_fluid"))
			return addCrafting(json, shapeless(json));
		if(type.equals("no_container_item"))
		{
			JsonObject base = json.getAsJsonObject("baseRecipe");
			List<IRecipe> recipes = base.has("pattern")?shaped(base): shapeless(base);
			for(IRecipe recipe : recipes)
				containerless.add(recipe);
			return addCrafting(base, recipes);
		}
		switch(type)
		{
		case "hammer_crushing":
			return addHammerCrushing(json);
		case "smelting":
			return addSmelting(json);
		case "alloy":
			return addAlloy(json);
		case "arc_furnace":
			return addArcFurnace(json);
		case "blast_furnace":
			return addBlastFurnace(json);
		case "blast_furnace_fuel":
			return addBlastFuel(json);
		case "blueprint":
			return addBlueprint(json);
		case "bottling_machine":
			return addBottling(json);
		case "coke_oven":
			return addCokeOven(json);
		case "crusher":
			return addCrusher(json);
		case "squeezer":
		case "fermenter":
			return addPress(json, type.equals("squeezer"));
		case "generator_fuel":
			return addGeneratorFuel(json);
		case "metal_press":
			return addMetalPress(json);
		case "mixer":
			return addMixer(json);
		case "sawmill":
			return addSawmill(json);
		case "refinery":
			return addRefinery(json);
		case "thermoelectric_source":
			return addThermoelectricSource(json);
		case "mineral_mix":
			return addMineral(id, json);
		case "cloche":
			return addCloche(json);
		case "fertilizer":
			return addFertilizer(json);
		case "crafting_special_flare_bullet_color":
			return addSpecial(new RecipeColouring(BulletHandler.getBulletStack(IEBullets.FLARE), FlareBullet.COLOUR, FlareBullet.DEFAULT_COLOUR));
		case "crafting_special_potion_bullet_fill":
			return addSpecial(new RecipePotionBullet());
		case "crafting_special_speedloader_load":
			return addSpecial(new RecipeSpeedloader());
		case "revolver_cycle":
			return addSpecial(new RecipeRevolverCycle());
		case "rgb":
			return addColouring(json.getAsJsonObject("target").get("item").getAsString());
		case "earmuffs":
			return addSpecial(new RecipeAttachment(AttachedItems.EARMUFFS, IEContent.itemEarmuffs));
		case "powerpack":
			return addSpecial(new RecipeAttachment(AttachedItems.POWERPACK, IEContent.itemPowerpack));
		case "crafting_special_jerrycan_refill":
			return addSpecial(new RecipeJerrycan());
		case "ie_item_repair":
			//The game does the same for all items that wear off
			return Outcome.LOADED;
		case "windmill_biome":
			return addWindmillBiome(json);
		default:
			return Outcome.NOT_HANDLED;
		}
	}

	/* CRAFTING */

	private Outcome addColouring(String target)
	{
		ItemStack stack = CanonNames.instance().item(target);
		if(stack==null)
			return Outcome.UNAVAILABLE;
		if(stack.getItem()==IEContent.itemEarmuffs)
			return addSpecial(new RecipeColouring(new ItemStack(IEContent.itemEarmuffs), ItemEarmuffs.COLOUR, ItemEarmuffs.DEFAULT_COLOUR));
		if(stack.getItem()==Item.getItemFromBlock(IEContent.blockStripCurtain))
			return addSpecial(new RecipeColouring(stack.getItem(), BlockStripCurtain.COLOUR));
		return Outcome.NOT_HANDLED;
	}
	private Outcome addSpecial(IRecipe recipe)
	{
		RecipeSorter.register("immersiveengineering:"+recipe.getClass().getSimpleName(), recipe.getClass(), RecipeSorter.Category.SHAPELESS, "after:forge:shapelessore");
		crafting.add(recipe);
		return Outcome.LOADED;
	}
	private Outcome addCrafting(JsonObject json, List<IRecipe> recipes)
	{
		String result = json.getAsJsonObject("result").toString().replaceAll("\"count\":\\d+,?", "");
		boolean loaded = !recipes.isEmpty();
		Boolean before = craftingResults.get(result);
		craftingResults.put(result, loaded&&(before==null||before));
		crafting.addAll(recipes);
		return loaded?Outcome.LOADED: Outcome.UNAVAILABLE;
	}

	private List<IRecipe> shaped(JsonObject json)
	{
		List<IRecipe> recipes = new ArrayList<IRecipe>();
		ItemStack result = result(json.get("result"));
		Map<Character, Object> key = new HashMap<Character, Object>();
		for(Entry<String, JsonElement> e : json.getAsJsonObject("key").entrySet())
		{
			Object ingredient = craftingIngredient(e.getValue());
			if(ingredient==null)
				return recipes;
			key.put(e.getKey().charAt(0), ingredient);
		}
		if(result==null)
			return recipes;
		JsonArray rows = json.getAsJsonArray("pattern");
		String[] pattern = new String[rows.size()];
		for(int i=0; i<pattern.length; i++)
			pattern[i] = rows.get(i).getAsString();
		int[] copyNBT = {};
		if(json.has("copyNBT"))
		{
			JsonArray slots = json.getAsJsonArray("copyNBT");
			copyNBT = new int[slots.size()];
			for(int i=0; i<copyNBT.length; i++)
				copyNBT[i] = slots.get(i).getAsInt();
		}
		if(json.get("type").getAsString().endsWith(":revolver_assembly"))
		{
			recipes.add(new RevolverAssemblyRecipe(result, pattern, key));
			return recipes;
		}
		recipes.add(new CanonShapedRecipe(result, pattern, key, copyNBT));
		String[] turned = json.has("quarter_turn")?CanonShapedRecipe.turnQuarter(pattern):
				json.has("eight_turn")?CanonShapedRecipe.turnEighth(pattern): pattern;
		// all canonical recipes that copy NBT do so from the centre, which stays in place
		if(!String.join("/", turned).equals(String.join("/", pattern)))
			recipes.add(new CanonShapedRecipe(result, turned, key, copyNBT));
		return recipes;
	}

	private List<IRecipe> shapeless(JsonObject json)
	{
		List<IRecipe> recipes = new ArrayList<IRecipe>();
		ItemStack result = result(json.get("result"));
		if(result==null)
			return recipes;
		ShapelessOreRecipe recipe = new ShapelessOreRecipe(result);
		for(JsonElement e : json.getAsJsonArray("ingredients"))
		{
			Object ingredient = craftingIngredient(e);
			if(ingredient==null)
				return recipes;
			recipe.getInput().add(ingredient);
		}
		recipes.add(recipe);
		return recipes;
	}

	/** Turns ore into its dust with a hammer in the crafting grid */
	private Outcome addHammerCrushing(JsonObject json)
	{
		Object input = craftingIngredient(json.get("input"));
		ItemStack result = result(json.get("result"));
		if(input==null||result==null)
			return Outcome.UNAVAILABLE;
		if(Config.getBoolean("disableHammerCrushing"))
			return Outcome.NOT_HANDLED;
		ShapelessOreRecipe recipe = new ShapelessOreRecipe(result, new ItemStack(IEContent.itemHammer, 1, OreDictionary.WILDCARD_VALUE));
		recipe.getInput().add(input);
		crafting.add(recipe);
		String ore = names.oreName(json.getAsJsonObject("input").get("tag").getAsString());
		if(ore!=null&&ore.startsWith("ore"))
			IERecipes.hammerCrushingList.add(ore.substring("ore".length()));
		return Outcome.LOADED;
	}

	/** Crafting recipes compare stacks with lists by themselves, but don't look up ore dictionary names after construction */
	private Object craftingIngredient(JsonElement json)
	{
		Object ingredient = ingredient(json);
		return ingredient instanceof String?OreDictionary.getOres((String)ingredient): ingredient;
	}

	private void registerCrafting(List<IRecipe> replaceable)
	{
		Set<String> covered = new HashSet<String>();
		for(Entry<String, Boolean> e : craftingResults.entrySet())
			if(e.getValue())
				covered.add(resultKey(result(new JsonParser().parse(e.getKey()))));
		List<IRecipe> replaced = new ArrayList<IRecipe>();
		for(IRecipe recipe : replaceable)
			if(recipe.getRecipeOutput()!=null&&covered.contains(resultKey(recipe.getRecipeOutput())))
				replaced.add(recipe);
		CraftingManager.getInstance().getRecipeList().removeAll(replaced);
		RecipeSorter.register("immersiveengineering:canonShaped", CanonShapedRecipe.class, RecipeSorter.Category.SHAPED, "after:forge:shapedore");
		RecipeSorter.register("immersiveengineering:revolverAssembly", RevolverAssemblyRecipe.class, RecipeSorter.Category.SHAPED, "after:forge:shapedore");
		for(IRecipe recipe : crafting)
			GameRegistry.addRecipe(recipe);
		FMLCommonHandler.instance().bus().register(containerless);
	}

	private static String resultKey(ItemStack stack)
	{
		return ApiUtils.nameFromStack(stack)+":"+stack.getItemDamage();
	}

	private Outcome addSmelting(JsonObject json)
	{
		Object input = ingredient(json.get("ingredient"));
		ItemStack result = result(json.get("result"));
		if(input==null||result==null)
			return Outcome.UNAVAILABLE;
		for(ItemStack stack : IngredientStack.from(input).getSizedStackList())
		{
			Iterator<?> it = FurnaceRecipes.smelting().getSmeltingList().keySet().iterator();
			while(it.hasNext())
			{
				ItemStack other = (ItemStack)it.next();
				if(other.getItem()==stack.getItem()&&other.getItemDamage()==stack.getItemDamage())
					it.remove();
			}
			FurnaceRecipes.smelting().func_151394_a(stack, result, json.get("experience").getAsFloat());
		}
		return Outcome.LOADED;
	}

	/* MACHINES */

	private Outcome addThermoelectricSource(JsonObject json)
	{
		String source;
		if(json.has("blockTag"))
			source = names.oreName(json.get("blockTag").getAsString());
		else
		{
			ItemStack block = names.item(json.get("singleBlock").getAsString());
			source = block==null?null: ApiUtils.nameFromStack(block)+"::"+block.getItemDamage();
		}
		if(source==null)
			return Outcome.UNAVAILABLE;
		ThermoelectricHandler.registerSourceInKelvin(source, json.get("tempKelvin").getAsInt());
		return Outcome.LOADED;
	}

	private Outcome addFertilizer(JsonObject json)
	{
		Object input = ingredient(json.get("input"));
		if(input==null)
			return Outcome.UNAVAILABLE;
		ClocheFertilizer.addRecipe(input, json.get("growthModifier").getAsFloat());
		return Outcome.LOADED;
	}

	private Outcome addMineral(String id, JsonObject json)
	{
		List<StackWithChance> ores = withChances(json.getAsJsonArray("ores"));
		if(ores.isEmpty())
			return Outcome.UNAVAILABLE;
		List<Set<String>> predicates = new ArrayList<Set<String>>();
		for(JsonElement predicate : json.getAsJsonArray("biome_predicates"))
		{
			Set<String> tags = new HashSet<String>();
			for(JsonElement tag : predicate.getAsJsonArray())
				tags.add(tag.getAsString());
			predicates.add(tags);
		}
		ItemStack background = json.has("sample_background")?names.item(json.get("sample_background").getAsString()): null;
		MineralMix.register(new MineralMix("immersiveengineering:"+id, ores, withChances(json.getAsJsonArray("spoils")), json.get("weight").getAsInt(),
				json.get("fail_chance").getAsFloat(), biome -> predicates.stream().allMatch(tags -> tags.stream().anyMatch(tag -> CanonBiomes.isIn(biome, tag))),
				background==null?new ItemStack(Blocks.stone): background));
		return Outcome.LOADED;
	}
	/** Without what is not in this game */
	private List<StackWithChance> withChances(JsonArray json)
	{
		List<StackWithChance> stacks = new ArrayList<StackWithChance>();
		for(JsonElement e : json)
		{
			JsonObject entry = e.getAsJsonObject();
			ItemStack stack = conditionsMet(entry.get("conditions"))?result(entry.get("output")): null;
			if(stack!=null)
				stacks.add(new StackWithChance(stack, entry.get("chance").getAsFloat()));
		}
		return stacks;
	}

	private Outcome addCloche(JsonObject json)
	{
		Object seed = ingredient(json.get("input"));
		Object soil = ingredient(json.get("soil"));
		Fluid fluid = json.has("fluid")?CanonNames.fluid(json.getAsJsonObject("fluid").get("fluid").getAsString()): null;
		if(seed==null||soil==null||json.has("fluid")&&fluid==null)
			return Outcome.UNAVAILABLE;
		List<StackWithChance> outputs = new ArrayList<StackWithChance>();
		for(JsonElement e : json.getAsJsonArray("results"))
		{
			JsonObject output = e.getAsJsonObject();
			ItemStack stack = result(output.has("output")?output.get("output"): output);
			if(stack==null)
				return Outcome.UNAVAILABLE;
			outputs.add(new StackWithChance(stack, output.has("chance")?output.get("chance").getAsFloat(): 1));
		}
		ClocheRecipe.addRecipe(new ClocheRecipe(outputs, seed, soil, json.get("time").getAsInt(), fluid,
				renderFunction(json.getAsJsonObject("render"))));
		return Outcome.LOADED;
	}
	/** Crops whose block is not the one of an item */
	private static Block cropBlock(String name)
	{
		switch(name.substring(name.indexOf(':')+1))
		{
		case "wheat":
			return Blocks.wheat;
		case "carrots":
			return Blocks.carrots;
		case "potatoes":
			return Blocks.potatoes;
		case "nether_wart":
			return Blocks.nether_wart;
		case "sugar_cane":
			return Blocks.reeds;
		case "melon":
			return Blocks.melon_block;
		case "melon_stem":
			return Blocks.melon_stem;
		case "pumpkin_stem":
			return Blocks.pumpkin_stem;
		case "hemp":
			return IEContent.blockCrop;
		default:
			return GameRegistry.findBlock("etfuturum", name.substring(name.indexOf(':')+1));
		}
	}
	/** @return null if the plant can not be shown */
	private ClocheRenderFunction renderFunction(JsonObject json)
	{
		String type = json.get("type").getAsString();
		type = type.substring(type.indexOf(':')+1);
		if(type.equals("chorus"))
		{
			Block plant = GameRegistry.findBlock("etfuturum", "chorus_plant"), flower = GameRegistry.findBlock("etfuturum", "chorus_flower");
			return plant==null||flower==null?null: new ClocheRenderFunction.Chorus(plant, flower);
		}
		String name = json.get(type.equals("stem")?"crop": "block").getAsString();
		ItemStack item = names.item(name);
		Block block = cropBlock(name);
		int meta = 0;
		if(block==null&&item!=null)
		{
			block = Block.getBlockFromItem(item.getItem());
			meta = item.getItem().getMetadata(item.getItemDamage());
		}
		if(block==null||block==Blocks.air)
			return null;
		switch(type)
		{
		case "crop":
			return new ClocheRenderFunction.Crop(block);
		case "doublecrop":
			//The upper half of hemp comes after its ages
			return new ClocheRenderFunction.DoubleCrop(block, 4, json.get("doublingAge").getAsInt(), 5);
		case "stacking":
			return new ClocheRenderFunction.Stacking(block, meta);
		case "stem":
			return new ClocheRenderFunction.Stem(block, cropBlock(json.get("stem").getAsString()));
		case "doubleflower":
			return new ClocheRenderFunction.DoubleFlower(block, meta);
		default:
			return new ClocheRenderFunction.Generic(block, meta);
		}
	}

	private Outcome addWindmillBiome(JsonObject json)
	{
		if(!json.has("biomeTag") || !json.get("biomeTag").getAsString().equals("minecraft:is_ocean"))
			return Outcome.UNAVAILABLE;
		WindmillBiome.register(BiomeDictionary.Type.OCEAN, json.get("modifier").getAsFloat());
		return Outcome.LOADED;
	}

	private Outcome addAlloy(JsonObject json)
	{
		IngredientStack first = sized(json.get("input0"));
		IngredientStack second = sized(json.get("input1"));
		ItemStack result = result(json.get("result"));
		if(first==null||second==null||result==null)
			return Outcome.UNAVAILABLE;
		AlloyRecipe.addRecipe(result, first, second, json.has("time")?json.get("time").getAsInt(): 200);
		return Outcome.LOADED;
	}

	private Outcome addArcFurnace(JsonObject json)
	{
		JsonArray results = json.getAsJsonArray("results");
		Object input = ingredient(json.get("input"));
		ItemStack result = result(results.get(0));
		ItemStack slag = json.has("slag")?result(json.get("slag")): null;
		if(input==null||result==null||json.has("slag")&&slag==null)
			return Outcome.UNAVAILABLE;
		JsonArray additives = json.getAsJsonArray("additives");
		Object[] added = new Object[additives.size()];
		for(int i=0; i<added.length; i++)
			if((added[i] = ingredient(additives.get(i)))==null)
				return Outcome.UNAVAILABLE;
		int time = json.get("time").getAsInt();
		ArcFurnaceRecipe recipe = ArcFurnaceRecipe.addRecipe(result, input, slag, time, json.get("energy").getAsInt()/time, added);
		if(json.has("secondaries"))
			for(JsonElement e : json.getAsJsonArray("secondaries"))
			{
				JsonObject secondary = e.getAsJsonObject();
				ItemStack stack = result(secondary.get("output"));
				if(stack!=null&&conditionsMet(secondary.get("conditions")))
					recipe.addSecondaryOutput(stack, secondary.get("chance").getAsFloat());
			}
		return Outcome.LOADED;
	}

	private Outcome addBlastFurnace(JsonObject json)
	{
		Object input = ingredient(json.get("input"));
		ItemStack result = result(json.get("result"));
		ItemStack slag = result(json.get("slag"));
		if(input==null||result==null||slag==null)
			return Outcome.UNAVAILABLE;
		BlastFurnaceRecipe.addRecipe(result, input, json.get("time").getAsInt(), slag);
		return Outcome.LOADED;
	}

	private Outcome addBlastFuel(JsonObject json)
	{
		Object input = ingredient(json.get("input"));
		if(input==null)
			return Outcome.UNAVAILABLE;
		BlastFurnaceRecipe.addBlastFuel(input, json.get("time").getAsInt());
		return Outcome.LOADED;
	}

	private Outcome addBlueprint(JsonObject json)
	{
		ItemStack result = result(json.get("result"));
		if(result==null)
			return Outcome.UNAVAILABLE;
		JsonArray inputs = json.getAsJsonArray("inputs");
		Object[] ingredients = new Object[inputs.size()];
		for(int i=0; i<ingredients.length; i++)
			if((ingredients[i] = ingredient(inputs.get(i)))==null)
				return Outcome.UNAVAILABLE;
		BlueprintCraftingRecipe.addRecipe(json.get("category").getAsString(), result, ingredients);
		return Outcome.LOADED;
	}

	private Outcome addBottling(JsonObject json)
	{
		FluidStack fluid = fluid(json.get("fluid"));
		if(fluid==null)
			return Outcome.UNAVAILABLE;
		List<Object> inputs = new ArrayList<Object>();
		if(json.has("inputs"))
			for(JsonElement input : json.getAsJsonArray("inputs"))
				inputs.add(ingredient(input));
		else
			inputs.add(ingredient(json.get("input")));
		List<ItemStack> results = new ArrayList<ItemStack>();
		for(JsonElement result : json.getAsJsonArray("results"))
			results.add(result(result));
		if(inputs.contains(null)||results.contains(null))
			return Outcome.UNAVAILABLE;
		BottlingMachineRecipe.addRecipe(results, inputs, fluid);
		return Outcome.LOADED;
	}

	private Outcome addCokeOven(JsonObject json)
	{
		Object input = ingredient(json.get("input"));
		ItemStack result = result(json.get("result"));
		if(input==null||result==null)
			return Outcome.UNAVAILABLE;
		CokeOvenRecipe.addRecipe(result, input, json.get("time").getAsInt(), json.get("creosote").getAsInt());
		return Outcome.LOADED;
	}

	private Outcome addCrusher(JsonObject json)
	{
		Object input = ingredient(json.get("input"));
		ItemStack result = result(json.get("result"));
		if(input==null||result==null)
			return Outcome.UNAVAILABLE;
		CrusherRecipe recipe = CrusherRecipe.addRecipe(result, input, json.get("energy").getAsInt());
		if(json.has("secondaries"))
			for(JsonElement e : json.getAsJsonArray("secondaries"))
			{
				JsonObject secondary = e.getAsJsonObject();
				ItemStack stack = result(secondary.get("output"));
				if(stack!=null&&conditionsMet(secondary.get("conditions")))
					recipe.addToSecondaryOutput(stack, secondary.get("chance").getAsFloat());
			}
		return Outcome.LOADED;
	}

	private Outcome addPress(JsonObject json, boolean squeezer)
	{
		Object input = ingredient(json.get("input"));
		FluidStack fluid = json.has("fluid")?fluid(json.get("fluid")): null;
		ItemStack result = json.has("result")?result(json.get("result")): null;
		if(input==null||json.has("fluid")&&fluid==null||json.has("result")&&result==null)
			return Outcome.UNAVAILABLE;
		int time = json.get("energy").getAsInt()/PRESS_ENERGY_PER_TICK;
		if(squeezer)
			DieselHandler.addSqueezerRecipe(input, time, fluid, result);
		else
			DieselHandler.addFermenterRecipe(input, time, fluid, result);
		return Outcome.LOADED;
	}

	private Outcome addGeneratorFuel(JsonObject json)
	{
		Fluid fluid = CanonNames.fluid(json.get("fluidTag").getAsString());
		if(fluid==null)
			return Outcome.UNAVAILABLE;
		DieselHandler.registerFuel(fluid, json.get("burnTime").getAsInt());
		return Outcome.LOADED;
	}

	private Outcome addMetalPress(JsonObject json)
	{
		Object input = ingredient(json.get("input"));
		ItemStack mold = names.item(json.get("mold").getAsString());
		ItemStack result = result(json.get("result"));
		if(input==null||mold==null||result==null)
			return Outcome.UNAVAILABLE;
		MetalPressRecipe.addRecipe(result, input, mold, json.get("energy").getAsInt());
		return Outcome.LOADED;
	}

	private Outcome addMixer(JsonObject json)
	{
		FluidStack input = fluid(json.get("fluid"));
		FluidStack result = fluid(json.get("result"));
		if(input==null||result==null)
			return Outcome.UNAVAILABLE;
		JsonArray inputs = json.getAsJsonArray("inputs");
		IngredientStack[] items = new IngredientStack[inputs.size()];
		for(int i=0; i<items.length; i++)
			if((items[i] = sized(inputs.get(i)))==null)
				return Outcome.UNAVAILABLE;
		MixerRecipe.recipeList.add(new MixerRecipe(result, input, items, json.get("energy").getAsInt()));
		return Outcome.LOADED;
	}

	private Outcome addSawmill(JsonObject json)
	{
		Object input = ingredient(json.get("input"));
		ItemStack result = result(json.get("result"));
		List<ItemStack> stripping = results(json.getAsJsonArray("strippingSecondaries"));
		List<ItemStack> secondary = results(json.getAsJsonArray("secondaryOutputs"));
		if(input==null||result==null||stripping.contains(null)||secondary.contains(null))
			return Outcome.UNAVAILABLE;
		//Without stripped logs the bark comes off all the same
		SawmillRecipe.addRecipe(result, json.has("stripped")?result(json.get("stripped")): null, input, json.get("energy").getAsInt(), stripping, secondary);
		return Outcome.LOADED;
	}
	private List<ItemStack> results(JsonArray json)
	{
		List<ItemStack> results = new ArrayList<ItemStack>();
		for(JsonElement result : json)
			results.add(result(result));
		return results;
	}

	private Outcome addRefinery(JsonObject json)
	{
		FluidStack first = fluid(json.get("input0"));
		FluidStack second = json.has("input1")?fluid(json.get("input1")): null;
		FluidStack result = fluid(json.get("result"));
		Object catalyst = json.has("catalyst")?ingredient(json.get("catalyst")): null;
		if(first==null||json.has("input1")&&second==null||json.has("catalyst")&&catalyst==null||result==null)
			return Outcome.UNAVAILABLE;
		DieselHandler.addRefineryRecipe(first, second, result, catalyst, json.get("energy").getAsInt());
		return Outcome.LOADED;
	}

	/* ELEMENTS */

	private boolean conditionsMet(JsonElement conditions)
	{
		if(conditions!=null)
			for(JsonElement e : conditions.getAsJsonArray())
				// the canonical files only ever ask for a tag to have something in it
				if(names.tag(e.getAsJsonObject().getAsJsonObject("value").get("tag").getAsString()).isEmpty())
					return false;
		return true;
	}

	private IngredientStack sized(JsonElement json)
	{
		Object ingredient = ingredient(json);
		return ingredient==null?null: IngredientStack.from(ingredient).copyWithSize(ApiUtils.getInputSize(ingredient));
	}

	/** @return an ItemStack, a list of them or an ore dictionary name, sized to what the recipe takes; null if nothing fits the ingredient */
	private Object ingredient(JsonElement json)
	{
		if(json.isJsonObject()&&json.getAsJsonObject().has("tag")&&!json.getAsJsonObject().has("type"))
		{
			String ore = names.oreName(json.getAsJsonObject().get("tag").getAsString());
			if(ore!=null)
				return ore;
		}
		ArrayList<ItemStack> stacks = ingredientStacks(json);
		return stacks.isEmpty()?null: stacks.size()==1?stacks.get(0): stacks;
	}

	private ArrayList<ItemStack> ingredientStacks(JsonElement json)
	{
		ArrayList<ItemStack> stacks = new ArrayList<ItemStack>();
		if(json.isJsonArray())
		{
			for(JsonElement option : json.getAsJsonArray())
				stacks.addAll(ingredientStacks(option));
			return stacks;
		}
		JsonObject object = json.getAsJsonObject();
		if(object.has("basePredicate"))
		{
			for(ItemStack stack : ingredientStacks(object.get("basePredicate")))
				stacks.add(Utils.copyStackWithAmount(stack, object.get("count").getAsInt()));
			return stacks;
		}
		String type = object.has("type")?object.get("type").getAsString(): "";
		if(type.equals("immersiveengineering:fluid_stack"))
		{
			FluidStack fluid = fluid(object);
			if(fluid!=null)
				stacks.addAll(Utils.getContainersFilledWith(fluid));
		}
		else if(type.equals("neoforge:intersection"))
		{
			// only used for red glass, and the narrower tag comes last
			JsonArray children = object.getAsJsonArray("children");
			stacks.addAll(ingredientStacks(children.get(children.size()-1)));
		}
		else if(object.has("item"))
		{
			String name = object.get("item").getAsString();
			ItemStack stack = names.item(name);
			if(stack==null)
				stack = names.standIn(name);
			if(stack!=null)
				stacks.add(stack);
		}
		else if(object.has("tag"))
		{
			String name = object.get("tag").getAsString();
			stacks.addAll(names.tag(name));
			ItemStack standIn = stacks.isEmpty()?names.standIn(name): null;
			if(standIn!=null)
				stacks.add(standIn);
		}
		return stacks;
	}

	private ItemStack result(JsonElement json)
	{
		JsonObject object = json.getAsJsonObject();
		if(object.has("basePredicate"))
			return Utils.copyStackWithAmount(result(object.get("basePredicate")), object.get("count").getAsInt());
		ItemStack stack = object.has("tag")?names.preferred(object.get("tag").getAsString()):
				names.item(object.get(object.has("id")?"id": "item").getAsString());
		if(stack==null)
			return null;
		if(stack.getItemDamage()==OreDictionary.WILDCARD_VALUE)
			stack.setItemDamage(0);
		stack.stackSize = object.has("count")?object.get("count").getAsInt(): 1;
		if(object.has("components")&&!applyComponents(stack, object.getAsJsonObject("components"), names))
			return null;
		return stack;
	}

	private static boolean applyComponents(ItemStack stack, JsonObject components, CanonNames names)
	{
		if(components.has("immersiveengineering:blueprint")&&stack.getItem()==IEContent.itemBlueprint)
		{
			String category = components.get("immersiveengineering:blueprint").getAsString();
			if(!BlueprintCraftingRecipe.blueprintCategories.contains(category))
				return false;
			stack.setItemDamage(BlueprintCraftingRecipe.blueprintCategories.indexOf(category));
			return true;
		}
		if(components.has("immersiveengineering:flare")&&BulletHandler.getBullet(stack) instanceof FlareBullet)
		{
			JsonObject colour = components.getAsJsonObject("immersiveengineering:flare");
			int rgb = 0;
			for(String channel : new String[]{"r", "g", "b"})
				rgb = rgb<<8|Math.round(colour.get(channel).getAsFloat()*255);
			FlareBullet.setFlareColour(stack, rgb);
			return true;
		}
		if(components.has("immersiveengineering:default_cover"))
		{
			ItemStack cover = names.item(components.get("immersiveengineering:default_cover").getAsString());
			BlockConveyor.setCover(stack, cover);
			return cover!=null;
		}
		return false;
	}

	private static FluidStack fluid(JsonElement json)
	{
		JsonObject object = json.getAsJsonObject();
		if(object.has("components"))
		{
			//Only one recipe asks for a potion
			String potion = object.getAsJsonObject("components").getAsJsonObject("minecraft:potion_contents").get("potion").getAsString();
			return potion.equals("minecraft:strength")?FluidPotion.getStack(STRENGTH, object.get("amount").getAsInt()): null;
		}
		Fluid fluid = CanonNames.fluid(object.get(object.has("tag")?"tag": "id").getAsString());
		return fluid==null?null: new FluidStack(fluid, object.get("amount").getAsInt());
	}
}
