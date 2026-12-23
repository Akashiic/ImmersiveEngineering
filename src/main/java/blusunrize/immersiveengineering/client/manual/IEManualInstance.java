package blusunrize.immersiveengineering.client.manual;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.ManualHelper;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.crafting.canon.CanonRecipes;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.network.MessageShaderManual;
import blusunrize.immersiveengineering.common.util.network.MessageShaderManual.MessageType;
import blusunrize.immersiveengineering.common.world.OreVein;
import blusunrize.immersiveengineering.common.villagers.IEProfession;
import blusunrize.lib.manual.ManualEntry;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualRecipeRef;
import blusunrize.lib.manual.Tree.AbstractNode;
import com.google.common.base.Preconditions;
import com.google.common.primitives.Ints;
import com.google.gson.JsonObject;
import cpw.mods.fml.common.registry.GameData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.stats.Achievement;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The Engineer's Manual */
public class IEManualInstance extends ManualInstance
{
	private static final String DOMAIN = "immersiveengineering";
	private static final String SHADER_ENTRY = DOMAIN+":shader_list";
	private static final Pattern PLACEHOLDER = Pattern.compile("<(config|dim|keybind);([^>]*)>");
	private static final String VILLAGER = "minecraft:villager";

	private final Set<String> hiddenEntries = new HashSet<String>();

	public IEManualInstance()
	{
		super(new ResourceLocation(DOMAIN, "textures/gui/manual.png"), createFont(), 120, 148, DOMAIN+":manual");
		ManualHelper.addConfigGetter(IEManualInstance::getConfigValue);
	}
	private static FontRenderer createFont()
	{
		Minecraft mc = Minecraft.getMinecraft();
		FontRenderer font = new FontRenderer(mc.gameSettings, new ResourceLocation("textures/font/ascii.png"), mc.renderEngine, true);
		//Only the constructor sets it for good
		font.setUnicodeFlag(true);
		((IReloadableResourceManager)mc.getResourceManager()).registerReloadListener(font);
		return font;
	}

	/** Canonical keys differ from ours only in how their parts are joined */
	private static Object getConfigValue(String key)
	{
		if(key.equals("wires.wireTransferRate"))
			return Ints.asList(Config.getIntArray("cableTransferRate")).subList(0, 3);
		String[] parts = key.split("\\.");
		if(parts[0].equals("ores"))
			for(OreVein vein : OreVein.values())
				if(parts.length==3&&vein.name().toLowerCase(Locale.ENGLISH).equals(parts[1]))
					return parts[2].equals("min_y")?vein.getMinY(): parts[2].equals("max_y")?vein.getMaxY(): null;
		String ours = key.substring(key.indexOf('.')+1).replace('.', '_');
		if(Config.config_intArray.containsKey(ours))
			return Ints.asList(Config.getIntArray(ours));
		if(Config.config_int.containsKey(ours))
			return Config.getInt(ours);
		if(Config.config_boolean.containsKey(ours))
			return Config.getBoolean(ours);
		return Config.config_double.get(ours);
	}

	/* What the files name */

	@Override
	public ItemStack getItem(String name)
	{
		ItemStack stack = CanonNames.instance().item(name);
		//Other mods have their items under the names that they use themselves
		if(stack==null)
		{
			Item item = GameData.getItemRegistry().getObject(name);
			return item==null?null: new ItemStack(item);
		}
		if(stack.getItemDamage()==OreDictionary.WILDCARD_VALUE)
			stack.setItemDamage(0);
		return stack;
	}
	@Override
	public ItemStack readItemStack(JsonObject json)
	{
		return CanonRecipes.readStack(json);
	}
	@Override
	public List<ItemStack> readIngredient(JsonObject json)
	{
		return CanonRecipes.readIngredient(json);
	}
	@Override
	@SuppressWarnings("unchecked")
	public List<IRecipe> getCraftingRecipes(ManualRecipeRef recipe)
	{
		ItemStack result;
		if(recipe.isRecipeName())
		{
			List<IRecipe> named = CanonRecipes.getRecipes(recipe.getRecipeName(), IRecipe.class);
			//Recipes of other mods have no names here, so the item of the same name has to do
			result = named.isEmpty()?getItem(recipe.getRecipeName().toString()): null;
			if(result==null)
				return named;
		}
		else
			result = recipe.getResult();
		List<IRecipe> found = new ArrayList<IRecipe>();
		for(IRecipe candidate : (List<IRecipe>)CraftingManager.getInstance().getRecipeList())
			if(candidate.getRecipeOutput()!=null&&OreDictionary.itemMatches(result, candidate.getRecipeOutput(), true))
				found.add(candidate);
		return found;
	}
	@Override
	public EntityLivingBase createEntity(String id, JsonObject data)
	{
		if(!id.equals(VILLAGER))
			throw new IllegalArgumentException("Entries can only show villagers, not "+id);
		EntityVillager villager = new EntityVillager(Minecraft.getMinecraft().theWorld);
		if(data.has("VillagerData"))
		{
			String name = data.getAsJsonObject("VillagerData").get("profession").getAsString();
			for(IEProfession profession : IEProfession.values())
				if(name.equals(DOMAIN+":"+profession.getName()))
					villager.setProfession(profession.getId());
		}
		return villager;
	}
	@Override
	public boolean hasAdvancement(EntityPlayer player, String advancement)
	{
		Achievement achievement = IEAchievements.getForManual(advancement);
		return achievement==null||Minecraft.getMinecraft().thePlayer.getStatFileWriter().hasAchievementUnlocked(achievement);
	}

	/* What it says */

	@Override
	public String getDefaultResourceDomain()
	{
		return DOMAIN;
	}
	@Override
	public String getManualName()
	{
		return I18n.format("item.immersiveengineering.manual");
	}
	@Override
	public String formatCategoryName(String s)
	{
		return formatEntryName(I18n.format("manual."+s.replace(':', '.')));
	}
	@Override
	public String formatEntryName(String s)
	{
		return improveReadability()?EnumChatFormatting.BOLD+s: s;
	}
	@Override
	public String formatEntrySubtext(String s)
	{
		return s;
	}
	@Override
	public String formatLink(ManualLink link)
	{
		return EnumChatFormatting.GOLD+"  -> "+link.getKey().getTitle()+", "+(link.getPage()+1);
	}
	@Override
	public String formatText(String s)
	{
		Matcher matcher = PLACEHOLDER.matcher(s.replace("<br>", "\n"));
		StringBuffer text = new StringBuffer();
		while(matcher.find())
		{
			String[] arguments = matcher.group(2).split(";");
			String result = matcher.group(1).equals("config")?formatConfigEntry(arguments):
					matcher.group(1).equals("dim")?formatDimension(arguments[0]): formatKey(arguments[0]);
			matcher.appendReplacement(text, Matcher.quoteReplacement(result));
		}
		return matcher.appendTail(text).toString();
	}
	private static String formatDimension(String dimension)
	{
		StringBuilder name = new StringBuilder();
		for(String word : dimension.substring(dimension.indexOf(':')+1).split("_"))
			if(!word.equalsIgnoreCase("the"))
				name.append(name.length()>0?" ": "").append(capitalize(word));
		return name.toString();
	}
	private static String formatKey(String name)
	{
		for(KeyBinding key : Minecraft.getMinecraft().gameSettings.keyBindings)
			if(name.equalsIgnoreCase(key.getKeyDescription()))
			{
				String text = GameSettings.getKeyDisplayString(key.getKeyCode());
				return text.length()>1?capitalize(text): text;
			}
		return "";
	}
	private static String capitalize(String word)
	{
		return word.substring(0, 1).toUpperCase(Locale.ENGLISH)+word.substring(1).toLowerCase(Locale.ENGLISH);
	}
	/** @param arguments the type, the key, and how to write the value */
	private static String formatConfigEntry(String[] arguments)
	{
		Preconditions.checkState(arguments.length>=2, "Config entry without key");
		Object value = ManualHelper.getConfigValue(arguments[1]);
		Preconditions.checkState(value!=null, "Config key %s does not exist", arguments[1]);
		switch(arguments[0].toLowerCase(Locale.ENGLISH))
		{
		case "b":
			if(arguments.length>2)
				return (Boolean)value?arguments[2]: arguments.length>3?arguments[3]: "";
			return value.toString();
		case "i":
			return Integer.toString(((Number)value).intValue());
		case "d":
			return Double.toString(((Number)value).doubleValue());
		case "ia":
			List<?> list = (List<?>)value;
			if(arguments.length>2&&!arguments[2].startsWith("l"))
				return list.get(Integer.parseInt(arguments[2])).toString();
			int limit = arguments.length>2?Integer.parseInt(arguments[2].substring(1)): list.size();
			StringBuilder text = new StringBuilder();
			for(Object element : list.subList(0, limit))
				text.append(text.length()>0?", ": "").append(element);
			return text.toString();
		case "str":
			return (String)value;
		default:
			throw new IllegalArgumentException("Unknown config type: "+arguments[0]);
		}
	}

	/* What it shows */

	public void hideEntry(String name)
	{
		hiddenEntries.add(name);
	}
	@Override
	public boolean showNodeInList(AbstractNode<String, ManualEntry> node)
	{
		if(!super.showNodeInList(node))
			return false;
		String name = node.isLeaf()?node.getLeafData().getLocation(): node.getNodeData();
		if(name.startsWith(DOMAIN+":"+ManualHelper.CAT_UPDATE))
			return Config.getBoolean("showUpdateNews");
		return !hiddenEntries.contains(name);
	}
	@Override
	public void openEntry(ManualEntry entry)
	{
		if(SHADER_ENTRY.equals(entry.getLocation()))
			ImmersiveEngineering.packetHandler.sendToServer(new MessageShaderManual(MessageType.SYNC));
	}

	@Override
	public int getTitleColour()
	{
		return 0xf78034;
	}
	@Override
	public int getSubTitleColour()
	{
		return 0xf78034;
	}
	@Override
	public int getTextColour()
	{
		return improveReadability()?0: 0x555555;
	}
	@Override
	public int getHighlightColour()
	{
		return 0xd4804a;
	}
	@Override
	public int getPagenumberColour()
	{
		return 0x9c917c;
	}
	@Override
	public int getGuiRescale()
	{
		return Config.getInt("manualGuiScale");
	}
	@Override
	public boolean improveReadability()
	{
		return Config.getBoolean("badEyesight");
	}
}
