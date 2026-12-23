package blusunrize.immersiveengineering.client.nei;

import java.util.Collections;
import java.util.List;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.client.gui.GuiFluidSorter;
import blusunrize.immersiveengineering.client.gui.GuiMachine;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.network.MessageGhostSlots;
import codechicken.nei.api.INEIGuiAdapter;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/** Items from the panel can be dropped onto filters and patterns */
public class NEIGhostHandler extends INEIGuiAdapter
{
	@Override
	@SuppressWarnings("unchecked")
	public boolean handleDragNDrop(GuiContainer gui, int mouseX, int mouseY, ItemStack dragged, int button)
	{
		if(!(gui instanceof GuiMachine)||dragged==null)
			return false;
		GuiMachine<?> screen = (GuiMachine<?>)gui;
		if(gui instanceof GuiFluidSorter)
		{
			FluidStack fluid = Utils.getFluidFromItemStack(dragged);
			if(fluid==null||!((GuiFluidSorter)gui).setFilter(mouseX, mouseY, fluid))
				return false;
			dragged.stackSize = 0;
			return true;
		}
		for(Slot slot : (List<Slot>)gui.inventorySlots.inventorySlots)
			if(slot instanceof IESlot.Ghost&&screen.isMouseIn(mouseX, mouseY, slot.xDisplayPosition, slot.yDisplayPosition, 16, 16))
			{
				ImmersiveEngineering.packetHandler.sendToServer(new MessageGhostSlots(Collections.singletonMap(slot.slotNumber, Utils.copyStackWithAmount(dragged, 1))));
				dragged.stackSize = 0;
				return true;
			}
		return false;
	}
}
