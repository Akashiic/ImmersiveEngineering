package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/** Mixes dyes into the colour of an item, which is saved as a number */
public class RecipeColouring implements IRecipe
{
	/** The colours of modern dyes, by the damage of ours */
	private static final int[] COLOURS = {0x1d1d21, 0xb02e26, 0x5e7c16, 0x835432, 0x3c44aa, 0x8932b8, 0x169c9c, 0x9d9d97, 0x474f52, 0xf38baa, 0x80c71f, 0xfed83d, 0x3ab3da, 0xc74ebd, 0xf9801d, 0xf9fffe};

	private final ItemStack item;
	private final String key;
	private final int uncoloured;

	/** @param key where the item keeps its colour; without one, it is white */
	public RecipeColouring(Item item, String key)
	{
		this(new ItemStack(item), key, 0xffffff);
	}
	/** @param uncoloured what it looks like as long as it has no colour of its own */
	public RecipeColouring(ItemStack item, String key, int uncoloured)
	{
		this.item = item;
		this.key = key;
		this.uncoloured = uncoloured;
	}

	@Override
	public boolean matches(InventoryCrafting inv, World world)
	{
		return getCraftingResult(inv)!=null;
	}
	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv)
	{
		ItemStack coloured = null;
		int r = 0, g = 0, b = 0, brightness = 0, amount = 0;
		for(int i=0; i<inv.getSizeInventory(); i++)
		{
			ItemStack stack = inv.getStackInSlot(i);
			if(stack==null)
				continue;
			int colour;
			if(coloured==null && stack.isItemEqual(item))
			{
				coloured = stack;
				colour = stack.hasTagCompound()&&stack.getTagCompound().hasKey(key)?stack.getTagCompound().getInteger(key): uncoloured;
			}
			else
			{
				int dye = Utils.getDye(stack);
				if(dye<0)
					return null;
				colour = COLOURS[dye];
			}
			int cr = colour>>16&255, cg = colour>>8&255, cb = colour&255;
			r += cr;
			g += cg;
			b += cb;
			brightness += Math.max(cr, Math.max(cg, cb));
			amount++;
		}
		if(coloured==null || amount<2)
			return null;
		r /= amount;
		g /= amount;
		b /= amount;
		float scale = brightness/(float)amount/Math.max(1, Math.max(r, Math.max(g, b)));
		ItemStack result = coloured.copy();
		result.stackSize = 1;
		ItemNBTHelper.setInt(result, key, (int)(r*scale)<<16|(int)(g*scale)<<8|(int)(b*scale));
		return result;
	}
	@Override
	public int getRecipeSize()
	{
		return 2;
	}
	@Override
	public ItemStack getRecipeOutput()
	{
		return item.copy();
	}
}
