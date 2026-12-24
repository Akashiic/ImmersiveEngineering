package blusunrize.lib.manual.gui;

import blusunrize.lib.manual.ManualEntry;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualInstance.ManualLink;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.Tree.AbstractNode;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

public class ManualScreen extends GuiScreen
{
	private static final int X_SIZE = 186;
	private static final int Y_SIZE = 198;

	/** The manual opens where it was closed */
	public static ManualScreen lastActiveManual;

	private final ManualInstance manual;
	private final boolean setLastActive;
	private final List<ManualButton> buttons = new ArrayList<ManualButton>();
	public final Deque<ManualLink> previousSelectedEntry = new ArrayDeque<ManualLink>();
	private AbstractNode<String, ManualEntry> currentNode;
	public int page;

	/** The size of our pixels compared to that of the game's other screens */
	private float scaleFactor = 1;
	private int guiLeft;
	private int guiTop;
	private int[] lastClick;
	private int[] lastDrag;
	/** Both are there in categories only */
	private GuiTextField searchField;
	private ClickableList entryList;
	private ClickableList suggestionList;
	private List<String> tooltip;
	private FontRenderer tooltipFont;

	public ManualScreen(ManualInstance manual, boolean setLastActive)
	{
		this.manual = manual;
		this.currentNode = manual.getRoot();
		this.setLastActive = setLastActive;
	}

	/** @return null in categories */
	public ManualEntry getCurrentPage()
	{
		return currentNode.getLeafData();
	}
	public AbstractNode<String, ManualEntry> getCurrentNode()
	{
		return currentNode;
	}
	public void setCurrentNode(AbstractNode<String, ManualEntry> node)
	{
		currentNode = node;
		if(currentNode.isLeaf())
			manual.openEntry(currentNode.getLeafData());
	}

	public ManualInstance getManual()
	{
		return manual;
	}

	@Override
	public void initGui()
	{
		rescale();
		manual.openManual();
		guiLeft = (width-X_SIZE)/2;
		guiTop = (height-Y_SIZE)/2;
		fullInit();
		if(setLastActive)
			lastActiveManual = this;
	}
	private void rescale()
	{
		int oldScale = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
		int guiScale = mc.gameSettings.guiScale;
		ScaledResolution resolution;
		try
		{
			mc.gameSettings.guiScale = 0;
			mc.gameSettings.guiScale = Math.min(manual.getGuiRescale(), new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor());
			if(manual.getGuiRescale()<=0)
				mc.gameSettings.guiScale = guiScale;
			resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
		} finally
		{
			mc.gameSettings.guiScale = guiScale;
		}
		width = resolution.getScaledWidth();
		height = resolution.getScaledHeight();
		scaleFactor = resolution.getScaleFactor()/(float)oldScale;
	}

	/** Has to be called after a change of the page or the node */
	public void fullInit()
	{
		buttons.clear();
		searchField = null;
		entryList = null;
		suggestionList = null;
		lastClick = null;
		lastDrag = null;
		if(currentNode.isLeaf())
			currentNode.getLeafData().addButtons(this, guiLeft+32, guiTop+28, page, buttons);
		else
		{
			List<AbstractNode<String, ManualEntry>> children = new ArrayList<AbstractNode<String, ManualEntry>>();
			for(AbstractNode<String, ManualEntry> node : currentNode.getChildren())
				if(manual.showNodeInList(node))
					children.add(node);
			Consumer<AbstractNode<String, ManualEntry>> openEntry = node -> {
				previousSelectedEntry.clear();
				setCurrentNode(node);
				page = 0;
				fullInit();
			};
			entryList = new ClickableList(this, guiLeft+40, guiTop+20, 100, 168, children, openEntry);
			suggestionList = new ClickableList(this, guiLeft+180, guiTop+138, 100, 80, new ArrayList<AbstractNode<String, ManualEntry>>(), openEntry);
			suggestionList.visible = false;
			buttons.add(entryList);
			buttons.add(suggestionList);
			searchField = new GuiTextField(fontRendererObj, guiLeft+166, guiTop+78, 120, 12);
			searchField.setTextColor(-1);
			searchField.setEnableBackgroundDrawing(false);
			searchField.setMaxStringLength(17);
			searchField.setFocused(true);
			searchField.setCanLoseFocus(false);
		}
		if(currentNode.getSuperNode()!=null)
			buttons.add(new GuiButtonManualNavigation(this, guiLeft+24, guiTop+10, 10, 10, 0, this::goBack));
	}
	private void goBack()
	{
		if(currentNode.isLeaf()&&!previousSelectedEntry.isEmpty())
			previousSelectedEntry.pop().changePage(this, false);
		else if(currentNode.getSuperNode()!=null)
		{
			setCurrentNode(currentNode.getSuperNode());
			page = 0;
			fullInit();
		}
	}
	private void openPage(int page)
	{
		this.page = page;
		fullInit();
	}

	/** Shows it at the mouse, above everything else on the screen */
	public void showTooltip(List<String> lines)
	{
		tooltip = lines;
		tooltipFont = manual.fontRenderer;
	}
	/** Shows the tooltip of the stack and where the manual explains it */
	@SuppressWarnings("unchecked")
	public void showTooltip(ItemStack stack)
	{
		List<String> lines = new ArrayList<String>(stack.getTooltip(mc.thePlayer, mc.gameSettings.advancedItemTooltips));
		lines.set(0, stack.getRarity().rarityColor+lines.get(0));
		for(int i = 1; i<lines.size(); i++)
			lines.set(i, EnumChatFormatting.GRAY+lines.get(i));
		ManualLink link = manual.getManualLink(stack);
		if(link!=null)
			lines.add(manual.formatLink(link));
		tooltip = lines;
		FontRenderer font = stack.getItem().getFontRenderer(stack);
		tooltipFont = font==null?fontRendererObj: font;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks)
	{
		//The given position is in the pixels of the game's scale
		mouseX = Mouse.getX()*width/mc.displayWidth;
		mouseY = height-Mouse.getY()*height/mc.displayHeight-1;
		tooltip = null;
		GL11.glPushMatrix();
		GL11.glScalef(scaleFactor, scaleFactor, 1);
		drawBook();

		if(currentNode.isLeaf())
		{
			ManualEntry entry = currentNode.getLeafData();
			GL11.glEnable(GL11.GL_BLEND);
			if(page>0)
				drawTexturedModalRect(guiLeft+32, guiTop+179, 0, 216+(isOverPrevious(mouseX, mouseY)?20: 0), 16, 10);
			if(page<entry.getPageCount()-1)
				drawTexturedModalRect(guiLeft+136, guiTop+179, 0, 226+(isOverNext(mouseX, mouseY)?20: 0), 16, 10);
			drawCentered(EnumChatFormatting.BOLD+entry.getTitle(), 14, manual.getTitleColour(), true);
			drawCentered(manual.formatEntrySubtext(entry.getSubtext()), 22, manual.getSubTitleColour(), true);
			drawCentered(EnumChatFormatting.BOLD.toString()+(page+1), 183, manual.getPagenumberColour(), false);
			entry.renderPage(this, guiLeft+32, guiTop+28, mouseX-guiLeft-32, mouseY-guiTop-28);
		}
		else
			drawCentered(EnumChatFormatting.BOLD+ManualUtils.getTitleForNode(currentNode, manual), 12, manual.getTitleColour(), true);
		if(searchField!=null)
		{
			searchField.drawTextBox();
			if(suggestionList.visible)
				manual.fontRenderer.drawStringWithShadow("It looks like you meant:", guiLeft+180, guiTop+128, manual.getTextColour());
		}
		for(ManualButton button : buttons)
			button.drawButton(mc, mouseX, mouseY);
		if(tooltip!=null)
			drawHoveringText(tooltip, mouseX, mouseY, tooltipFont);
		GL11.glPopMatrix();
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glColor4f(1, 1, 1, 1);
	}
	/** The colours are those at the top and at the bottom */
	public void drawGradient(int x, int y, int w, int h, int top, int bottom)
	{
		drawGradientRect(x, y, x+w, y+h, top, bottom);
	}
	private void drawBook()
	{
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		ManualUtils.bindTexture(manual.texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, X_SIZE, Y_SIZE);
		if(searchField==null)
			return;
		int textWidth = searchField.getText().length()*6;
		if(textWidth>20)
			drawTexturedModalRect(guiLeft+166, guiTop+74, 136+(120-textWidth), 238, textWidth, 18);
		if(!suggestionList.visible)
			return;
		int h = suggestionList.getHeight();
		int w = 76;
		int left = guiLeft+174;
		int top = guiTop+116;
		drawTexturedModalRect(left, guiTop+100, 214, 212, 16, 26);
		drawTexturedModalRect(left, top, 230, 212, 16, 16);
		drawTexturedModalRect(left, top+16+h, 230, 228, 16, 10);
		drawTexturedModalRect(left+16+w, top, 246, 212, 10, 16);
		drawTexturedModalRect(left+16+w, top+16+h, 246, 228, 10, 10);
		for(int hh = 0; hh<h; hh++)
		{
			drawTexturedModalRect(left, top+16+hh, 230, 228, 16, 1);
			for(int ww = 0; ww<w; ww++)
				drawTexturedModalRect(left+16+ww, top+16+hh, 246, 228, 1, 1);
			drawTexturedModalRect(left+16+w, top+16+hh, 246, 228, 10, 1);
		}
		for(int ww = 0; ww<w; ww++)
		{
			drawTexturedModalRect(left+16+ww, top, 246, 212, 1, 16);
			drawTexturedModalRect(left+16+ww, top+16+h, 246, 228, 1, 10);
		}
	}
	private void drawCentered(String s, int y, int colour, boolean shadow)
	{
		FontRenderer font = manual.fontRenderer;
		font.drawString(s, (int)Math.floor(guiLeft+X_SIZE/2-font.getStringWidth(s)/2.), (int)Math.floor(guiTop+y-font.FONT_HEIGHT/2.), colour, shadow);
		//The text leaves its colour behind
		GL11.glColor4f(1, 1, 1, 1);
	}

	private boolean isOverPrevious(int mouseX, int mouseY)
	{
		return page>0&&isOverArrow(mouseX-guiLeft-32, mouseY);
	}
	private boolean isOverNext(int mouseX, int mouseY)
	{
		return page<currentNode.getLeafData().getPageCount()-1&&isOverArrow(mouseX-guiLeft-135, mouseY);
	}
	private boolean isOverArrow(int x, int mouseY)
	{
		int y = mouseY-guiTop-179;
		return x>0&&x<17&&y>0&&y<10;
	}

	@Override
	public void handleMouseInput()
	{
		super.handleMouseInput();
		int wheel = Integer.signum(Mouse.getEventDWheel());
		if(wheel==0)
			return;
		int mouseX = Mouse.getEventX()*width/mc.displayWidth;
		int mouseY = height-Mouse.getEventY()*height/mc.displayHeight-1;
		for(ManualButton button : buttons)
			if(button.isAt(mouseX, mouseY)&&button.onScroll(wheel))
				return;
		if(currentNode.isLeaf())
		{
			int newPage = page-wheel;
			if(newPage>=0&&newPage<currentNode.getLeafData().getPageCount())
				openPage(newPage);
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button)
	{
		if(button==0&&currentNode.isLeaf())
		{
			if(isOverPrevious(mouseX, mouseY))
			{
				openPage(page-1);
				return;
			}
			if(isOverNext(mouseX, mouseY))
			{
				openPage(page+1);
				return;
			}
			ItemStack highlighted = currentNode.getLeafData().getHighlightedStack(page);
			if(highlighted!=null)
			{
				ManualLink link = manual.getManualLink(highlighted);
				if(link!=null)
					link.changePage(this, true);
				return;
			}
		}
		else if(button==1)
		{
			if(searchField!=null&&!searchField.getText().isEmpty())
				fullInit();
			else
				goBack();
			return;
		}
		lastClick = new int[]{mouseX-guiLeft, mouseY-guiTop};
		if(button==0)
			for(ManualButton b : new ArrayList<ManualButton>(buttons))
				if(b.isAt(mouseX, mouseY))
				{
					mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1));
					b.onClick(mouseX, mouseY);
					return;
				}
		if(searchField!=null)
			searchField.mouseClicked(mouseX, mouseY, button);
	}
	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int button)
	{
		if(button>=0)
		{
			lastClick = null;
			lastDrag = null;
		}
	}
	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int button, long time)
	{
		if(lastClick==null||!currentNode.isLeaf())
			return;
		int[] here = {mouseX-guiLeft, mouseY-guiTop};
		if(lastDrag==null)
			lastDrag = here;
		currentNode.getLeafData().mouseDragged(this, guiLeft+32, guiTop+28, lastClick[0], lastClick[1], here[0], here[1], lastDrag[0], lastDrag[1], button);
		lastDrag = here;
	}

	@Override
	protected void keyTyped(char character, int key)
	{
		if(searchField!=null&&searchField.textboxKeyTyped(character, key))
			updateSearch();
		else
			super.keyTyped(character, key);
	}

	private void updateSearch()
	{
		String search = searchField.getText().toLowerCase(Locale.ENGLISH);
		if(search.trim().isEmpty())
		{
			fullInit();
			return;
		}
		List<AbstractNode<String, ManualEntry>> matches = new ArrayList<AbstractNode<String, ManualEntry>>();
		Set<AbstractNode<String, ManualEntry>> others = new LinkedHashSet<AbstractNode<String, ManualEntry>>();
		manual.getAllEntriesAndCategories().filter(manual::showNodeInList).forEach(node -> {
			if(ManualUtils.getTitleForNode(node, manual).toLowerCase(Locale.ENGLISH).contains(search))
				matches.add(node);
			else
				others.add(node);
		});
		List<AbstractNode<String, ManualEntry>> corrections = ManualUtils.getPrimitiveSpellingCorrections(search, others, 4, node -> ManualUtils.getTitleForNode(node, manual));
		for(AbstractNode<String, ManualEntry> node : others)
			if(!corrections.contains(node)&&node.isLeaf()&&node.getLeafData().listForSearch(search))
			{
				matches.add(node);
				corrections.add(node);
				break;
			}
		entryList.setEntries(matches);
		suggestionList.setEntries(corrections);
		suggestionList.visible = !corrections.isEmpty();
	}

	@Override
	public void updateScreen()
	{
		if(searchField!=null)
			searchField.updateCursorCounter();
	}
	@Override
	public void onGuiClosed()
	{
		manual.closeManual();
	}
	@Override
	public boolean doesGuiPauseGame()
	{
		return false;
	}
}
