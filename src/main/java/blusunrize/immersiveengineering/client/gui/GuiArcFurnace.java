package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityArcFurnace;
import blusunrize.immersiveengineering.common.gui.ContainerArcFurnace;
import blusunrize.immersiveengineering.common.util.Lib;

public class GuiArcFurnace extends GuiMachine<TileEntityArcFurnace>
{
	private static final int MAX_SPLITS = 12;

	private final TileEntityArcFurnace machine;
	private GuiButton distribute;

	public GuiArcFurnace(InventoryPlayer player, TileEntityArcFurnace machine)
	{
		super(new ContainerArcFurnace(player, machine), "arc_furnace");
		this.machine = machine;
		this.ySize = 207;
		addEnergy(machine.energyStorage, 157, 22);
	}
	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		buttonList.clear();
		buttonList.add(distribute = new SpriteButton(0, 10, 10, 16, 16, () -> "arc_furnace/distribute", () -> "arc_furnace/distribute_hover"));
	}
	@Override
	protected int getInventoryLabelY()
	{
		return 116;
	}
	private boolean isCarrying()
	{
		return mc.thePlayer.inventory.getItemStack()!=null;
	}

	/** Halves the largest stack into an empty slot until there is none of either */
	@Override
	protected void actionPerformed(GuiButton button)
	{
		if(isCarrying())
			return;
		for(int split=0; split<MAX_SPLITS; split++)
		{
			Slot largest = null, empty = null;
			for(int i=0; i<TileEntityArcFurnace.INPUTS; i++)
			{
				Slot slot = inventorySlots.getSlot(i);
				ItemStack stack = slot.getStack();
				if(stack==null)
					empty = empty==null?slot: empty;
				else if(stack.stackSize>1&&(largest==null||stack.stackSize>largest.getStack().stackSize))
					largest = slot;
			}
			if(largest==null||empty==null)
				return;
			handleMouseClick(largest, largest.slotNumber, 1, 0);
			handleMouseClick(empty, empty.slotNumber, 0, 0);
		}
	}

	@Override
	protected void drawBackground()
	{
		for(int i=0; i+1<machine.progress.length; i += 2)
		{
			int slot = machine.progress[i], height = machine.progress[i+1];
			drawSprite("arc_furnace/progress", guiLeft+27+slot%3*21, guiTop+34+slot/3*18+16-height, 0, 16-height, 2, height, 3, 16);
		}
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		if(distribute.func_146115_a()&&!isCarrying())
			tooltip.add(StatCollector.translateToLocal(Lib.GUI_CONFIG+"arcfurnace.distribute"));
	}

	/** Adds how far an input is to its tooltip */
	public void addProgress(ItemStack stack, List<String> tooltip)
	{
		Slot hovered = ReflectionHelper.getPrivateValue(GuiContainer.class, this, "theSlot", "field_147006_u");
		if(hovered==null||tooltip.isEmpty()||hovered.getStack()!=stack)
			return;
		for(int i=0; 2*i<machine.progress.length&&i<machine.progressInDetail.length; i++)
			if(machine.progress[2*i]==hovered.slotNumber)
			{
				tooltip.set(0, tooltip.get(0)+EnumChatFormatting.GRAY+String.format(" %02d%%", Math.round(machine.progressInDetail[i]/10f)));
				return;
			}
	}
}
