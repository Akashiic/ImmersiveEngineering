package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemBullet;
import blusunrize.immersiveengineering.common.items.bullets.PotionBullet;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipePotionBullet implements IRecipe
{
	@Override
	public boolean matches(InventoryCrafting inv, World world)
	{
		return getCraftingResult(inv)!=null;
	}
	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv)
	{
		ItemStack bullet = null;
		ItemStack potion = null;
		for(int i = 0; i < inv.getSizeInventory(); i++)
		{
			ItemStack stack = inv.getStackInSlot(i);
			if(stack==null)
				continue;
			if(bullet==null&&stack.getItem()==IEContent.itemBullet&&stack.getItemDamage()==ItemBullet.POTION)
				bullet = stack;
			else if(potion==null&&stack.getItem() instanceof ItemPotion)
				potion = stack;
			else
				return null;
		}
		if(bullet==null||potion==null)
			return null;
		ItemStack filled = Utils.copyStackWithAmount(bullet, 1);
		PotionBullet.setPotion(filled, potion);
		return filled;
	}
	@Override
	public int getRecipeSize()
	{
		return 2;
	}
	@Override
	public ItemStack getRecipeOutput()
	{
		return new ItemStack(IEContent.itemBullet, 1, ItemBullet.POTION);
	}
}
