package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityItemBatcher;
import blusunrize.immersiveengineering.common.gui.ContainerItemBatcher;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;

public class GuiItemBatcher extends GuiMachine<TileEntityItemBatcher>
{
	public GuiItemBatcher(InventoryPlayer player, TileEntityItemBatcher batcher)
	{
		super(new ContainerItemBatcher(player, batcher), "item_batcher");
		ySize = 199;
	}
	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		buttonList.add(new SpriteButton(TileEntityItemBatcher.SLOTS, 7, 92, 18, 18, this::getModeSprite, this::getModeSprite));
		for(int i=0; i<TileEntityItemBatcher.SLOTS; i++)
		{
			int slot = i;
			buttonList.add(new ColourButton(i, 12+i*18, 77, 8, "hud/checkbox", () -> machine.colours[slot]));
		}
	}
	private String getModeSprite()
	{
		return "item_batcher/mode_"+(machine.waitsForAll?"all": "single");
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		NBTTagCompound message = new NBTTagCompound();
		if(button.id==TileEntityItemBatcher.SLOTS)
			message.setBoolean("waitsForAll", !machine.waitsForAll);
		else
		{
			message.setInteger("slot", button.id);
			message.setInteger("colour", (machine.colours[button.id]+1)&15);
		}
		sendToServer(message);
	}
	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
	{
		super.drawGuiContainerForegroundLayer(mouseX, mouseY);
		fontRendererObj.drawStringWithShadow(new ItemStack(machine.getBlockType()).getDisplayName(), 8, 6, ORANGE);
		fontRendererObj.drawStringWithShadow(StatCollector.translateToLocal(Lib.GUI_CONFIG+"item_batcher.filter"), 8, 20, 0xe0e0e0);
		fontRendererObj.drawStringWithShadow(StatCollector.translateToLocal(Lib.GUI_CONFIG+"item_batcher.buffer"), 8, 49, 0xe0e0e0);
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		if(isMouseIn(mouseX, mouseY, 7, 92, 18, 18))
		{
			tooltip.add(StatCollector.translateToLocal(Lib.GUI_CONFIG+"item_batcher.batchmode"));
			tooltip.add(EnumChatFormatting.GRAY+StatCollector.translateToLocal(Lib.GUI_CONFIG+"item_batcher.batchmode."+(machine.waitsForAll?"ALL": "SINGLE")));
		}
		for(int i=0; i<TileEntityItemBatcher.SLOTS; i++)
			if(isMouseIn(mouseX, mouseY, 12+i*18, 77, 8, 8))
			{
				tooltip.add(StatCollector.translateToLocal(Lib.GUI_CONFIG+"item_batcher.redstone_color"));
				tooltip.add(EnumChatFormatting.GRAY+RedstoneChannels.getName(machine.colours[i]));
			}
	}
}
