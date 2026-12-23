package blusunrize.lib.manual;

import blusunrize.lib.manual.ManualElementImage.ManualImage;
import blusunrize.lib.manual.ManualEntry.ManualEntryBuilder;
import blusunrize.lib.manual.ManualEntry.SpecialElementData;
import blusunrize.lib.manual.Tree.AbstractNode;
import blusunrize.lib.manual.Tree.InnerNode;
import blusunrize.lib.manual.Tree.Leaf;
import blusunrize.lib.manual.gui.ManualScreen;
import com.google.common.base.Charsets;
import com.google.common.base.Preconditions;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * A manual whose entries are files in the resource packs. The file manual/autoload.json in the domain of the manual, in
 * any mod or resource pack, lists entries to add. Names of entries, categories and elements are "domain:path".
 */
public abstract class ManualInstance implements IResourceManagerReloadListener
{
	public final ResourceLocation texture;
	public final FontRenderer fontRenderer;
	public final int pageWidth;
	public final int pageHeight;

	private final Map<String, Function<JsonObject, SpecialManualElement>> specialElements = new HashMap<String, Function<JsonObject, SpecialManualElement>>();
	private final Tree<String, ManualEntry> contentTree;
	private final List<AutoloadedEntry> autoloadedEntries = new ArrayList<AutoloadedEntry>();
	private final List<List<String>> autoloadedSections = new ArrayList<List<String>>();
	private final Map<String, ManualEntry> contentsByName = new HashMap<String, ManualEntry>();
	private final Map<StackKey, ManualLink> itemLinks = new HashMap<StackKey, ManualLink>();
	private int numFailedEntries = 0;
	private boolean initialized = false;

	public ManualInstance(ResourceLocation texture, FontRenderer fontRenderer, int pageWidth, int pageHeight, String root)
	{
		this.texture = texture;
		this.fontRenderer = fontRenderer;
		this.pageHeight = pageHeight;
		this.pageWidth = pageWidth;
		contentTree = new Tree<String, ManualEntry>(root);
		((IReloadableResourceManager)Minecraft.getMinecraft().getResourceManager()).registerReloadListener(this);
		registerSpecialElement("crafting", json -> new ManualElementCrafting(this, readCraftingRows(json)));
		registerSpecialElement("image", json -> new ManualElementImage(this, readImages(json.getAsJsonArray("images"))));
		registerSpecialElement("item_display", json -> {
			List<ItemStack> stacks = new ArrayList<ItemStack>();
			if(json.has("id"))
				stacks.add(ManualUtils.getItemStackFromJson(this, json.get("id")));
			else
				for(JsonElement item : json.getAsJsonArray("items"))
					stacks.add(ManualUtils.getItemStackFromJson(this, item));
			stacks.removeIf(Objects::isNull);
			return new ManualElementItem(this, stacks);
		});
		registerSpecialElement("table", json -> {
			JsonArray rows = json.getAsJsonArray("table");
			String[][] table = new String[rows.size()][];
			for(int i = 0; i<table.length; i++)
			{
				JsonArray row = rows.get(i).getAsJsonArray();
				table[i] = new String[row.size()];
				for(int j = 0; j<table[i].length; j++)
					table[i][j] = row.get(j).getAsString();
			}
			return new ManualElementTable(this, table, json.has("horizontal_bars")&&json.get("horizontal_bars").getAsBoolean());
		});
		registerSpecialElement("entity", json -> new ManualElementEntity(this,
				() -> createEntity(json.get("id").getAsString(), json.has("nbt")?json.get("nbt").getAsJsonObject(): new JsonObject())));
	}
	private ManualRecipeRef[][] readCraftingRows(JsonObject json)
	{
		if(!json.has("recipes"))
			return new ManualRecipeRef[][]{{ManualUtils.getRecipeObjFromJson(this, json)}};
		JsonArray data = json.getAsJsonArray("recipes");
		ManualRecipeRef[][] rows = new ManualRecipeRef[data.size()][];
		for(int i = 0; i<rows.length; i++)
			if(data.get(i).isJsonArray())
			{
				JsonArray inner = data.get(i).getAsJsonArray();
				rows[i] = new ManualRecipeRef[inner.size()];
				for(int j = 0; j<rows[i].length; j++)
					rows[i][j] = ManualUtils.getRecipeObjFromJson(this, inner.get(j));
			}
			else
				rows[i] = new ManualRecipeRef[]{ManualUtils.getRecipeObjFromJson(this, data.get(i))};
		return rows;
	}
	private ManualImage[] readImages(JsonArray data)
	{
		ManualImage[] images = new ManualImage[data.size()];
		for(int i = 0; i<images.length; i++)
		{
			JsonObject image = data.get(i).getAsJsonObject();
			images[i] = new ManualImage(new ResourceLocation(ManualUtils.getLocationForManual(image.get("location").getAsString(), this)),
					image.get("uMin").getAsInt(), image.get("uSize").getAsInt(), image.get("vMin").getAsInt(), image.get("vSize").getAsInt());
		}
		return images;
	}

	public void registerSpecialElement(String name, Function<JsonObject, SpecialManualElement> factory)
	{
		name = ManualUtils.getLocationForManual(name, this);
		if(specialElements.containsKey(name))
			throw new IllegalArgumentException("Tried adding manual element type "+name+" twice!");
		specialElements.put(name, factory);
	}
	public Function<JsonObject, SpecialManualElement> getElementFactory(String name)
	{
		Function<JsonObject, SpecialManualElement> ret = specialElements.get(name);
		if(ret==null)
			throw new IllegalArgumentException("No element type found for "+name);
		return ret;
	}

	public InnerNode<String, ManualEntry> getRoot()
	{
		return contentTree.getRoot();
	}
	public Stream<AbstractNode<String, ManualEntry>> getAllEntriesAndCategories()
	{
		return contentTree.fullStream();
	}
	public Stream<ManualEntry> getAllEntries()
	{
		return contentTree.leafStream();
	}

	/* What the files name */

	/** @return the item with this name, or null if the game does not have it */
	public abstract ItemStack getItem(String name);
	/** @param json with id and perhaps count and components, as in modern recipes
	 *  @return null if the game does not have the item */
	public abstract ItemStack readItemStack(JsonObject json);
	/** @param json with an item or a tag, as in modern recipes */
	public abstract List<ItemStack> readIngredient(JsonObject json);
	public abstract List<IRecipe> getCraftingRecipes(ManualRecipeRef recipe);
	public abstract EntityLivingBase createEntity(String id, JsonObject data);
	public abstract boolean hasAdvancement(EntityPlayer player, String advancement);

	/* How it looks */

	public abstract String getDefaultResourceDomain();
	public abstract String getManualName();
	public abstract String formatCategoryName(String s);
	public abstract String formatEntryName(String s);
	public abstract String formatEntrySubtext(String s);
	public abstract String formatLink(ManualLink link);
	public abstract String formatText(String s);
	public abstract int getTitleColour();
	public abstract int getSubTitleColour();
	public abstract int getTextColour();
	public abstract int getHighlightColour();
	public abstract int getPagenumberColour();
	/** @return the largest scale, or 0 to use that of the game */
	public abstract int getGuiRescale();
	public abstract boolean improveReadability();

	public boolean showNodeInList(AbstractNode<String, ManualEntry> node)
	{
		if(!node.isLeaf())
			return node.getChildren().stream().anyMatch(this::showNodeInList);
		String advancement = node.getLeafData().getRequiredAdvancement();
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		return advancement==null||(player!=null&&hasAdvancement(player, advancement));
	}

	public void openManual()
	{
	}
	public void closeManual()
	{
	}
	public void openEntry(ManualEntry entry)
	{
	}

	/** @return whether all entries could be loaded */
	public boolean load()
	{
		if(!initialized)
		{
			long start = System.currentTimeMillis();
			reload();
			ManualUtils.LOGGER.info("Manual reload took "+(System.currentTimeMillis()-start)+" ms");
			if(numFailedEntries>0)
			{
				String error = numFailedEntries+" entries failed to load! Please report this as an issue with your log file!";
				EntityPlayer player = Minecraft.getMinecraft().thePlayer;
				if(player!=null)
					player.addChatMessage(new ChatComponentText(EnumChatFormatting.RED+error));
				else
					ManualUtils.LOGGER.error(error);
				return false;
			}
		}
		return true;
	}
	/** @return null if an entry could not be loaded */
	public ManualScreen getGui()
	{
		return getGui(true);
	}
	/** @param useLastActive to open it where it was closed */
	public ManualScreen getGui(boolean useLastActive)
	{
		if(useLastActive&&ManualScreen.lastActiveManual!=null&&ManualScreen.lastActiveManual.getManual()==this)
			return ManualScreen.lastActiveManual;
		if(!load())
			return null;
		return new ManualScreen(this, useLastActive);
	}

	public void addEntry(InnerNode<String, ManualEntry> node, ManualEntry entry)
	{
		addEntry(node, entry, node.getChildren().size());
	}
	public void addEntry(InnerNode<String, ManualEntry> node, ManualEntry entry, double priority)
	{
		addEntry(node, entry, () -> priority);
	}
	public void addEntry(InnerNode<String, ManualEntry> node, ManualEntry entry, DoubleSupplier priority)
	{
		node.addNewLeaf(entry, priority);
		reset();
	}
	/** @param source the name of the files */
	public ManualEntry addEntry(InnerNode<String, ManualEntry> node, String source, DoubleSupplier priority)
	{
		ManualEntryBuilder builder = new ManualEntryBuilder(this);
		builder.readFromFile(ManualUtils.getLocationForManual(source, this));
		ManualEntry entry = builder.create();
		addEntry(node, entry, priority);
		return entry;
	}
	public ManualEntry addEntry(InnerNode<String, ManualEntry> node, String source)
	{
		int priority = node.getChildren().size();
		return addEntry(node, source, () -> priority);
	}

	/** @return a priority next to that of another entry in the category */
	public DoubleSupplier atOffsetFrom(InnerNode<String, ManualEntry> node, String baseEntry, double offset)
	{
		String name = ManualUtils.getLocationForManual(baseEntry, this);
		return () -> findEntry(name, node).getWeight()+offset;
	}
	private static Leaf<String, ManualEntry> findEntry(String name, InnerNode<String, ManualEntry> parent)
	{
		return parent.leafStream()
				.filter(entry -> entry.getLeafData().getLocation().equals(name))
				.findAny()
				.orElseThrow(() -> new NoSuchElementException("Did not find a child with name "+name));
	}

	/** Everything is read again when the manual is next opened */
	public void reset()
	{
		initialized = false;
		ManualScreen.lastActiveManual = null;
	}
	@Override
	public void onResourceManagerReload(IResourceManager manager)
	{
		reset();
	}

	/** @return null if there is none */
	public ManualEntry getEntry(String name)
	{
		return contentsByName.get(name);
	}
	/** @return the page that explains how to make the stack, or null */
	public ManualLink getManualLink(ItemStack stack)
	{
		return itemLinks.get(new StackKey(stack));
	}

	public void indexRecipes()
	{
		itemLinks.clear();
		getAllEntries().forEach(entry -> {
			try
			{
				for(SpecialElementData page : entry.getSpecialData())
				{
					SpecialManualElement element = page.getElement();
					element.recalculateCraftingRecipes();
					for(ItemStack stack : element.getProvidedRecipes())
						itemLinks.put(new StackKey(stack), new ManualLink(entry, page.getAnchor(), page.getOffset()));
				}
			} catch(Exception x)
			{
				ManualUtils.LOGGER.error("While calculating recipes for "+entry.getLocation(), x);
				numFailedEntries++;
			}
		});
	}

	public void reload()
	{
		cleanupOldAutoloadedEntries();
		numFailedEntries = 0;
		getAllEntries().forEach(this::initEntry);
		loadAutoEntries();
		if(numFailedEntries>0)
			return;
		contentTree.sortAll();
		contentsByName.clear();
		getAllEntries().forEach(e -> contentsByName.put(e.getLocation(), e));
		indexRecipes();
		initialized = numFailedEntries==0;
	}
	private void initEntry(ManualEntry entry)
	{
		try
		{
			entry.initBasic();
		} catch(Exception x)
		{
			ManualUtils.LOGGER.error("During basic init of entry "+entry.getLocation(), x);
			numFailedEntries++;
		}
	}

	private void cleanupOldAutoloadedEntries()
	{
		for(AutoloadedEntry toRemove : autoloadedEntries)
			toRemove.category.removeLeaf(toRemove.entry);
		for(List<String> path : autoloadedSections)
		{
			InnerNode<String, ManualEntry> parent = getRoot();
			for(String inner : path.subList(0, path.size()-1))
				parent = parent.getOrCreateSubnode(inner);
			parent.removeSubnode(path.get(path.size()-1));
		}
		autoloadedEntries.clear();
		autoloadedSections.clear();
	}

	@SuppressWarnings("unchecked")
	private void loadAutoEntries()
	{
		List<IResource> resources;
		try
		{
			resources = Minecraft.getMinecraft().getResourceManager().getAllResources(new ResourceLocation(getDefaultResourceDomain(), "manual/autoload.json"));
		} catch(IOException x)
		{
			//No pack has one
			return;
		}
		List<AutoloadFile> files = new ArrayList<AutoloadFile>();
		for(IResource resource : resources)
			try(Reader in = new InputStreamReader(resource.getInputStream(), Charsets.UTF_8))
			{
				files.add(new AutoloadFile(new JsonParser().parse(in).getAsJsonObject()));
			} catch(IOException x)
			{
				throw new RuntimeException(x);
			}
		files.sort(Comparator.<AutoloadFile>comparingDouble(f -> f.priority).reversed());
		for(AutoloadFile file : files)
			autoloadEntries(file.content, new ArrayList<String>());
	}
	private void autoloadEntries(JsonObject json, List<String> path)
	{
		JsonElement weight = json.remove("category_weight");
		InnerNode<String, ManualEntry> node = getOrCreatePath(path, weight==null?0: weight.getAsDouble(), created -> {
			for(int i = 1; i<=created.size(); i++)
				if(autoloadedSections.contains(created.subList(0, i)))
					return;
			autoloadedSections.add(created);
		});
		JsonElement entries = json.remove("entry_list");
		if(entries!=null)
			for(JsonElement entry : entries.getAsJsonArray())
				autoloadEntry(entry, node);
		for(Map.Entry<String, JsonElement> category : json.entrySet())
		{
			Preconditions.checkState(category.getValue().isJsonObject(), "At %s, key %s", path, category.getKey());
			List<String> inner = new ArrayList<String>(path);
			inner.add(ManualUtils.getLocationForManual(category.getKey(), this));
			autoloadEntries(category.getValue().getAsJsonObject(), inner);
		}
	}
	private void autoloadEntry(JsonElement json, InnerNode<String, ManualEntry> category)
	{
		JsonObject object = json.isJsonObject()?json.getAsJsonObject(): null;
		String source = object==null?json.getAsString(): object.get("source").getAsString();
		double weight = object==null?category.getChildren().size(): object.get("weight").getAsDouble();
		try
		{
			ManualEntryBuilder builder = new ManualEntryBuilder(this);
			builder.readFromFile(ManualUtils.getLocationForManual(source, this));
			ManualEntry entry = builder.create();
			category.addNewLeaf(entry, () -> weight);
			autoloadedEntries.add(new AutoloadedEntry(category, entry));
			initEntry(entry);
		} catch(Exception x)
		{
			ManualUtils.LOGGER.error("While loading entry "+source, x);
			numFailedEntries++;
		}
	}
	private InnerNode<String, ManualEntry> getOrCreatePath(List<String> path, double weight, Consumer<List<String>> onCreated)
	{
		InnerNode<String, ManualEntry> node = getRoot();
		for(int i = 0; i<path.size(); i++)
		{
			if(!node.getSubnode(path.get(i)).isPresent())
				onCreated.accept(new ArrayList<String>(path.subList(0, i+1)));
			node = node.getOrCreateSubnode(path.get(i), () -> weight);
		}
		return node;
	}

	private static class AutoloadFile
	{
		final double priority;
		final JsonObject content;

		AutoloadFile(JsonObject content)
		{
			JsonElement priority = content.remove("autoload_priority");
			this.priority = priority==null?0: priority.getAsDouble();
			this.content = content;
		}
	}
	private static class AutoloadedEntry
	{
		final InnerNode<String, ManualEntry> category;
		final ManualEntry entry;

		AutoloadedEntry(InnerNode<String, ManualEntry> category, ManualEntry entry)
		{
			this.category = category;
			this.entry = entry;
		}
	}
	/** Stacks of any size with the same item, damage and NBT are equal */
	private static class StackKey
	{
		private final Object item;
		private final int damage;
		private final NBTTagCompound nbt;

		StackKey(ItemStack stack)
		{
			this.item = stack.getItem();
			this.damage = stack.getItemDamage();
			this.nbt = stack.hasTagCompound()?(NBTTagCompound)stack.getTagCompound().copy(): null;
		}

		@Override
		public boolean equals(Object o)
		{
			return o instanceof StackKey&&((StackKey)o).item==item&&((StackKey)o).damage==damage&&Objects.equals(((StackKey)o).nbt, nbt);
		}
		@Override
		public int hashCode()
		{
			return Objects.hash(item, damage, nbt);
		}
	}

	public static class ManualLink
	{
		private final ManualEntry key;
		private final String anchor;
		private final int offset;

		public ManualLink(ManualEntry key, String anchor, int offset)
		{
			this.key = Preconditions.checkNotNull(key);
			this.anchor = anchor;
			this.offset = offset;
		}

		public ManualEntry getKey()
		{
			return key;
		}
		public String getAnchor()
		{
			return anchor;
		}
		public int getOffset()
		{
			return offset;
		}

		/** @param addCurrentToStack so that the back button leads to where the screen is now */
		public void changePage(ManualScreen screen, boolean addCurrentToStack)
		{
			if(addCurrentToStack&&screen.getCurrentPage()!=null)
				screen.previousSelectedEntry.push(new ManualLink(screen.getCurrentPage(), TextSplitter.START, screen.page));
			screen.setCurrentNode(key.getTreeNode());
			screen.page = getPage();
			screen.fullInit();
		}

		public int getPage()
		{
			return key.getPageForAnchor(anchor)+offset;
		}
	}
}
