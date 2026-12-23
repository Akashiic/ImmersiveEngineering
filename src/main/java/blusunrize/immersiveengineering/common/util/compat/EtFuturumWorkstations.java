package blusunrize.immersiveengineering.common.util.compat;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.registry.GameData;

import blusunrize.immersiveengineering.common.util.IELogger;

/** The stonecutter of Et Futurum has no use of its own, and its blast furnace and smoker choose from the recipes of the furnace */
public class EtFuturumWorkstations
{
	private static Block stonecutter;
	private static boolean searched;

	/** @return null if the block is not in the game */
	public static Block getStonecutter()
	{
		if(!searched)
		{
			stonecutter = GameData.getBlockRegistry().getObject("etfuturum:stonecutter");
			if(stonecutter==Blocks.air)
				stonecutter = null;
			searched = true;
		}
		return stonecutter;
	}
	public static boolean isStonecutter(Block other)
	{
		return other!=null&&other==getStonecutter();
	}
	public static String getStonecutterName()
	{
		return getStonecutter()==null?"": new ItemStack(getStonecutter()).getDisplayName();
	}

	/** @param furnace BlastFurnace or Smoker */
	public static void addFurnaceRecipe(String furnace, ItemStack input, ItemStack output, float experience)
	{
		try
		{
			Class<?> recipes = Class.forName("ganymedes01.etfuturum.recipes."+furnace+"Recipes");
			recipes.getMethod("addRecipe", ItemStack.class, ItemStack.class, float.class).invoke(recipes.getMethod("smelting").invoke(null), input, output, experience);
		} catch(ReflectiveOperationException|LinkageError e)
		{
			IELogger.info("Can't add recipes to the furnaces of Et Futurum: "+e);
		}
	}
}
