package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.api.tool.ToolboxHandler;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityToolbox;
import blusunrize.immersiveengineering.common.gui.ContainerToolbox;
import blusunrize.immersiveengineering.common.util.Lib;

public class GuiToolbox extends GuiMachine<TileEntityToolbox>
{
	public GuiToolbox(ContainerToolbox container)
	{
		super(container, "toolbox");
		ySize = 238;
	}
	@Override
	protected void drawMainTexture()
	{
		drawTexturedModalRect(guiLeft, guiTop-17, 0, 0, 176, ySize+17);
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		for(int i=0; i<TileEntityToolbox.SLOTS; i++)
		{
			Slot slot = inventorySlots.getSlot(i);
			if(!slot.getHasStack() && isMouseIn(mouseX, mouseY, slot.xDisplayPosition, slot.yDisplayPosition, 16, 16))
				tooltip.add(EnumChatFormatting.GRAY+StatCollector.translateToLocal(Lib.CANON_DESC+"info.toolbox."+ToolboxHandler.ToolboxCategory.ofSlot(i).name));
		}
	}
}
