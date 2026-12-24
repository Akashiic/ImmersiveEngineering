package blusunrize.lib.manual;

import blusunrize.lib.manual.ManualEntry.SpecialElementData;
import blusunrize.lib.manual.SplitResult.Token;
import blusunrize.lib.manual.Tree.AbstractNode;
import blusunrize.lib.manual.gui.GuiButtonManualLink;
import blusunrize.lib.manual.gui.ManualButton;
import blusunrize.lib.manual.gui.ManualScreen;
import blusunrize.lib.manual.links.Link;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

public class ManualUtils
{
	public static final String THIS = "this";
	static final Logger LOGGER = LogManager.getLogger("immersiveengineering|manual");
	private static final RenderItem ITEM_RENDERER = new RenderItem();

	public static String getTitleForNode(AbstractNode<String, ManualEntry> node, ManualInstance manual)
	{
		if(node.isLeaf())
			return manual.formatEntryName(node.getLeafData().getTitle());
		else
			return manual.formatCategoryName(node.getNodeData());
	}

	public static <T> List<T> getPrimitiveSpellingCorrections(String query, Iterable<T> valid, int maxDistance, Function<T, String> getTitle)
	{
		List<T> ret = new ArrayList<T>();
		for(T node : valid)
		{
			String s = getTitle.apply(node);
			if(s!=null&&!s.trim().isEmpty()&&getSpellingDistanceBetweenStrings(query, s)<maxDistance)
				ret.add(node);
		}
		ret.sort(Comparator.comparingInt(s -> getSpellingDistanceBetweenStrings(query, getTitle.apply(s))));
		return ret;
	}

	public static int getSpellingDistanceBetweenStrings(String query, String target)
	{
		String[] queryWords = query.toLowerCase(Locale.ENGLISH).split(" ");
		String[] targetWords = target.toLowerCase(Locale.ENGLISH).split(" ");
		int distance = 0;
		for(int iWord = 0; iWord<queryWords.length; iWord++)
			if(iWord>=targetWords.length)
				distance++;
			else
			{
				String queryWord = queryWords[iWord];
				String targetWord = targetWords[iWord];
				int wordDistance = 0;
				for(int i = 0; i<queryWord.length(); i++)
					if(i>=targetWord.length())
						distance++;
					else if(queryWord.charAt(i)!=targetWord.charAt(i))
					{
						wordDistance++;
						if(i>0&&queryWord.charAt(i-1)==targetWord.charAt(i)&&queryWord.charAt(i)==targetWord.charAt(i-1))
							wordDistance -= 2;//switched letters don't increase distance
					}
				if(wordDistance>0)
					wordDistance += Math.abs(targetWord.length()-queryWord.length());
				distance += wordDistance;
			}
		return distance;
	}

	public static void addLinkButtons(ManualEntry entry, ManualInstance manual, ManualScreen gui, List<List<Token>> text, int x, int y, List<ManualButton> pageButtons)
	{
		FontRenderer font = manual.fontRenderer;
		Map<Link, List<GuiButtonManualLink>> partButtons = new IdentityHashMap<Link, List<GuiButtonManualLink>>();
		for(int line = 0; line<text.size(); line++)
		{
			String textUpToHere = "";
			for(Token token : text.get(line))
			{
				Link link = token.getLink();
				if(link!=null)
				{
					GuiButtonManualLink button = new GuiButtonManualLink(gui, x+font.getStringWidth(textUpToHere), y+line*font.FONT_HEIGHT,
							font.getStringWidth(token.getText()), (int)(font.FONT_HEIGHT*1.5), getLinkTarget(entry, manual, link), token.getText());
					partButtons.computeIfAbsent(link, l -> new ArrayList<GuiButtonManualLink>()).add(button);
				}
				textUpToHere += token.getText();
			}
		}
		for(List<GuiButtonManualLink> parts : partButtons.values())
			for(GuiButtonManualLink button : parts)
			{
				button.otherParts = parts;
				pageButtons.add(button);
			}
	}
	private static ManualInstance.ManualLink getLinkTarget(ManualEntry from, ManualInstance manual, Link link)
	{
		String target = link.getTarget(from);
		ManualEntry entry = manual.getEntry(target);
		if(entry==null)
			LOGGER.error("Unknown manual entry: "+target+" (link from "+from.getLocation()+")");
		else if(!entry.hasAnchor(link.getTargetAnchor()))
			LOGGER.error("Unknown anchor "+link.getTargetAnchor()+" in entry "+target+" (link from "+from.getLocation()+")");
		else
			return new ManualInstance.ManualLink(entry, link.getTargetAnchor(), link.getTargetOffset());
		return null;
	}

	/** @return the translation of the key with the argument put in, or the argument if there is none */
	public static String attemptStringTranslation(String translationKey, String arg)
	{
		String key = String.format(translationKey, arg);
		return StatCollector.canTranslate(key)?StatCollector.translateToLocal(key): arg;
	}

	public static Tessellator tes()
	{
		return Tessellator.instance;
	}
	public static Minecraft mc()
	{
		return Minecraft.getMinecraft();
	}
	public static void bindTexture(ResourceLocation path)
	{
		mc().getTextureManager().bindTexture(path);
	}

	/** @param uv the lowest and highest u, then the lowest and highest v */
	public static void drawTexturedRect(ResourceLocation texture, int x, int y, int w, int h, double... uv)
	{
		bindTexture(texture);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(1, 1, 1, 1);
		Tessellator tes = tes();
		tes.startDrawingQuads();
		tes.addVertexWithUV(x, y+h, 0, uv[0], uv[3]);
		tes.addVertexWithUV(x+w, y+h, 0, uv[1], uv[3]);
		tes.addVertexWithUV(x+w, y, 0, uv[1], uv[2]);
		tes.addVertexWithUV(x, y, 0, uv[0], uv[2]);
		tes.draw();
	}

	public static void drawLines(FontRenderer fontRenderer, List<String> text, int x, int y, int colour)
	{
		for(String s : text)
		{
			fontRenderer.drawString(s, x, y, colour, false);
			y += fontRenderer.FONT_HEIGHT;
		}
	}

	public static void renderItemStack(ItemStack stack, int x, int y, boolean overlay)
	{
		renderItemStack(stack, x, y, overlay, null);
	}
	/** @param count shown in place of the stack size unless it is null */
	public static void renderItemStack(ItemStack stack, int x, int y, boolean overlay, String count)
	{
		if(stack==null||stack.getItem()==null)
			return;
		GL11.glPushMatrix();
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		RenderHelper.enableGUIStandardItemLighting();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		FontRenderer font = stack.getItem().getFontRenderer(stack);
		if(font==null)
			font = mc().fontRenderer;
		ITEM_RENDERER.zLevel = 50;
		ITEM_RENDERER.renderItemAndEffectIntoGUI(font, mc().getTextureManager(), stack, x, y);
		if(overlay)
			ITEM_RENDERER.renderItemOverlayIntoGUI(font, mc().getTextureManager(), stack, x, y, count);
		ITEM_RENDERER.zLevel = 0;
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glPopMatrix();
	}

	public static void parseSpecials(JsonObject data, ManualInstance manual, List<SpecialElementData> out)
	{
		for(Map.Entry<String, JsonElement> entry : data.entrySet())
			if(entry.getValue().isJsonObject())
				parseSpecial(entry.getValue().getAsJsonObject(), entry.getKey(), manual, out);
			else
				for(JsonElement inner : entry.getValue().getAsJsonArray())
					parseSpecial(inner.getAsJsonObject(), entry.getKey(), manual, out);
	}
	private static void parseSpecial(JsonObject obj, String anchor, ManualInstance manual, List<SpecialElementData> out)
	{
		int offset = obj.has("offset")?obj.get("offset").getAsInt(): 0;
		Function<JsonObject, SpecialManualElement> factory = manual.getElementFactory(getLocationForManual(obj.get("type").getAsString(), manual));
		out.add(new SpecialElementData(anchor, offset, () -> factory.apply(obj)));
	}

	/** @return the name with the domain of the manual if it has none */
	public static String getLocationForManual(String s, ManualInstance manual)
	{
		return s.indexOf(':')>=0?s: manual.getDefaultResourceDomain()+":"+s;
	}

	private static PositionedItemStack parsePosItemStack(ManualInstance manual, JsonObject json)
	{
		int x = json.get("x").getAsInt();
		int y = json.get("y").getAsInt();
		if(json.has("id"))
			return new PositionedItemStack(manual.readItemStack(json), x, y);
		if(!json.has("stacks"))
			return new PositionedItemStack(manual.readIngredient(json), x, y);
		List<ItemStack> stacks = new ArrayList<ItemStack>();
		for(JsonElement stack : json.getAsJsonArray("stacks"))
			stacks.add(manual.readItemStack(stack.getAsJsonObject()));
		return new PositionedItemStack(stacks, x, y);
	}

	/** @return null if the game does not have the item */
	public static ItemStack getItemStackFromJson(ManualInstance manual, JsonElement json)
	{
		if(!json.isJsonPrimitive())
			return manual.readItemStack(json.getAsJsonObject());
		return manual.getItem(getLocationForManual(json.getAsString(), manual));
	}

	public static ManualRecipeRef getRecipeObjFromJson(ManualInstance manual, JsonElement json)
	{
		if(json.isJsonPrimitive())
			return new ManualRecipeRef(getLocationForManual(json.getAsString(), manual));
		if(json.isJsonArray())
		{
			JsonArray array = json.getAsJsonArray();
			PositionedItemStack[] stacks = new PositionedItemStack[array.size()];
			for(int i = 0; i<stacks.length; i++)
				stacks[i] = parsePosItemStack(manual, array.get(i).getAsJsonObject());
			return new ManualRecipeRef(stacks);
		}
		JsonObject object = json.getAsJsonObject();
		if(object.has("recipe"))
			return new ManualRecipeRef(getLocationForManual(object.get("recipe").getAsString(), manual));
		if(!object.has("id"))
			throw new IllegalArgumentException("Could not find recipe for "+json);
		ItemStack result = manual.readItemStack(object);
		//Without the item there is no recipe either
		return result==null?new ManualRecipeRef(new PositionedItemStack[0]): new ManualRecipeRef(result);
	}

	public static boolean listStack(String search, ItemStack stack)
	{
		return stack!=null&&stack.getDisplayName().toLowerCase(Locale.ENGLISH).contains(search);
	}

	/** @param ingredient null, a stack or a list of stacks, as recipes hold them; any damage value gives all variants */
	public static List<ItemStack> getDisplayStacks(Object ingredient)
	{
		List<ItemStack> ret = new ArrayList<ItemStack>();
		if(ingredient instanceof Collection)
			for(Object o : (Collection<?>)ingredient)
				ret.addAll(getDisplayStacks(o));
		else if(ingredient instanceof ItemStack&&((ItemStack)ingredient).getItem()!=null)
		{
			ItemStack stack = (ItemStack)ingredient;
			if(stack.getItemDamage()!=OreDictionary.WILDCARD_VALUE)
				ret.add(stack);
			else
			{
				Item item = stack.getItem();
				if(item.getHasSubtypes())
					item.getSubItems(item, item.getCreativeTab(), ret);
				if(ret.isEmpty())
					ret.add(new ItemStack(item, stack.stackSize, 0));
			}
		}
		return ret;
	}
}
