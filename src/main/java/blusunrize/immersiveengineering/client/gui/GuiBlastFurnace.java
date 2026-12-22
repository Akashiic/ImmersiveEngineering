package blusunrize.immersiveengineering.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityBlastFurnace;
import blusunrize.immersiveengineering.common.gui.ContainerBlastFurnace;

public class GuiBlastFurnace extends GuiMachine<TileEntityBlastFurnace>
{
	public GuiBlastFurnace(InventoryPlayer player, TileEntityBlastFurnace machine)
	{
		super(new ContainerBlastFurnace(player, machine), "blast_furnace");
	}
	@Override
	protected void drawBackground()
	{
		drawFlameAndArrow(machine.furnace, 76);
	}

	/** With the preheaters */
	public static class Advanced extends GuiBlastFurnace
	{
		public Advanced(InventoryPlayer player, TileEntityBlastFurnace machine)
		{
			super(player, machine);
			xSize = 210;
		}
		@Override
		protected int getTextureWidth()
		{
			return 176;
		}
		@Override
		protected void drawBackground()
		{
			drawTexturedModalRect(guiLeft+140, guiTop+11, 176, 32, 70, 46);
			for(int i=0; i<2; i++)
				if(machine.isHeated(i))
					drawTexturedModalRect(guiLeft+182, guiTop+27+i*12, 200, 22, 10, 10);
			super.drawBackground();
		}
		@Override
		protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
		{
			String title = StatCollector.translateToLocal("gui.immersiveengineering.blast_furnace.preheaters");
			fontRendererObj.drawStringWithShadow(title, 175-fontRendererObj.getStringWidth(title)/2, 18, 0xaeaeae);
			fontRendererObj.drawStringWithShadow(StatCollector.translateToLocal("gui.immersiveengineering.left"), 154, 28, 0xaeaeae);
			fontRendererObj.drawStringWithShadow(StatCollector.translateToLocal("gui.immersiveengineering.right"), 154, 40, 0xaeaeae);
		}
	}
}
