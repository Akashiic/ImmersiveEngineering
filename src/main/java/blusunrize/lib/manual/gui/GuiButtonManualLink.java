package blusunrize.lib.manual.gui;

import blusunrize.lib.manual.ManualInstance.ManualLink;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.EnumChatFormatting;

import java.util.List;

/** A word of a link in the text. The words of one link light up together */
public class GuiButtonManualLink extends ManualButton
{
	private final ManualScreen gui;
	private final ManualLink link;
	public List<GuiButtonManualLink> otherParts = ImmutableList.of();

	/** @param link null if the link leads nowhere */
	public GuiButtonManualLink(ManualScreen gui, int x, int y, int w, int h, ManualLink link, String text)
	{
		super(x, y, w, h, gui.getManual().improveReadability()?EnumChatFormatting.BOLD+text: text, () -> {
			if(link!=null)
				link.changePage(gui, true);
		});
		this.gui = gui;
		this.link = link;
	}

	@Override
	protected void draw(boolean hovered, int mouseX, int mouseY)
	{
		if(!hovered)
			return;
		for(GuiButtonManualLink part : otherParts)
			gui.getManual().fontRenderer.drawString(part.displayString, part.xPosition, part.yPosition, gui.getManual().getHighlightColour());
		gui.showTooltip(ImmutableList.of(link!=null?gui.getManual().formatLink(link): "Invalid link"));
	}
}
