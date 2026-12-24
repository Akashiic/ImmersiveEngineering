package blusunrize.immersiveengineering.common.crafting;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.common.IEContent;

/** Turns a bag into two of the next lower rarity */
public class RecipeShaderBags implements IRecipe
{
	@Override
	public boolean matches(InventoryCrafting inv, World world)
	{
		return getCraftingResult(inv)!=null;
	}
	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv)
	{
		ItemStack bag = null;
		for(int i = 0; i < inv.getSizeInventory(); i++)
		{
			ItemStack stack = inv.getStackInSlot(i);
			if(stack==null)
				continue;
			if(bag!=null||stack.getItem()!=IEContent.itemShaderBag)
				return null;
			bag = stack;
		}
		EnumRarity next = bag==null?null: ShaderRegistry.getLowerRarity(bag.getRarity());
		if(next==null)
			return null;
		ItemStack result = ShaderRegistry.makeShaderBag(next);
		result.stackSize = 2;
		return result;
	}
	@Override
	public int getRecipeSize()
	{
		return 1;
	}
	@Override
	public ItemStack getRecipeOutput()
	{
		return new ItemStack(IEContent.itemShaderBag, 2);
	}
}
