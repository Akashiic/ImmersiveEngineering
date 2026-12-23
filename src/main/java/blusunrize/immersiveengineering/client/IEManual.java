package blusunrize.immersiveengineering.client;

import java.util.HashSet;
import java.util.Set;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.ManualHelper;
import blusunrize.immersiveengineering.api.MultiblockHandler;
import blusunrize.immersiveengineering.api.MultiblockHandler.IMultiblock;
import blusunrize.immersiveengineering.api.crafting.StackWithChance;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.energy.ThermoelectricHandler;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry.ShaderRegistryEntry;
import blusunrize.immersiveengineering.client.manual.IEManualInstance;
import blusunrize.immersiveengineering.client.manual.ManualElementBlueprint;
import blusunrize.immersiveengineering.client.manual.ManualElementBottling;
import blusunrize.immersiveengineering.client.manual.ManualElementMixer;
import blusunrize.immersiveengineering.client.manual.ManualElementMultiblock;
import blusunrize.immersiveengineering.client.manual.ShaderManualElement;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.lib.manual.ManualElementItem;
import blusunrize.lib.manual.ManualElementTable;
import blusunrize.lib.manual.ManualEntry;
import blusunrize.lib.manual.ManualEntry.EntryData;
import blusunrize.lib.manual.ManualEntry.ManualEntryBuilder;
import blusunrize.lib.manual.ManualEntry.SpecialElementData;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualRecipeRef;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.Tree.InnerNode;
import com.google.common.base.Charsets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import cpw.mods.fml.common.registry.GameData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;

/** Fills the Engineer's Manual with what is not simply in its files */
public class IEManual
{
	private static final String DOMAIN = "immersiveengineering:";
	/** The canonical version that this one follows */
	private static final String CURRENT_VERSION = "1.21.1-12.4.3-pre";

	public static void init()
	{
		IEManualInstance manual = new IEManualInstance();
		ManualHelper.ieManualInstance = manual;
		ManualHelper.DYNAMIC_TABLES.put("squeezer", () -> table(DieselHandler.getPlantoilValuesSorted(true), "mB", name -> name));
		ManualHelper.DYNAMIC_TABLES.put("fermenter", () -> table(DieselHandler.getEthanolValuesSorted(true), "mB", name -> name));
		ManualHelper.DYNAMIC_TABLES.put("thermoelectric", () -> table(ThermoelectricHandler.getThermalValuesSorted(true), "K", IEManual::getSourceName));
		ManualHelper.DYNAMIC_TABLES.put("generatorfuel", () -> table(DieselHandler.getFuelValuesSorted(true), "ticks", IEManual::getFluidName));

		manual.registerSpecialElement("blueprint", json -> new ManualElementBlueprint(manual, readRecipes(manual, json)));
		manual.registerSpecialElement("bottling", json -> new ManualElementBottling(manual, readRecipes(manual, json)));
		manual.registerSpecialElement("mixer", json -> new ManualElementMixer(manual, readFluids(json)));
		manual.registerSpecialElement("multiblock", json -> new ManualElementMultiblock(manual, findMultiblock(ManualUtils.getLocationForManual(json.get("name").getAsString(), manual))));
		manual.registerSpecialElement("dynamic_table", json -> new ManualElementTable(manual, ManualHelper.DYNAMIC_TABLES.get(json.get("table").getAsString()).get(), false));

		addEntries(manual);
	}

	private static ManualRecipeRef[] readRecipes(ManualInstance manual, JsonObject json)
	{
		List<ManualRecipeRef> refs = new ArrayList<ManualRecipeRef>();
		if(json.has("recipes"))
			for(JsonElement recipe : json.getAsJsonArray("recipes"))
				refs.add(ManualUtils.getRecipeObjFromJson(manual, recipe));
		else
			refs.add(ManualUtils.getRecipeObjFromJson(manual, json.get("recipe")));
		return refs.toArray(new ManualRecipeRef[0]);
	}
	private static List<Fluid> readFluids(JsonObject json)
	{
		List<Fluid> fluids = new ArrayList<Fluid>();
		if(json.has("recipes"))
			for(JsonElement recipe : json.getAsJsonArray("recipes"))
				fluids.add(CanonNames.fluid(recipe.getAsJsonObject().get("fluid").getAsString()));
		else
			fluids.add(CanonNames.fluid(json.getAsJsonObject("recipe").get("fluid").getAsString()));
		return fluids;
	}
	private static IMultiblock findMultiblock(String name)
	{
		for(IMultiblock multiblock : MultiblockHandler.getMultiblocks())
			if(multiblock.getManualName().equals(name))
				return multiblock;
		throw new IllegalArgumentException("Multiblock "+name+" does not exist");
	}

	/* TABLES */

	/** @param getName turns a key into what the player reads, or null to leave it out */
	private static String[][] table(Map<String, Integer> values, String unit, UnaryOperator<String> getName)
	{
		List<Entry<String, Integer>> sorted = new ArrayList<Entry<String, Integer>>(values.entrySet());
		sorted.sort(Entry.comparingByValue());
		List<String[]> rows = new ArrayList<String[]>();
		//Variants of a block can look the same to the player
		Set<String> known = new HashSet<String>();
		for(Entry<String, Integer> entry : sorted)
		{
			String name = getName.apply(entry.getKey());
			if(name!=null&&known.add(name+entry.getValue()))
				rows.add(new String[]{name, entry.getValue()+" "+unit});
		}
		return rows.toArray(new String[0][]);
	}
	/** @param source a name in the ore dictionary, or an item and its damage joined by :: */
	private static String getSourceName(String source)
	{
		if(ApiUtils.isExistingOreName(source))
			return OreDictionary.getOres(source).get(0).getDisplayName();
		String[] parts = source.split("::");
		Item item = GameData.getItemRegistry().getObject(parts[0]);
		return item==null?null: new ItemStack(item, 1, parts.length>1?Integer.parseInt(parts[1]): 0).getDisplayName();
	}
	private static String getFluidName(String name)
	{
		Fluid fluid = FluidRegistry.getFluid(name);
		return fluid==null?null: fluid.getLocalizedName(new FluidStack(fluid, FluidRegistry.isFluidRegistered(fluid)?1000: 0));
	}

	/* ENTRIES */

	private static void addEntries(IEManualInstance manual)
	{
		InnerNode<String, ManualEntry> resources = manual.getRoot().getOrCreateSubnode(DOMAIN+ManualHelper.CAT_RESOURCES, () -> 0);
		InnerNode<String, ManualEntry> tools = manual.getRoot().getOrCreateSubnode(DOMAIN+ManualHelper.CAT_TOOLS, () -> 50);

		ManualEntryBuilder minerals = new ManualEntryBuilder(manual);
		minerals.readFromFile(DOMAIN+"mineral_deposits");
		minerals.appendText(() -> describeMinerals(manual));
		manual.addEntry(resources, minerals.create(), manual.atOffsetFrom(resources, "ores", .5));

		ManualEntryBuilder shaders = new ManualEntryBuilder(manual);
		StringBuilder anchors = new StringBuilder();
		for(ShaderRegistryEntry shader : ShaderRegistry.shaderRegistry.values())
		{
			String anchor = shader.getName().getResourcePath();
			anchors.append(anchors.length()>0?"<np>": "").append("<&").append(anchor).append(">");
			shaders.addSpecialElement(new SpecialElementData(anchor, 0, new ShaderManualElement(manual, shader)));
		}
		shaders.setContent("Shader list", "", anchors.toString());
		shaders.setLocation(DOMAIN+"shader_list");
		ManualEntry shaderList = shaders.create();
		manual.addEntry(tools, shaderList);
		manual.hideEntry(shaderList.getLocation());

		addChangelog(manual);
	}

	private static EntryData describeMinerals(ManualInstance manual)
	{
		StringBuilder text = new StringBuilder();
		List<SpecialElementData> pictures = new ArrayList<SpecialElementData>();
		List<MineralMix> minerals = new ArrayList<MineralMix>(MineralMix.getAll());
		minerals.sort(Comparator.comparing(mineral -> MineralMix.getLocalizedName(mineral.id), String::compareToIgnoreCase));
		for(MineralMix mineral : minerals)
		{
			String biomes = mineral.biomeTags.stream()
					.map(tags -> tags.stream().map(IEManual::getBiomeTagName).reduce((a, b) -> I18n.format("ie.manual.entry.minerals.biomes_or", a, b)).orElse(""))
					.reduce((a, b) -> I18n.format("ie.manual.entry.minerals.biomes_and", a, b)).orElse("");
			List<ItemStack> stacks = new ArrayList<ItemStack>();
			String description = I18n.format("ie.manual.entry.minerals_desc",
					I18n.format("ie.manual.entry.minerals.biomes", MineralMix.getLocalizedName(mineral.id), biomes),
					listOutputs(mineral.outputs, stacks), listOutputs(mineral.spoils, stacks)).replace("\\n", "\n");
			pictures.add(new SpecialElementData(mineral.id, 0, new ManualElementItem(manual, stacks)));
			text.append(text.length()>0?"<np>": "").append("<&").append(mineral.id).append(">").append(description);
		}
		return new EntryData("", "", text.toString(), pictures);
	}
	private static String getBiomeTagName(String tag)
	{
		String key = "tag.biome."+tag.replace(':', '.').replace('/', '.');
		return StatCollector.canTranslate(key)?I18n.format(key): tag.substring(tag.indexOf(':')+1);
	}
	private static String listOutputs(List<StackWithChance> outputs, List<ItemStack> stacks)
	{
		List<StackWithChance> sorted = new ArrayList<StackWithChance>(outputs);
		sorted.sort(Comparator.comparingDouble(output -> -output.chance));
		StringBuilder text = new StringBuilder();
		for(StackWithChance output : sorted)
		{
			String percentage = String.format(Locale.ENGLISH, "%05.2f", output.chance*100);
			text.append("\n").append(percentage.startsWith("0")?"\u00a0"+percentage.substring(1): percentage).append("% ").append(output.stack.getDisplayName());
			stacks.add(output.stack);
		}
		return text.toString();
	}

	private static void addChangelog(ManualInstance manual)
	{
		InnerNode<String, ManualEntry> updates = manual.getRoot().getOrCreateSubnode(DOMAIN+ManualHelper.CAT_UPDATE, () -> -2);
		JsonObject versions;
		try(Reader in = new InputStreamReader(Minecraft.getMinecraft().getResourceManager().getResource(
				new ResourceLocation("immersiveengineering", "changelog.json")).getInputStream(), Charsets.UTF_8))
		{
			versions = new JsonParser().parse(in).getAsJsonObject();
		} catch(IOException x)
		{
			throw new RuntimeException(x);
		}
		//The newest one comes first
		for(Entry<String, JsonElement> version : versions.entrySet())
		{
			String changes = version.getValue().getAsString().replace("\t", "  ");
			ManualEntryBuilder builder = new ManualEntryBuilder(manual);
			builder.setContent(() -> version.getKey()+(version.getKey().equals(CURRENT_VERSION)?I18n.format("ie.manual.currentVersion"): ""), () -> "", () -> changes);
			builder.setLocation(DOMAIN+"changelog_"+version.getKey());
			manual.addEntry(updates, builder.create());
		}
	}
}
