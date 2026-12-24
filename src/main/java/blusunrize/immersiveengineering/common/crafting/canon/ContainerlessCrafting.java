package blusunrize.immersiveengineering.common.crafting.canon;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemCraftedEvent;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;

/** Recipes that use up their containers and tools. The grid is cleared of them before the game hands back what is left. */
public class ContainerlessCrafting
{
	private final List<IRecipe> recipes = new ArrayList<IRecipe>();

	public void add(IRecipe recipe)
	{
		recipes.add(recipe);
	}

	@SubscribeEvent
	public void onCrafted(ItemCraftedEvent event)
	{
		IInventory grid = event.craftMatrix;
		if(!(grid instanceof InventoryCrafting))
			return;
		for(IRecipe recipe : recipes)
			if(recipe.matches((InventoryCrafting)grid, event.player.worldObj))
			{
				for(int slot=0; slot<grid.getSizeInventory(); slot++)
				{
					ItemStack stack = grid.getStackInSlot(slot);
					if(stack!=null&&stack.stackSize==1&&stack.getItem().hasContainerItem(stack))
						grid.setInventorySlotContents(slot, null);
				}
				return;
			}
	}
}
