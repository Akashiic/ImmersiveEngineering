package blusunrize.immersiveengineering.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityCraftingTable;
import blusunrize.immersiveengineering.common.gui.ContainerCraftingTable;

public class GuiCraftingTable extends GuiMachine<TileEntityCraftingTable>
{
	public GuiCraftingTable(InventoryPlayer player, TileEntityCraftingTable table)
	{
		super(new ContainerCraftingTable(player, table), "craftingtable");
		ySize = 210;
	}
	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
	{
		super.drawGuiContainerForegroundLayer(mouseX, mouseY);
		fontRendererObj.drawStringWithShadow(new ItemStack(machine.getBlockType()).getDisplayName(), 8, 6, ORANGE);
	}
}
