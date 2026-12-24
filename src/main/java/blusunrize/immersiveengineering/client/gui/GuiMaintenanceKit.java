package blusunrize.immersiveengineering.client.gui;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.gui.ContainerMaintenanceKit;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.network.MessageMaintenanceKit;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class GuiMaintenanceKit extends GuiContainer
{
	private final ContainerMaintenanceKit container;
	private ItemStack shownTool;

	public GuiMaintenanceKit(InventoryPlayer player)
	{
		super(new ContainerMaintenanceKit(player));
		container = (ContainerMaintenanceKit)inventorySlots;
		xSize = 195;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		buttonList.clear();
		shownTool = container.getTool();
		ToolOptions.add(buttonList, shownTool, guiLeft, guiTop, message -> ImmersiveEngineering.packetHandler.sendToServer(new MessageMaintenanceKit(message)));
	}
	@Override
	public void updateScreen()
	{
		super.updateScreen();
		if(container.getTool()!=shownTool)
			initGui();
	}
	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY)
	{
		GL11.glColor4f(1, 1, 1, 1);
		ClientUtils.bindTexture("immersiveengineering:textures/gui/maintenance_kit.png");
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		for(int i = 0; i < container.getOwnSlots(); i++)
		{
			Slot slot = container.getSlot(i);
			if(!(slot instanceof IESlot.AlwaysEmpty))
				drawSlot(guiLeft+slot.xDisplayPosition, guiTop+slot.yDisplayPosition);
		}
	}
	static void drawSlot(int x, int y)
	{
		drawRect(x-1, y-1, x+16, y, 0x77222222);
		drawRect(x-1, y, x, y+16, 0x77222222);
		drawRect(x, y, x+16, y+16, 0x77444444);
		drawRect(x+16, y, x+17, y+17, 0x77999999);
		drawRect(x, y+16, x+16, y+17, 0x77999999);
		GL11.glColor4f(1, 1, 1, 1);
	}
}
