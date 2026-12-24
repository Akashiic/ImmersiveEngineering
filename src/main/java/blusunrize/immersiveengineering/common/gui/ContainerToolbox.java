package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.tool.ToolboxHandler;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityToolbox;
import blusunrize.immersiveengineering.common.items.ItemToolbox;

public class ContainerToolbox extends ContainerMachine<TileEntityToolbox>
{
	private static final int[][] SLOTS = {{48, 24}, {30, 42}, {48, 42}, {75, 24}, {93, 24}, {111, 24}, {75, 42}, {93, 42}, {111, 42}, {129, 42}};

	private final InventoryPlayer player;
	/** Where the player holds the toolbox, or -1 for one on the ground */
	private final int held;

	public ContainerToolbox(InventoryPlayer player, TileEntityToolbox toolbox, boolean isHeld)
	{
		super(toolbox);
		this.player = player;
		for(int i=0; i<TileEntityToolbox.SLOTS; i++)
			if(i<SLOTS.length)
				addSlotToContainer(new ToolboxSlot(i, SLOTS[i][0], SLOTS[i][1]));
			else if(i<16)
				addSlotToContainer(new ToolboxSlot(i, 35+(i-10)*18, 77));
			else
				addSlotToContainer(new ToolboxSlot(i, 26+(i-16)*18, 112));
		addPlayerSlots(player, 8, 157);
		held = isHeld?player.currentItem: -1;
	}
	public static ContainerToolbox ofHeld(InventoryPlayer player)
	{
		TileEntityToolbox toolbox = new TileEntityToolbox();
		toolbox.load(player.getCurrentItem());
		return new ContainerToolbox(player, toolbox, true);
	}

	private class ToolboxSlot extends IESlot.Filtered
	{
		private ToolboxSlot(int id, int x, int y)
		{
			super(ContainerToolbox.this, machine.inventory, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack stack)
		{
			return super.isItemValid(stack) && ToolboxHandler.ToolboxCategory.ofSlot(getSlotIndex()).accepts(stack);
		}
	}

	private ItemStack getHeld()
	{
		ItemStack stack = player.getStackInSlot(held);
		return stack!=null && stack.getItem() instanceof ItemToolbox?stack: null;
	}
	@Override
	public boolean canInteractWith(EntityPlayer player)
	{
		return held<0?super.canInteractWith(player): player.inventory.currentItem==held && getHeld()!=null;
	}
	@Override
	public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player)
	{
		if(held>=0 && (slot==ownSlots+27+held || mode==2 && button==held || getHeld()==null))
			return null;
		ItemStack result = super.slotClick(slot, button, mode, player);
		save();
		return result;
	}
	private void save()
	{
		if(held>=0 && !player.player.worldObj.isRemote && getHeld()!=null)
			machine.save(getHeld());
	}
	@Override
	public void onContainerClosed(EntityPlayer player)
	{
		super.onContainerClosed(player);
		save();
	}
}
