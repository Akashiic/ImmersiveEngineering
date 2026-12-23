package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityFluidSorter;
import blusunrize.immersiveengineering.common.gui.ContainerFluidSorter;
import blusunrize.immersiveengineering.common.gui.ContainerSorter;
import blusunrize.immersiveengineering.common.util.Utils;

public class GuiFluidSorter extends GuiMachine<TileEntityFluidSorter>
{
	public GuiFluidSorter(InventoryPlayer player, TileEntityFluidSorter sorter)
	{
		super(new ContainerFluidSorter(player, sorter), "sorter");
		ySize = 244;
	}
	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		for(int i=0; i<6; i++)
		{
			int side = i;
			buttonList.add(new SpriteButton(i, GuiSorter.getButtonX(side, 1), GuiSorter.getButtonY(side), 18, 18, () -> getSprite(side), () -> getSprite(side)));
		}
	}
	private String getSprite(int side)
	{
		return machine.considersNBT[side]?"sorter/components": "sorter/no_components";
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		NBTTagCompound message = new NBTTagCompound();
		message.setInteger("side", button.id);
		message.setBoolean("useNBT", !machine.considersNBT[button.id]);
		sendToServer(message);
	}
	private int getSlot(int mouseX, int mouseY)
	{
		for(int i=0; i<machine.filters.length; i++)
			if(isMouseIn(mouseX, mouseY, getX(i), getY(i), 16, 16))
				return i;
		return -1;
	}
	private static int getX(int slot)
	{
		return ContainerSorter.getX(slot/TileEntityFluidSorter.FILTERS, slot%TileEntityFluidSorter.FILTERS);
	}
	private static int getY(int slot)
	{
		return ContainerSorter.getY(slot/TileEntityFluidSorter.FILTERS, slot%TileEntityFluidSorter.FILTERS);
	}
	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button)
	{
		super.mouseClicked(mouseX, mouseY, button);
		setFilter(mouseX, mouseY, Utils.getFluidFromItemStack(mc.thePlayer.inventory.getItemStack()));
	}
	/**
	 * @param fluid null for none
	 * @return whether there is a filter
	 */
	public boolean setFilter(int mouseX, int mouseY, FluidStack fluid)
	{
		int slot = getSlot(mouseX, mouseY);
		if(slot<0)
			return false;
		NBTTagCompound message = new NBTTagCompound();
		message.setInteger("slot", slot);
		if(fluid!=null)
			message.setTag("filter", fluid.writeToNBT(new NBTTagCompound()));
		sendToServer(message);
		return true;
	}
	@Override
	protected void drawBackground()
	{
		for(int i=0; i<machine.filters.length; i++)
			if(machine.filters[i]!=null && machine.filters[i].getFluid()!=null)
				ClientUtils.drawRepeatedFluidIcon(machine.filters[i], guiLeft+getX(i), guiTop+getY(i), 16, 16);
		GL11.glColor4f(1, 1, 1, 1);
		drawSideNames();
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		for(int side=0; side<6; side++)
			if(isMouseIn(mouseX, mouseY, GuiSorter.getButtonX(side, 1), GuiSorter.getButtonY(side), 18, 18))
				GuiSorter.addSettingTooltip("fluid_components", tooltip);
		int slot = getSlot(mouseX, mouseY);
		if(slot>=0 && machine.filters[slot]!=null)
			addFluidTooltip(machine.filters[slot], -1, tooltip);
	}
}
