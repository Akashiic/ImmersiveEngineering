package blusunrize.immersiveengineering.common.gui;

import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.tool.IConfigurableTool;
import blusunrize.immersiveengineering.api.tool.IUpgradeableTool;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;

/** Which slots there are depends on the tool or blueprint in the first one */
public class ContainerModWorkbench extends ContainerMachine<TileEntityModWorkbench> implements IESlot.ToolContainer
{
	/** The slots of the player always have to come after so many others, so that both sides mean the same ones */
	private static final int DYNAMIC_SLOTS = 36;
	public static final int OUTPUTS_PER_PAGE = 9;
	public static final int BUTTON_BACK = 1;
	public static final int BUTTON_FORWARD = 2;
	private static final int HIDDEN = -2000;

	private final InventoryPlayer player;
	public InventoryStorageItem toolInv;
	private BlueprintInventory outputs;
	private int pages = 1;
	private int page = 0;

	public ContainerModWorkbench(InventoryPlayer player, TileEntityModWorkbench workbench)
	{
		super(workbench);
		this.player = player;
		rebindSlots();
	}

	@Override
	public void rebindSlots()
	{
		inventorySlots.clear();
		inventoryItemStacks.clear();
		toolInv = null;
		outputs = null;
		pages = 1;
		page = 0;
		addSlotToContainer(new IESlot.ModWorkbench(this, machine.inventory, 0, 24, 22));
		ItemStack stack = machine.getTool();
		Item tool = stack==null?null: stack.getItem();
		if(tool instanceof IUpgradeableTool)
		{
			toolInv = new InventoryStorageItem(this, stack);
			toolInv.stackList = ((IUpgradeableTool)tool).getContainedItems(stack);
			Slot[] slots = ((IUpgradeableTool)tool).getWorkbenchSlots(this, stack, toolInv);
			if(slots!=null)
				for(Slot slot : slots)
					addSlotToContainer(slot);
		}
		else if(!(tool instanceof IConfigurableTool||tool instanceof IShaderEquipableItem))
		{
			if(tool instanceof ItemEngineersBlueprint)
			{
				BlueprintCraftingRecipe[] recipes = ItemEngineersBlueprint.getRecipes(stack);
				outputs = new BlueprintInventory(recipes);
				pages = recipes.length/OUTPUTS_PER_PAGE+1;
				for(int i=0; i<recipes.length; i++)
					addSlotToContainer(new IESlot.BlueprintOutput(this, outputs, machine.inventory, i, 0, 0, recipes[i]));
				showPage();
			}
			for(int i=0; i<TileEntityModWorkbench.INPUTS; i++)
				addSlotToContainer(new IESlot.BlueprintInput(this, machine.inventory, outputs, i+1, 74+i%2*18, 21+i/2*18));
			if(outputs!=null)
				outputs.updateOutputs(machine.inventory);
		}
		if(tool instanceof IShaderEquipableItem)
			addSlotToContainer(new IESlot.Shader(this, new ShaderInventory(this, stack), 0, 130, 32, stack));
		while(inventorySlots.size()<DYNAMIC_SLOTS)
			addSlotToContainer(new IESlot.AlwaysEmpty(this, HIDDEN, HIDDEN));
		addPlayerSlots(player, 8, 87);
	}

	public int getPages()
	{
		return pages;
	}
	public boolean isOnPage(int recipe)
	{
		return recipe/OUTPUTS_PER_PAGE==page;
	}
	/** Slots can not be hidden, so those of other pages are moved out of sight */
	private void showPage()
	{
		for(Object o : inventorySlots)
			if(o instanceof IESlot.BlueprintOutput)
			{
				Slot slot = (Slot)o;
				int i = slot.getSlotIndex();
				slot.xDisplayPosition = isOnPage(i)?118+i%3*18: HIDDEN;
				slot.yDisplayPosition = isOnPage(i)?21+i%OUTPUTS_PER_PAGE/3*18: HIDDEN;
			}
	}
	@Override
	public boolean enchantItem(EntityPlayer player, int button)
	{
		page = Math.floorMod(page+(button==BUTTON_BACK?-1: 1), pages);
		showPage();
		return true;
	}

	@Override
	public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player)
	{
		ItemStack result = super.slotClick(slot, button, mode, player);
		machine.markDirty();
		return result;
	}
	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		Slot slot = (Slot)inventorySlots.get(index);
		if(slot==null || !slot.getHasStack())
			return null;
		if(slot instanceof IESlot.BlueprintOutput)
			return craft(player, slot);
		if(index<ownSlots)
			return slot.canTakeStack(player)?super.transferStackInSlot(player, index): null;
		ItemStack stack = slot.getStack();
		ItemStack before = stack.copy();
		//The slots change with the tool, so the stack is not touched after that
		boolean moved = moveIn(stack, 0, 1);
		if(stack.stackSize>0)
			moved |= moveIn(stack, 1, ownSlots);
		if(!moved)
			return null;
		if(stack.stackSize==0)
			slot.putStack(null);
		else
			slot.onSlotChanged();
		return before;
	}
	private ItemStack craft(EntityPlayer player, Slot slot)
	{
		ItemStack made = slot.getStack().copy();
		ItemStack rest = made.copy();
		if(!mergeItemStack(rest, ownSlots, inventorySlots.size(), true))
			return null;
		slot.putStack(null);
		slot.onPickupFromSlot(player, made);
		if(rest.stackSize>0)
			player.dropPlayerItemWithRandomChoice(rest, false);
		return made;
	}
	/** Outputs are not collected by a double click */
	@Override
	public boolean func_94530_a(ItemStack stack, Slot slot)
	{
		return slot.inventory!=outputs && super.func_94530_a(stack, slot);
	}
}
