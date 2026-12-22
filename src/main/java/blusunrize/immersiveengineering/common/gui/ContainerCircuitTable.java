package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.tool.LogicCircuitHandler.LogicCircuitInstruction;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityCircuitTable;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.items.ItemLogicCircuitBoard;
import blusunrize.immersiveengineering.common.util.Utils;

public class ContainerCircuitTable extends ContainerMachine<TileEntityCircuitTable>
{
	public static final int OUTPUT_SLOT = TileEntityCircuitTable.EDIT_SLOT+1;

	private final IInventory output = new InventoryBasic("", false, 1);
	private LogicCircuitInstruction instruction;
	private String itemName = "";

	public ContainerCircuitTable(InventoryPlayer player, TileEntityCircuitTable table)
	{
		super(table);
		CanonNames names = CanonNames.instance();
		addSlotToContainer(new IESlot.Restricted(this, table.inventory, 0, 8, 14, stack -> stack.isItemEqual(names.item("immersiveengineering:circuit_board"))));
		addSlotToContainer(new IESlot.Restricted(this, table.inventory, 1, 8, 34, stack -> stack.isItemEqual(names.item("immersiveengineering:electron_tube"))));
		addSlotToContainer(new IESlot.Restricted(this, table.inventory, 2, 8, 54, stack -> Utils.compareToOreName(stack, "wireCopper") || Utils.compareToOreName(stack, "wireLead")));
		addSlotToContainer(new IESlot.Restricted(this, table.inventory, TileEntityCircuitTable.EDIT_SLOT, 175, 24, stack -> stack.getItem() instanceof ItemLogicCircuitBoard));
		addSlotToContainer(new IESlot.Output(this, output, 0, 194, 56)
		{
			@Override
			public int getSlotStackLimit()
			{
				return 1;
			}
			@Override
			public void onPickupFromSlot(EntityPlayer player, ItemStack stack)
			{
				consumeInputs();
				super.onPickupFromSlot(player, stack);
			}
		});
		addPlayerSlots(player, 8, 85);
	}
	public void setInstruction(LogicCircuitInstruction instruction, String itemName)
	{
		this.instruction = instruction;
		this.itemName = itemName;
		updateOutput();
	}

	public LogicCircuitInstruction getEditInstruction()
	{
		return ItemLogicCircuitBoard.getInstruction(machine.getStackInSlot(TileEntityCircuitTable.EDIT_SLOT));
	}
	private int getAmount(int slot)
	{
		ItemStack stack = machine.getStackInSlot(slot);
		return stack==null?0: stack.stackSize;
	}
	private boolean canAssemble()
	{
		if(instruction==null || machine.energy.getEnergyStored()<TileEntityCircuitTable.ASSEMBLY_ENERGY)
			return false;
		if(getEditInstruction()==null)
			for(int i=0; i<TileEntityCircuitTable.SLOT_TYPES.length; i++)
				if(getAmount(i)<TileEntityCircuitTable.getIngredientAmount(instruction, i))
					return false;
		return true;
	}
	private void consumeInputs()
	{
		if(instruction==null)
			return;
		machine.energy.extractEnergy(TileEntityCircuitTable.ASSEMBLY_ENERGY, false);
		if(getEditInstruction()!=null)
			machine.decrStackSize(TileEntityCircuitTable.EDIT_SLOT, 1);
		else
			for(int i=0; i<TileEntityCircuitTable.SLOT_TYPES.length; i++)
			{
				int amount = TileEntityCircuitTable.getIngredientAmount(instruction, i);
				if(amount>0)
					machine.decrStackSize(i, amount);
			}
		updateOutput();
	}
	private void updateOutput()
	{
		ItemStack stack = canAssemble()?ItemLogicCircuitBoard.create(instruction): null;
		if(stack!=null && !itemName.isEmpty())
			stack.setStackDisplayName(itemName);
		output.setInventorySlotContents(0, stack);
	}
	@Override
	public void detectAndSendChanges()
	{
		updateOutput();
		super.detectAndSendChanges();
	}
	@Override
	public boolean func_94530_a(ItemStack stack, Slot slot)
	{
		return slot.inventory!=output && super.func_94530_a(stack, slot);
	}
}
