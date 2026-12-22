package blusunrize.immersiveengineering.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityLogicUnit;
import blusunrize.immersiveengineering.common.gui.ContainerLogicUnit;

public class GuiLogicUnit extends GuiMachine<TileEntityLogicUnit>
{
	public GuiLogicUnit(InventoryPlayer player, TileEntityLogicUnit unit)
	{
		super(new ContainerLogicUnit(player, unit), "logic_unit");
	}
	/** The numbers are behind the circuits */
	@Override
	protected void drawBackground()
	{
		for(int i=0; i<TileEntityLogicUnit.SLOTS; i++)
			drawCenteredString(fontRendererObj, Integer.toString(i+1), guiLeft+52+i%5*18, guiTop+23+i/5*18, 0x808080);
		GL11.glColor4f(1, 1, 1, 1);
		bindTexture();
	}
	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
	{
	}
}
