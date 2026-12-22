package blusunrize.immersiveengineering.common.crafting.canon;

import java.util.Map;

import blusunrize.immersiveengineering.api.ApiUtils;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.ShapedOreRecipe;

/** A shaped recipe whose ingredients may be lists of alternatives, and that can pass NBT on to its result */
public class CanonShapedRecipe extends ShapedOreRecipe
{
	private final int[] copyNBT;

	public CanonShapedRecipe(ItemStack result, String[] pattern, Map<Character, Object> key, int... copyNBT)
	{
		super(result, placeholders(pattern, key));
		this.copyNBT = copyNBT;
		int width = pattern[0].length();
		Object[] input = getInput();
		for(int i=0; i<input.length; i++)
			input[i] = key.get(pattern[i/width].charAt(i%width));
	}

	/** Lists can't go through the parent's constructor, so it gets blocks and the real ingredients replace them after */
	private static Object[] placeholders(String[] pattern, Map<Character, Object> key)
	{
		Object[] recipe = new Object[1+2*key.size()];
		recipe[0] = pattern;
		int i = 1;
		for(Character c : key.keySet())
		{
			recipe[i++] = c;
			recipe[i++] = Blocks.fire;
		}
		return recipe;
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting grid)
	{
		ItemStack result = super.getCraftingResult(grid);
		for(int index : copyNBT)
			for(int slot=0; slot<grid.getSizeInventory(); slot++)
			{
				ItemStack stack = grid.getStackInSlot(slot);
				if(stack==null||!stack.hasTagCompound()||!ApiUtils.stackMatchesObject(stack, getInput()[index]))
					continue;
				if(!result.hasTagCompound())
					result.setTagCompound(new NBTTagCompound());
				for(Object name : stack.getTagCompound().func_150296_c())
					result.getTagCompound().setTag((String)name, stack.getTagCompound().getTag((String)name).copy());
				break;
			}
		return result;
	}

	/** @return the pattern turned by a quarter */
	static String[] turnQuarter(String[] pattern)
	{
		String[] turned = new String[pattern[0].length()];
		for(int x=0; x<turned.length; x++)
		{
			StringBuilder row = new StringBuilder();
			for(int y=pattern.length-1; y>=0; y--)
				row.append(pattern[y].charAt(x));
			turned[x] = row.toString();
		}
		return turned;
	}

	/** @return a 3x3 pattern with its ring moved on by one slot */
	static String[] turnEighth(String[] p)
	{
		return new String[]{
				""+p[1].charAt(0)+p[0].charAt(0)+p[0].charAt(1),
				""+p[2].charAt(0)+p[1].charAt(1)+p[0].charAt(2),
				""+p[2].charAt(1)+p[2].charAt(2)+p[1].charAt(2)
		};
	}
}
