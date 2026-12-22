package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;
import blusunrize.immersiveengineering.common.gui.ContainerModWorkbench;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;
import blusunrize.immersiveengineering.common.util.Utils;

public class GuiModWorkbench extends GuiMachine<TileEntityModWorkbench>
{
	private final ContainerModWorkbench container;
	private ItemStack shownTool;

	public GuiModWorkbench(InventoryPlayer player, TileEntityModWorkbench workbench)
	{
		super(new ContainerModWorkbench(player, workbench), "workbench");
		container = (ContainerModWorkbench)inventorySlots;
		ySize = 168;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		buttonList.clear();
		shownTool = machine.getTool();
		if(shownTool!=null && shownTool.getItem() instanceof ItemEngineersBlueprint
				&& ItemEngineersBlueprint.getRecipes(shownTool).length>ContainerModWorkbench.OUTPUTS_PER_PAGE)
		{
			buttonList.add(new SpriteButton(ContainerModWorkbench.BUTTON_BACK, 118, 9, 18, 12, () -> "mod_workbench/page_left", () -> "mod_workbench/page_left"));
			buttonList.add(new SpriteButton(ContainerModWorkbench.BUTTON_FORWARD, 154, 9, 18, 12, () -> "mod_workbench/page_right", () -> "mod_workbench/page_right"));
		}
	}
	@Override
	public void updateScreen()
	{
		super.updateScreen();
		if(machine.getTool()!=shownTool)
			initGui();
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		container.enchantItem(mc.thePlayer, button.id);
		mc.playerController.sendEnchantPacket(container.windowId, button.id);
	}

	/** @return the recipe that is shown in place of an item, or null */
	private static BlueprintCraftingRecipe getGhost(Slot slot)
	{
		return slot instanceof IESlot.BlueprintOutput && !slot.getHasStack() && ((IESlot.BlueprintOutput)slot).isOnPage()?((IESlot.BlueprintOutput)slot).recipe: null;
	}
	@Override
	protected void drawBackground()
	{
		for(int i=0; i<container.getOwnSlots(); i++)
		{
			Slot slot = container.getSlot(i);
			if(slot instanceof IESlot.AlwaysEmpty)
				continue;
			int x = guiLeft+slot.xDisplayPosition, y = guiTop+slot.yDisplayPosition;
			drawRect(x-1, y-1, x+16, y, 0x77222222);
			drawRect(x-1, y, x, y+16, 0x77222222);
			drawRect(x, y, x+16, y+16, 0x77444444);
			drawRect(x+16, y, x+17, y+17, 0x77999999);
			drawRect(x, y+16, x+16, y+17, 0x77999999);
			GL11.glColor4f(1, 1, 1, 1);
			BlueprintCraftingRecipe ghost = getGhost(slot);
			if(ghost!=null && ghost.output!=null)
			{
				drawStack(ghost.output, x, y, "");
				shade(x, y, 0xbb333333);
			}
		}
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		for(int i=0; i<container.getOwnSlots(); i++)
		{
			Slot slot = container.getSlot(i);
			BlueprintCraftingRecipe ghost = getGhost(slot);
			if(ghost==null || ghost.output==null || !isMouseIn(mouseX, mouseY, slot.xDisplayPosition, slot.yDisplayPosition, 16, 16))
				continue;
			tooltip.add(ghost.output.getRarity().rarityColor+ghost.output.getDisplayName());
			List<ItemStack> inputs = new ArrayList<ItemStack>();
			for(IngredientStack ingredient : ghost.getItemInputs())
			{
				List<ItemStack> options = ingredient.getSizedStackList();
				if(options.isEmpty())
					continue;
				ItemStack shown = options.get(mc.thePlayer.ticksExisted/10%options.size()).copy();
				ItemStack same = null;
				for(ItemStack input : inputs)
					if(ItemPort.areSame(input, shown))
						same = input;
				if(same!=null)
					same.stackSize += shown.stackSize;
				else
					inputs.add(shown);
			}
			for(ItemStack input : inputs)
				tooltip.add(EnumChatFormatting.GRAY.toString()+input.stackSize+"x "+input.getDisplayName());
		}
	}
}
