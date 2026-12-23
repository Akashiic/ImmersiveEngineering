package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import blusunrize.immersiveengineering.api.crafting.StonecuttingRecipe;
import blusunrize.immersiveengineering.common.gui.ContainerStonecutter;
import blusunrize.immersiveengineering.common.util.ModernSound;
import blusunrize.immersiveengineering.common.util.compat.EtFuturumWorkstations;

public class GuiStonecutter extends GuiContainer
{
	private static final int COLUMNS = 4, ROWS = 3, WIDTH = 16, HEIGHT = 18;
	private static final int LIST_X = 52, LIST_Y = 14, BAR_X = 119, BAR_Y = 15, BAR_LENGTH = 54, KNOB = 15;

	private final ContainerStonecutter container;
	private List<StonecuttingRecipe> shown;
	private float scrolled;
	private boolean dragging;

	public GuiStonecutter(ContainerStonecutter container)
	{
		super(container);
		this.container = container;
	}

	private int getHiddenRows()
	{
		return Math.max(0, (container.getRecipes().size()+COLUMNS-1)/COLUMNS-ROWS);
	}
	private int getFirst()
	{
		return MathHelper.floor_float(scrolled*getHiddenRows()+.5f)*COLUMNS;
	}
	/** @return the index of the recipe there, or -1 */
	private int getRecipeAt(int mouseX, int mouseY)
	{
		int x = mouseX-guiLeft-LIST_X, y = mouseY-guiTop-LIST_Y;
		if(x < 0||y < 0||x >= COLUMNS*WIDTH||y >= ROWS*HEIGHT)
			return -1;
		int id = getFirst()+x/WIDTH+y/HEIGHT*COLUMNS;
		return id < container.getRecipes().size()?id: -1;
	}

	private static void drawPanel(int x, int y, int width, int height, int fill, int light, int dark)
	{
		drawRect(x, y, x+width, y+height, 0xff000000|fill);
		drawRect(x, y, x+width-1, y+1, 0xff000000|light);
		drawRect(x, y, x+1, y+height-1, 0xff000000|light);
		drawRect(x+1, y+height-1, x+width, y+height, 0xff000000|dark);
		drawRect(x+width-1, y+1, x+width, y+height, 0xff000000|dark);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY)
	{
		if(shown!=container.getRecipes())
		{
			shown = container.getRecipes();
			scrolled = 0;
		}
		drawRect(guiLeft, guiTop, guiLeft+xSize, guiTop+ySize, 0xff000000);
		drawPanel(guiLeft+1, guiTop+1, xSize-2, ySize-2, 0xc6c6c6, 0xffffff, 0x555555);
		for(Object o : container.inventorySlots)
		{
			Slot slot = (Slot)o;
			int border = slot.slotNumber==1?5: 1;
			drawPanel(guiLeft+slot.xDisplayPosition-border, guiTop+slot.yDisplayPosition-border, 16+2*border, 16+2*border, 0x8b8b8b, 0x373737, 0xffffff);
		}
		drawPanel(guiLeft+LIST_X-1, guiTop+LIST_Y, COLUMNS*WIDTH+2, ROWS*HEIGHT+2, 0x8b8b8b, 0x373737, 0xffffff);
		drawPanel(guiLeft+BAR_X-1, guiTop+BAR_Y-1, 14, BAR_LENGTH+2, 0x8b8b8b, 0x373737, 0xffffff);
		boolean scrolls = getHiddenRows() > 0;
		drawPanel(guiLeft+BAR_X, guiTop+BAR_Y+(int)((BAR_LENGTH-KNOB)*scrolled), 12, KNOB, scrolls?0xc6c6c6: 0xa0a0a0, scrolls?0xffffff: 0xb4b4b4, 0x555555);

		int hovered = getRecipeAt(mouseX, mouseY);
		int first = getFirst(), end = Math.min(first+COLUMNS*ROWS, shown.size());
		for(int i = first; i < end; i++)
		{
			int x = guiLeft+LIST_X+(i-first)%COLUMNS*WIDTH, y = guiTop+LIST_Y+1+(i-first)/COLUMNS*HEIGHT;
			boolean selected = i==container.getSelected();
			drawPanel(x, y, WIDTH, HEIGHT, selected?0x7b7b7b: i==hovered?0xb6bfe0: 0xa8a8a8, selected?0x373737: 0xdbdbdb, selected?0xdbdbdb: 0x555555);
		}
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		RenderHelper.enableGUIStandardItemLighting();
		for(int i = first; i < end; i++)
			itemRender.renderItemAndEffectIntoGUI(fontRendererObj, mc.renderEngine, shown.get(i).output, guiLeft+LIST_X+(i-first)%COLUMNS*WIDTH, guiTop+LIST_Y+2+(i-first)/COLUMNS*HEIGHT);
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
	}
	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
	{
		fontRendererObj.drawString(EtFuturumWorkstations.getStonecutterName(), 8, 5, 0x404040);
		fontRendererObj.drawString(I18n.format("container.inventory"), 8, ySize-94, 0x404040);
		int hovered = getRecipeAt(mouseX, mouseY);
		if(hovered >= 0&&mc.thePlayer.inventory.getItemStack()==null)
			renderToolTip(shown.get(hovered).output, mouseX-guiLeft, mouseY-guiTop);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button)
	{
		int clicked = getRecipeAt(mouseX, mouseY);
		int x = mouseX-guiLeft-BAR_X, y = mouseY-guiTop-BAR_Y;
		if(clicked >= 0)
		{
			if(clicked!=container.getSelected()&&container.enchantItem(mc.thePlayer, clicked))
			{
				String sound = ModernSound.STONECUTTER_SELECT.getName();
				mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation(sound), 1));
				mc.playerController.sendEnchantPacket(container.windowId, clicked);
			}
		}
		else if(x >= 0&&x < 12&&y >= 0&&y < BAR_LENGTH)
		{
			dragging = true;
			scrollTo(mouseY);
		}
		else
			super.mouseClicked(mouseX, mouseY, button);
	}
	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int button, long time)
	{
		if(dragging)
			scrollTo(mouseY);
		else
			super.mouseClickMove(mouseX, mouseY, button, time);
	}
	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int button)
	{
		if(button >= 0)
			dragging = false;
		super.mouseMovedOrUp(mouseX, mouseY, button);
	}
	private void scrollTo(int mouseY)
	{
		if(getHiddenRows() > 0)
			scrolled = MathHelper.clamp_float((mouseY-guiTop-BAR_Y-KNOB/2f)/(BAR_LENGTH-KNOB), 0, 1);
	}
	@Override
	public void handleMouseInput()
	{
		super.handleMouseInput();
		int wheel = Mouse.getEventDWheel();
		if(wheel!=0&&getHiddenRows() > 0)
			scrolled = MathHelper.clamp_float(scrolled-Integer.signum(wheel)/(float)getHiddenRows(), 0, 1);
	}
}
