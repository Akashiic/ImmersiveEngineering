package blusunrize.immersiveengineering.common.gui;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;

/** What can be made with a blueprint and the items in a workbench */
public class BlueprintInventory extends InventoryBasic
{
	private final BlueprintCraftingRecipe[] recipes;

	public BlueprintInventory(BlueprintCraftingRecipe[] recipes)
	{
		super("", false, recipes.length);
		this.recipes = recipes;
	}
	/** It is all or nothing */
	@Override
	public ItemStack decrStackSize(int slot, int amount)
	{
		return super.decrStackSize(slot, 64);
	}
	private static ItemStack[] getInputs(IInventory workbench)
	{
		ItemStack[] inputs = new ItemStack[TileEntityModWorkbench.INPUTS];
		for(int i=0; i<inputs.length; i++)
			inputs[i] = workbench.getStackInSlot(i+1);
		return inputs;
	}
	public void updateOutputs(IInventory workbench)
	{
		ItemStack[] inputs = getInputs(workbench);
		for(int i=0; i<recipes.length; i++)
			setInventorySlotContents(i, recipes[i].matchesRecipe(inputs)?recipes[i].output.copy(): null);
	}
	public void reduceInputs(IInventory workbench, BlueprintCraftingRecipe recipe)
	{
		ItemStack[] inputs = getInputs(workbench);
		recipe.consumeInputs(inputs, 1);
		for(int i=0; i<inputs.length; i++)
			workbench.setInventorySlotContents(i+1, inputs[i]);
		updateOutputs(workbench);
	}
}
