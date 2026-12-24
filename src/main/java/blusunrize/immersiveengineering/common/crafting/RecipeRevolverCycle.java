package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/** Those who have several special revolvers get the next one by crafting it again */
public class RecipeRevolverCycle implements IRecipe
{
	@Override
	public boolean matches(InventoryCrafting inv, World world)
	{
		return getCraftingResult(inv)!=null;
	}
	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv)
	{
		ItemStack revolver = null;
		for(int i = 0; i < inv.getSizeInventory(); i++)
		{
			ItemStack stack = inv.getStackInSlot(i);
			if(stack==null)
				continue;
			if(revolver!=null||stack.getItem()!=IEContent.itemRevolver)
				return null;
			revolver = stack;
		}
		return revolver==null?null: revolver.copy();
	}
	@Override
	public int getRecipeSize()
	{
		return 1;
	}
	@Override
	public ItemStack getRecipeOutput()
	{
		return null;
	}
}
