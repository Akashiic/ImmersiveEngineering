package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import org.lwjgl.input.Mouse;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntitySorter;
import blusunrize.immersiveengineering.common.gui.ContainerMachine;
import blusunrize.immersiveengineering.common.gui.ContainerSorter;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.inventory.ItemFilter;

public class GuiSorter extends GuiMachine<TileEntitySorter>
{
	private static final String FILTER = Lib.CANON_DESC+"info.filter.";
	private static final String[] SETTINGS = {"tag", "damage", "components"};

	public GuiSorter(InventoryPlayer player, TileEntitySorter sorter)
	{
		super(new ContainerSorter(player, sorter), "sorter");
		ySize = 244;
	}
	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		for(int i=0; i<18; i++)
		{
			int side = i/3, setting = i%3;
			buttonList.add(new SpriteButton(i, getButtonX(side, setting), getButtonY(side), 18, 18, () -> getSprite(side, setting), () -> getSprite(side, setting)));
		}
	}
	static int getButtonX(int side, int setting)
	{
		return 3+side/2*58+setting*18;
	}
	static int getButtonY(int side)
	{
		return 3+side%2*76;
	}
	private boolean isOn(int side, int setting)
	{
		ItemFilter filter = machine.sides[side];
		return setting==0?filter.allowTags: setting==1?filter.ignoreDamage: filter.considerNBT;
	}
	private String getSprite(int side, int setting)
	{
		return "sorter/"+(isOn(side, setting)?"": "no_")+(setting==0?"tags": SETTINGS[setting]);
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		int side = button.id/3;
		ItemFilter filter = new ItemFilter();
		filter.load(machine.sides[side].save());
		if(button.id%3==0)
			filter.allowTags = !filter.allowTags;
		else if(button.id%3==1)
			filter.ignoreDamage = !filter.ignoreDamage;
		else
			filter.considerNBT = !filter.considerNBT;
		NBTTagCompound message = new NBTTagCompound();
		message.setInteger("side", side);
		message.setByte("config", filter.save());
		sendToServer(message);
	}
	@Override
	protected void drawBackground()
	{
		drawSideNames();
	}
	static void addSettingTooltip(String key, List<String> tooltip)
	{
		for(String line : StatCollector.translateToLocal(FILTER+key).split("<br>"))
			tooltip.add(tooltip.isEmpty()?line: EnumChatFormatting.GRAY+line);
	}
	/** @return the slot under the mouse if its side compares tags, or -1 */
	private int getTagSlot(int mouseX, int mouseY)
	{
		if(mc.thePlayer.inventory.getItemStack()!=null)
			return -1;
		for(int i=0; i<((ContainerMachine<?>)inventorySlots).getOwnSlots(); i++)
		{
			Slot slot = inventorySlots.getSlot(i);
			if(slot instanceof IESlot.Ghost && slot.getHasStack() && machine.sides[i/TileEntitySorter.FILTERS].allowTags
					&& isMouseIn(mouseX, mouseY, slot.xDisplayPosition, slot.yDisplayPosition, 16, 16))
				return i;
		}
		return -1;
	}
	@Override
	protected void renderToolTip(ItemStack stack, int mouseX, int mouseY)
	{
		if(getTagSlot(mouseX, mouseY)<0)
			super.renderToolTip(stack, mouseX, mouseY);
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		for(int i=0; i<18; i++)
			if(isMouseIn(mouseX, mouseY, getButtonX(i/3, i%3), getButtonY(i/3), 18, 18))
				addSettingTooltip(SETTINGS[i%3], tooltip);
		int slot = getTagSlot(mouseX, mouseY);
		if(slot<0)
			return;
		ItemStack stack = inventorySlots.getSlot(slot).getStack();
		tooltip.add(stack.getRarity().rarityColor+(stack.hasDisplayName()?EnumChatFormatting.ITALIC.toString(): "")+stack.getDisplayName());
		List<String> tags = ItemFilter.getTags(stack);
		tooltip.add(StatCollector.translateToLocal(FILTER+"tag."+(tags.isEmpty()?"none_available": "selected_scroll")));
		for(String tag : tags)
			if(tag.equals(machine.tags[slot]))
				tooltip.add(EnumChatFormatting.GRAY+" -> "+ItemFilter.getTagName(tag));
			else
				tooltip.add(EnumChatFormatting.DARK_GRAY+" > "+ItemFilter.getTagName(tag));
	}
	@Override
	public void handleMouseInput()
	{
		super.handleMouseInput();
		int wheel = Mouse.getEventDWheel();
		if(wheel==0)
			return;
		int slot = getTagSlot(Mouse.getEventX()*width/mc.displayWidth, height-Mouse.getEventY()*height/mc.displayHeight-1);
		if(slot<0)
			return;
		List<String> tags = ItemFilter.getTags(inventorySlots.getSlot(slot).getStack());
		if(tags.isEmpty())
			return;
		int index = machine.tags[slot]==null?wheel<0?-1: 0: tags.indexOf(machine.tags[slot]);
		String tag = tags.get(Math.floorMod(index+(wheel<0?1: -1), tags.size()));
		machine.tags[slot] = tag;
		NBTTagCompound message = new NBTTagCompound();
		message.setInteger("slot", slot);
		message.setString("tag", tag);
		sendToServer(message);
	}
}
