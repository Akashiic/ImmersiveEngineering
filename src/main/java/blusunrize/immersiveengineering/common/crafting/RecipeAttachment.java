package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.common.util.AttachedItems;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/** Puts earmuffs or a powerpack onto a piece of armour, which on its own gives them back */
public class RecipeAttachment implements IRecipe
{
	private final AttachedItems kind;
	private final Item item;

	public RecipeAttachment(AttachedItems kind, Item item)
	{
		this.kind = kind;
		this.item = item;
	}

	@Override
	public boolean matches(InventoryCrafting inv, World world)
	{
		return getCraftingResult(inv)!=null;
	}
	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv)
	{
		ItemStack attached = null, armour = null;
		for(int i = 0; i < inv.getSizeInventory(); i++)
		{
			ItemStack stack = inv.getStackInSlot(i);
			if(stack==null)
				continue;
			if(attached==null&&stack.getItem()==item)
				attached = stack;
			else if(armour==null&&kind.canAttachTo(stack))
				armour = stack;
			else
				return null;
		}
		if(armour==null||kind.isAttachedTo(armour)==(attached!=null))
			return null;
		ItemStack result = Utils.copyStackWithAmount(armour, 1);
		kind.set(result, attached==null?null: Utils.copyStackWithAmount(attached, 1));
		return result;
	}
	/** To be called when the armour was crafted, before the ingredients are taken. Leaves what was on it in its place. */
	public static void leaveAttached(ItemStack result, IInventory grid)
	{
		for(AttachedItems kind : AttachedItems.values())
			if(kind.canAttachTo(result)&&!kind.isAttachedTo(result))
				for(int i = 0; i < grid.getSizeInventory(); i++)
				{
					ItemStack attached = kind.get(grid.getStackInSlot(i));
					if(attached==null||grid.getStackInSlot(i).getItem()!=result.getItem())
						continue;
					//One is taken as the ingredient
					attached.stackSize++;
					grid.setInventorySlotContents(i, attached);
				}
	}
	@Override
	public int getRecipeSize()
	{
		return 2;
	}
	@Override
	public ItemStack getRecipeOutput()
	{
		return new ItemStack(item);
	}
}
