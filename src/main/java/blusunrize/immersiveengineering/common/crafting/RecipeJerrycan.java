package blusunrize.immersiveengineering.common.crafting;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Utils;

public class RecipeJerrycan implements IRecipe
{
	@Override
	public boolean matches(InventoryCrafting inv, World world)
	{
		return getCraftingResult(inv)!=null;
	}
	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv)
	{
		ItemStack jerrycan = null;
		ItemStack container = null;
		for(int i=0;i<inv.getSizeInventory();i++)
		{
			ItemStack stack = inv.getStackInSlot(i);
			if(stack==null)
				continue;
			if(jerrycan==null && IEContent.itemJerrycan.equals(stack.getItem()) && ItemNBTHelper.hasKey(stack, "fluid"))
				jerrycan = stack;
			else if(container==null && stack.getItem() instanceof IFluidContainerItem)
				container = stack;
			else
				return null;
		}
		if(jerrycan==null || container==null)
			return null;
		FluidStack fluid = ((IFluidContainerItem)IEContent.itemJerrycan).getFluid(jerrycan);
		ItemStack result = Utils.copyStackWithAmount(container, 1);
		int accepted = fluid==null?0: ((IFluidContainerItem)result.getItem()).fill(result, fluid, true);
		if(accepted<=0)
			return null;
		ItemNBTHelper.setInt(result, "jerrycanFilling", accepted);
		return result;
	}

	@Override
	public int getRecipeSize()
	{
		return 10;
	}
	@Override
	public ItemStack getRecipeOutput()
	{
		return null;
	}

}
