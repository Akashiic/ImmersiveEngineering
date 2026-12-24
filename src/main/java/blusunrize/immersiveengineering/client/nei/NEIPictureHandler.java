package blusunrize.immersiveengineering.client.nei;

import java.awt.Dimension;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.guihook.IContainerTooltipHandler;

import blusunrize.immersiveengineering.client.TooltipPicture;

/** NEI draws tooltips on its own, and has its own way to put pictures there */
public class NEIPictureHandler implements IContainerTooltipHandler
{
	@Override
	public List<String> handleTooltip(GuiContainer gui, int mouseX, int mouseY, List<String> lines)
	{
		return lines;
	}
	@Override
	public List<String> handleItemDisplayName(GuiContainer gui, ItemStack stack, List<String> lines)
	{
		return lines;
	}
	@Override
	public List<String> handleItemTooltip(GuiContainer gui, ItemStack stack, int mouseX, int mouseY, List<String> lines)
	{
		TooltipPicture picture = TooltipPicture.of(stack);
		if(picture!=null&&!lines.isEmpty())
			lines.add(1, GuiDraw.TOOLTIP_HANDLER+GuiDraw.getTipLineId(new GuiDraw.ITooltipLineHandler()
			{
				@Override
				public Dimension getSize()
				{
					return new Dimension(picture.width, picture.height);
				}
				@Override
				public void draw(int x, int y)
				{
					picture.draw(x, y);
				}
			}));
		return lines;
	}
}
