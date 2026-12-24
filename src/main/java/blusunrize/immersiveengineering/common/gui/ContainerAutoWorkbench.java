package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;

public class ContainerAutoWorkbench extends ContainerMachine<TileEntityAutoWorkbench>
{
	public ContainerAutoWorkbench(InventoryPlayer player, TileEntityAutoWorkbench machine)
	{
		super(machine);
		addSlotToContainer(new IESlot.Filtered(this, machine.inventory, TileEntityAutoWorkbench.BLUEPRINT_SLOT, 102, 69)
		{
			@Override
			public int getSlotStackLimit()
			{
				return 1;
			}
		});
		for(int i=0; i<TileEntityAutoWorkbench.NUM_INPUT_SLOTS; i++)
			addSlotToContainer(new Slot(machine.inventory, TileEntityAutoWorkbench.FIRST_INPUT_SLOT+i, 7+i%4*18, 24+i/4*18));
		addPlayerSlots(player, 8, 103);
	}
	@Override
	protected boolean moveIn(ItemStack stack)
	{
		//Blueprints only go to their own slot
		if(stack.getItem() instanceof ItemEngineersBlueprint)
			return !getSlot(TileEntityAutoWorkbench.BLUEPRINT_SLOT).getHasStack()&&super.moveIn(stack);
		return super.moveIn(stack);
	}
}
