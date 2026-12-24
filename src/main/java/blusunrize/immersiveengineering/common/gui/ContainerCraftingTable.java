package blusunrize.immersiveengineering.common.gui;

import invtweaks.api.container.ChestContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityCraftingTable;

@ChestContainer
public class ContainerCraftingTable extends ContainerMachine<TileEntityCraftingTable>
{
	private static final int FIRST_STORAGE = 1+TileEntityCraftingTable.GRID;

	private final EntityPlayer player;
	private final Grid grid;
	private final InventoryCraftResult result = new InventoryCraftResult();
	private final ItemStack[] lastGrid = new ItemStack[TileEntityCraftingTable.GRID];

	public ContainerCraftingTable(InventoryPlayer inventory, TileEntityCraftingTable table)
	{
		super(table);
		player = inventory.player;
		grid = new Grid(table);
		addSlotToContainer(new SlotCrafting(player, grid, result, 0, 124, 35));
		for(int i=0; i<TileEntityCraftingTable.GRID; i++)
			addSlotToContainer(new Slot(grid, i, 30+i%3*18, 17+i/3*18));
		for(int i=0; i<TileEntityCraftingTable.STORAGE; i++)
			addSlotToContainer(new Slot(table.inventory, i, 8+i%9*18, 79+i/9*18));
		addPlayerSlots(inventory, 8, 129);
		updateResult();
	}

	/** The grid of vanilla recipes, but with the items in the table */
	private class Grid extends InventoryCrafting
	{
		private final TileEntityCraftingTable table;

		private Grid(TileEntityCraftingTable table)
		{
			super(ContainerCraftingTable.this, 3, 3);
			this.table = table;
		}
		@Override
		public ItemStack getStackInSlot(int slot)
		{
			return slot<0 || slot>=TileEntityCraftingTable.GRID?null: table.inventory.stacks[TileEntityCraftingTable.STORAGE+slot];
		}
		@Override
		public ItemStack getStackInSlotOnClosing(int slot)
		{
			return table.inventory.getStackInSlotOnClosing(TileEntityCraftingTable.STORAGE+slot);
		}
		@Override
		public ItemStack decrStackSize(int slot, int amount)
		{
			ItemStack taken = table.inventory.decrStackSize(TileEntityCraftingTable.STORAGE+slot, amount);
			if(taken!=null)
				onCraftMatrixChanged(this);
			return taken;
		}
		@Override
		public void setInventorySlotContents(int slot, ItemStack stack)
		{
			table.inventory.setInventorySlotContents(TileEntityCraftingTable.STORAGE+slot, stack);
			onCraftMatrixChanged(this);
		}
		@Override
		public void markDirty()
		{
			table.markDirty();
		}
	}

	private void updateResult()
	{
		for(int i=0; i<lastGrid.length; i++)
			lastGrid[i] = ItemStack.copyItemStack(grid.getStackInSlot(i));
		result.setInventorySlotContents(0, CraftingManager.getInstance().findMatchingRecipe(grid, player.worldObj));
	}
	@Override
	public void onCraftMatrixChanged(IInventory inventory)
	{
		updateResult();
		super.onCraftMatrixChanged(inventory);
	}
	/** Someone else may use the same table */
	@Override
	public void detectAndSendChanges()
	{
		for(int i=0; i<lastGrid.length; i++)
			if(!ItemStack.areItemStacksEqual(lastGrid[i], grid.getStackInSlot(i)))
			{
				updateResult();
				break;
			}
		super.detectAndSendChanges();
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		if(index!=0)
			return super.transferStackInSlot(player, index);
		Slot slot = (Slot)inventorySlots.get(0);
		if(!slot.getHasStack())
			return null;
		ItemStack stack = slot.getStack();
		ItemStack before = stack.copy();
		if(!mergeItemStack(stack, FIRST_STORAGE, FIRST_STORAGE+36, true))
			return null;
		slot.onSlotChange(stack, before);
		if(stack.stackSize==0)
			slot.putStack(null);
		else
			slot.onSlotChanged();
		if(stack.stackSize==before.stackSize)
			return null;
		slot.onPickupFromSlot(player, stack);
		return before;
	}
	@Override
	public boolean func_94530_a(ItemStack stack, Slot slot)
	{
		return slot.inventory!=result && super.func_94530_a(stack, slot);
	}
}
