package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.api.tool.BulletHandler.IBulletItem;
import blusunrize.immersiveengineering.common.items.ItemSpeedloader;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/** Cartridges laid around a speedloader go into the chambers on their side */
public class RecipeSpeedloader implements IRecipe
{
	/** The column of each chamber from the loader, and two further, its row */
	private static final int[] OFFSETS = {0, 1, 1, 1, 0, -1, -1, -1};

	@Override
	public boolean matches(InventoryCrafting inv, World world)
	{
		return getCraftingResult(inv)!=null;
	}
	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv)
	{
		int width = (int)Math.sqrt(inv.getSizeInventory());
		int loader = -1, cartridges = 0;
		for(int i = 0; i < inv.getSizeInventory(); i++)
		{
			ItemStack stack = inv.getStackInSlot(i);
			if(stack==null)
				continue;
			if(stack.getItem() instanceof ItemSpeedloader&&loader < 0)
				loader = i;
			else if(stack.getItem() instanceof IBulletItem)
				cartridges++;
			else
				return null;
		}
		if(loader < 0||cartridges==0)
			return null;
		ItemStack result = inv.getStackInSlot(loader).copy();
		ItemSpeedloader item = (ItemSpeedloader)result.getItem();
		ItemStack[] chambers = item.getContainedItems(result);
		for(int i = 0; i < chambers.length; i++)
		{
			int x = loader%width+OFFSETS[i], y = loader/width+OFFSETS[(i+6)%8];
			ItemStack cartridge = x < 0||y < 0||x >= width||y >= width?null: inv.getStackInSlot(y*width+x);
			if(cartridge==null)
				continue;
			if(chambers[i]!=null)
				return null;
			chambers[i] = Utils.copyStackWithAmount(cartridge, 1);
			cartridges--;
		}
		//some are too far from the loader
		if(cartridges > 0)
			return null;
		item.setContainedItems(result, chambers);
		return result;
	}
	@Override
	public int getRecipeSize()
	{
		return 9;
	}
	@Override
	public ItemStack getRecipeOutput()
	{
		return null;
	}
}
