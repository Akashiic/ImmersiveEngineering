package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityArcFurnace;

public class ContainerArcFurnace extends ContainerMachine<TileEntityArcFurnace>
{
	public ContainerArcFurnace(InventoryPlayer player, TileEntityArcFurnace machine)
	{
		super(machine);
		for(int i=0; i<TileEntityArcFurnace.INPUTS; i++)
			addSlotToContainer(new IESlot.ArcInput(this, machine.inventory, i, 10+i%3*21, 34+i/3*18));
		for(int i=0; i<TileEntityArcFurnace.ADDITIVES; i++)
			addSlotToContainer(new IESlot.ArcAdditive(this, machine.inventory, TileEntityArcFurnace.FIRST_ADDITIVE+i, 114+i%2*18, 34+i/2*18));
		for(int i=0; i<6; i++)
			addSlotToContainer(new IESlot.Output(this, machine.inventory, TileEntityArcFurnace.FIRST_OUTPUT+i, 78+i%3*18, 80+i/3*18));
		addSlotToContainer(new IESlot.Output(this, machine.inventory, TileEntityArcFurnace.SLAG, 132, 98));
		for(int i=0; i<3; i++)
			addSlotToContainer(new IESlot.ArcElectrode(this, machine.inventory, TileEntityArcFurnace.FIRST_ELECTRODE+i, 62+18*i, 10));
		addPlayerSlots(player, 8, 126);
	}
}
