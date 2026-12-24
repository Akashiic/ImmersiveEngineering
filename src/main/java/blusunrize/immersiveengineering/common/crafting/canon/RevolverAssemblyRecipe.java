package blusunrize.immersiveengineering.common.crafting.canon;

import blusunrize.immersiveengineering.common.items.ItemRevolverPart;
import blusunrize.immersiveengineering.common.items.RevolverPerk;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;

import java.util.EnumMap;
import java.util.Map;

/** The revolver gets the perks of all its parts */
public class RevolverAssemblyRecipe extends CanonShapedRecipe
{
	public RevolverAssemblyRecipe(ItemStack result, String[] pattern, Map<Character, Object> key)
	{
		super(result, pattern, key);
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting grid)
	{
		Map<RevolverPerk, Double> merged = new EnumMap<RevolverPerk, Double>(RevolverPerk.class);
		for(int slot = 0; slot < grid.getSizeInventory(); slot++)
		{
			ItemStack stack = grid.getStackInSlot(slot);
			if(stack!=null&&stack.getItem() instanceof ItemRevolverPart)
				for(Map.Entry<RevolverPerk, Double> perk : RevolverPerk.read(stack).entrySet())
					merged.merge(perk.getKey(), perk.getValue(), perk.getKey()::concat);
		}
		ItemStack result = super.getCraftingResult(grid);
		RevolverPerk.write(result, merged);
		return result;
	}
}
