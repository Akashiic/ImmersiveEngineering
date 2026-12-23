package blusunrize.lib.manual;

import blusunrize.lib.manual.SplitResult.Token;
import blusunrize.lib.manual.gui.ManualButton;
import blusunrize.lib.manual.gui.ManualScreen;
import blusunrize.lib.manual.links.EntryWithLinks;
import com.google.common.base.Charsets;
import com.google.common.base.Preconditions;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** A text with special elements next to parts of it. It is cut to pages when it is first opened */
public class ManualEntry implements Comparable<ManualEntry>
{
	private final ManualInstance manual;
	private final Supplier<EntryData> getContent;
	private final String location;
	private final String requiredAdvancement;

	private String title;
	private String subtext;
	private List<SpecialElementData> specialElements;
	private Supplier<EntryWithLinks> withLinks;
	private Supplier<Set<String>> anchors;

	/** null until the entry is opened */
	private List<ManualPage> pages;
	private Map<Integer, SpecialManualElement> specials;
	private Map<String, Integer> anchorPoints;

	private ManualEntry(ManualInstance manual, Supplier<EntryData> getContent, String location, String requiredAdvancement)
	{
		this.manual = manual;
		this.getContent = getContent;
		this.location = location;
		this.requiredAdvancement = requiredAdvancement;
	}

	public void initBasic()
	{
		EntryData data = getContent.get();
		title = data.title;
		subtext = data.subtext;
		String formattedText = manual.formatText(data.content);
		specialElements = data.specialElements;
		withLinks = Suppliers.memoize(() -> new EntryWithLinks(formattedText, manual));
		anchors = Suppliers.memoize(() -> {
			Set<String> anchors = new HashSet<String>();
			anchors.add(TextSplitter.START);
			for(Token token : withLinks.get().getUnsplitTokens())
			{
				String s = token.getText();
				if(token.getLink()==null&&s.startsWith("<&")&&s.endsWith(">"))
					anchors.add(s.substring(2, s.length()-1));
			}
			return anchors;
		});
		pages = null;
	}

	private void ensureInitialized()
	{
		if(pages!=null)
			return;
		try
		{
			TextSplitter splitter = new TextSplitter(manual);
			for(SpecialElementData special : specialElements)
				splitter.addSpecialPage(special.anchor, special.offset, special.getElement());
			SplitResult result = splitter.split(withLinks.get().getUnsplitTokens());
			specials = result.specialByPage;
			anchorPoints = result.pageByAnchor;
			List<ManualPage> pages = new ArrayList<ManualPage>(result.entry.size());
			for(int i = 0; i<result.entry.size(); i++)
				pages.add(new ManualPage(result.entry.get(i), specials.getOrDefault(i, NOT_SPECIAL)));
			this.pages = pages;
		} catch(Exception x)
		{
			throw new RuntimeException("Exception while refreshing manual entry "+location+" for manual "+manual.getManualName(), x);
		}
	}

	/** @param mouseX and mouseY are relative to the page */
	public void renderPage(ManualScreen gui, int x, int y, int mouseX, int mouseY)
	{
		ensureInitialized();
		ManualPage toRender = pages.get(gui.page);
		int offsetText = 0;
		int offsetSpecial = ((toRender.renderText.size()*manual.fontRenderer.FONT_HEIGHT+1)+manual.pageHeight-toRender.special.getPixelsTaken())/2;
		if(toRender.special.isAbove())
		{
			offsetText = toRender.special.getPixelsTaken();
			offsetSpecial = 0;
		}
		ManualUtils.drawLines(manual.fontRenderer, toRender.renderText, x, y+offsetText, manual.getTextColour());
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y+offsetSpecial, 0);
		toRender.special.render(gui, 0, 0, mouseX, mouseY-offsetSpecial);
		GL11.glPopMatrix();
	}

	public String getTitle()
	{
		return title;
	}
	public String getSubtext()
	{
		return subtext;
	}

	public List<SpecialElementData> getSpecialData()
	{
		return specialElements;
	}
	public Map<Integer, SpecialManualElement> getSpecialsByPage()
	{
		ensureInitialized();
		return specials;
	}

	public void addButtons(ManualScreen gui, int x, int y, int page, List<ManualButton> pageButtons)
	{
		ensureInitialized();
		ManualPage p = pages.get(page);
		ManualUtils.addLinkButtons(this, manual, gui, p.text, x, y+(p.special.isAbove()?p.special.getPixelsTaken(): 0), pageButtons);
		p.special.onOpened(gui, x, y, pageButtons);
	}

	public int getPageCount()
	{
		ensureInitialized();
		return pages.size();
	}

	public String getLocation()
	{
		return location;
	}

	/** @return what the player has to achieve before the entry is listed, or null */
	public String getRequiredAdvancement()
	{
		return requiredAdvancement;
	}

	public ItemStack getHighlightedStack(int page)
	{
		ensureInitialized();
		return pages.get(page).special.getHighlightedStack();
	}

	public boolean listForSearch(String search)
	{
		for(SpecialElementData data : specialElements)
			if(data.getElement().listForSearch(search))
				return true;
		return false;
	}

	public void mouseDragged(ManualScreen gui, int x, int y, int clickX, int clickY, int mouseX, int mouseY, int lastX, int lastY, int button)
	{
		ensureInitialized();
		pages.get(gui.page).special.mouseDragged(x, y, clickX, clickY, mouseX, mouseY, lastX, lastY, button);
	}

	public int getPageForAnchor(String anchor)
	{
		ensureInitialized();
		return anchorPoints.getOrDefault(anchor, 0);
	}
	public boolean hasAnchor(String anchor)
	{
		return anchors.get().contains(anchor);
	}

	public Tree.AbstractNode<String, ManualEntry> getTreeNode()
	{
		return manual.getAllEntriesAndCategories().filter(e -> e.getLeafData()==this).findAny().orElse(null);
	}

	@Override
	public int compareTo(ManualEntry o)
	{
		return title.compareTo(o.title);
	}

	private static class ManualPage
	{
		final List<List<Token>> text;
		final List<String> renderText;
		final SpecialManualElement special;

		ManualPage(List<List<Token>> text, SpecialManualElement special)
		{
			this.text = text;
			this.renderText = text.stream().map(line -> line.stream().map(Token::getText).collect(Collectors.joining())).collect(Collectors.toList());
			this.special = special;
		}
	}

	public static class ManualEntryBuilder
	{
		private static final Pattern ESCAPED_LINE_BREAK = Pattern.compile("[^\\\\][\\\\][\r]?\n[\r]?");

		private final ManualInstance manual;
		private final List<SpecialElementData> hardcodedSpecials = new ArrayList<SpecialElementData>();
		private Supplier<EntryData> getContent;
		private String location;
		private String requiredAdvancement;

		public ManualEntryBuilder(ManualInstance manual)
		{
			this.manual = manual;
		}

		public void addSpecialElement(SpecialElementData data)
		{
			hardcodedSpecials.add(data);
		}

		public void setContent(Supplier<EntryData> get)
		{
			getContent = () -> get.get().with("", hardcodedSpecials);
		}
		public void setContent(Supplier<String> title, Supplier<String> subText, Supplier<String> mainText)
		{
			setContent(() -> new EntryData(title.get(), subText.get(), mainText.get(), Collections.<SpecialElementData>emptyList()));
		}
		public void setContent(String title, String subText, String mainText)
		{
			setContent(() -> title, () -> subText, () -> mainText);
		}

		/** @param toAdd its title and subtext are not used */
		public void appendText(Supplier<EntryData> toAdd)
		{
			Supplier<EntryData> old = getContent;
			getContent = () -> {
				EntryData added = toAdd.get();
				return old.get().with(added.content, added.specialElements);
			};
		}

		/** Reads manual/name.json and manual/language/name.txt in the domain of the name */
		public void readFromFile(String name)
		{
			location = name;
			ResourceLocation file = new ResourceLocation(name);
			JsonObject json = new JsonParser().parse(read(file, file.getResourcePath()+".json")).getAsJsonObject();
			if(json.has("require_advancement"))
				requiredAdvancement = json.remove("require_advancement").getAsString();

			setContent(() -> {
				String language = Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage().getLanguageCode().toLowerCase(Locale.ENGLISH);
				String content = readIfPresent(file, language+"/"+file.getResourcePath()+".txt");
				if(content==null)
					content = read(file, "en_us/"+file.getResourcePath()+".txt");
				List<SpecialElementData> specials = new ArrayList<SpecialElementData>();
				ManualUtils.parseSpecials(json, manual, specials);
				String[] parts = content.split("\n", 3);
				String text = ESCAPED_LINE_BREAK.matcher(parts[2].trim()).replaceAll("").replace("\\\\", "\\");
				return new EntryData(parts[0].trim(), parts[1].trim(), text, specials);
			});
		}
		private static String read(ResourceLocation name, String path)
		{
			String content = readIfPresent(name, path);
			if(content==null)
				throw new RuntimeException("Could not find manual/"+path+" in "+name.getResourceDomain());
			return content;
		}
		private static String readIfPresent(ResourceLocation name, String path)
		{
			try(InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation(name.getResourceDomain(), "manual/"+path)).getInputStream())
			{
				return IOUtils.toString(in, Charsets.UTF_8.name());
			} catch(IOException x)
			{
				return null;
			}
		}

		public void setLocation(String location)
		{
			this.location = location;
		}

		public ManualEntry create()
		{
			Preconditions.checkNotNull(manual);
			Preconditions.checkNotNull(getContent);
			Preconditions.checkNotNull(location);
			return new ManualEntry(manual, getContent, location, requiredAdvancement);
		}
	}

	public static final SpecialManualElement NOT_SPECIAL = new SpecialManualElement()
	{
		@Override
		public void onOpened(ManualScreen gui, int x, int y, List<ManualButton> buttons)
		{
		}
		@Override
		public int getPixelsTaken()
		{
			return 0;
		}
		@Override
		public void render(ManualScreen gui, int x, int y, int mouseX, int mouseY)
		{
		}
		@Override
		public void mouseDragged(int x, int y, int clickX, int clickY, int mouseX, int mouseY, int lastX, int lastY, int mouseButton)
		{
		}
		@Override
		public boolean listForSearch(String searchTag)
		{
			return false;
		}
		@Override
		public void recalculateCraftingRecipes()
		{
		}
	};

	public static class EntryData
	{
		private final String title;
		private final String subtext;
		private final String content;
		private final List<SpecialElementData> specialElements;

		public EntryData(String title, String subtext, String content, List<SpecialElementData> specialElements)
		{
			this.title = title;
			this.subtext = subtext;
			this.content = content;
			this.specialElements = specialElements;
		}

		private EntryData with(String text, List<SpecialElementData> specials)
		{
			List<SpecialElementData> allSpecials = new ArrayList<SpecialElementData>(specialElements);
			allSpecials.addAll(specials);
			return new EntryData(title, subtext, content+text, allSpecials);
		}
	}

	public static class SpecialElementData
	{
		private final String anchor;
		private final int offset;
		private final Supplier<SpecialManualElement> element;

		public SpecialElementData(String anchor, int offset, SpecialManualElement element)
		{
			this(anchor, offset, () -> element);
		}
		/** @param offset how many pages after the one with the anchor it is */
		public SpecialElementData(String anchor, int offset, Supplier<SpecialManualElement> element)
		{
			this.anchor = anchor;
			this.offset = offset;
			this.element = Suppliers.memoize(element);
		}

		public SpecialManualElement getElement()
		{
			return element.get();
		}
		public String getAnchor()
		{
			return anchor;
		}
		public int getOffset()
		{
			return offset;
		}
	}
}
