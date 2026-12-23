package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.util.Utils;

/** One of the recipes that an assembler was told to craft: the last slot shows the result */
public class CrafterPatternInventory implements IInventory
{
	private static final int OUTPUT = 9;

	private final TileEntityAssembler machine;
	public final ItemStack[] inv = new ItemStack[OUTPUT+1];
	public IRecipe recipe;
	private List<Query> queries;
	/** To go through all recipes takes long, so it is only done after a change */
	private boolean searched;

	public CrafterPatternInventory(TileEntityAssembler machine)
	{
		this.machine = machine;
	}

	/** Something that has to be there to craft once */
	public static class Query
	{
		/** The place in the grid */
		public final int slot;
		private final ItemStack shown;
		/** What the recipe asks for: a stack or a list of them. Is null if it doesn't tell. */
		private final Object ingredient;
		/** May take the place of the filled container */
		public final FluidStack fluid;

		private Query(int slot, ItemStack shown, Object ingredient)
		{
			this.slot = slot;
			this.shown = shown;
			this.ingredient = ingredient;
			this.fluid = getFluid(shown);
		}
		private static FluidStack getFluid(ItemStack stack)
		{
			if(stack.getItem() instanceof IFluidContainerItem)
				return ((IFluidContainerItem)stack.getItem()).getFluid(stack);
			return FluidContainerRegistry.getFluidForFilledItem(stack);
		}
		public boolean matches(ItemStack stack)
		{
			return ingredient==null?ItemPort.areSame(shown, stack): isIngredient(ingredient, stack);
		}
	}
	private static boolean isIngredient(Object ingredient, ItemStack stack)
	{
		if(ingredient instanceof ItemStack)
			return OreDictionary.itemMatches((ItemStack)ingredient, stack, false);
		if(ingredient instanceof List)
			for(Object option : (List<?>)ingredient)
				if(OreDictionary.itemMatches((ItemStack)option, stack, false))
					return true;
		return false;
	}

	private InventoryCrafting getGrid()
	{
		InventoryCrafting grid = new Utils.InventoryCraftingFalse(3, 3);
		for(int i=0; i<OUTPUT; i++)
			grid.setInventorySlotContents(i, inv[i]);
		return grid;
	}
	public void recalculateOutput()
	{
		queries = null;
		searched = false;
		if(machine.getWorldObj()==null)
			return;
		searched = true;
		InventoryCrafting grid = getGrid();
		recipe = isEmpty()?null: Utils.findRecipe(grid, machine.getWorldObj());
		inv[OUTPUT] = recipe!=null?recipe.getCraftingResult(grid): null;
	}
	private boolean isEmpty()
	{
		for(int i=0; i<OUTPUT; i++)
			if(inv[i]!=null)
				return false;
		return true;
	}
	/** @return null if there is nothing to craft */
	public List<Query> getQueries()
	{
		if(!searched)
			recalculateOutput();
		if(recipe==null)
			return null;
		if(queries==null)
			queries = findQueries();
		return queries;
	}
	private List<Query> findQueries()
	{
		List<Object> ingredients = getIngredients();
		List<Query> found = new ArrayList<Query>();
		for(int i=0; i<OUTPUT; i++)
			if(inv[i]!=null)
			{
				Object match = null;
				for(Object ingredient : ingredients)
					if(isIngredient(ingredient, inv[i]))
					{
						match = ingredient;
						break;
					}
				if(match!=null)
					ingredients.remove(match);
				found.add(new Query(i, inv[i].copy(), match));
			}
		return found;
	}
	private List<Object> getIngredients()
	{
		List<Object> ingredients = new LinkedList<Object>();
		if(recipe instanceof ShapedOreRecipe)
			Collections.addAll(ingredients, ((ShapedOreRecipe)recipe).getInput());
		else if(recipe instanceof ShapelessOreRecipe)
			ingredients.addAll(((ShapelessOreRecipe)recipe).getInput());
		else if(recipe instanceof ShapedRecipes)
			Collections.addAll(ingredients, (Object[])((ShapedRecipes)recipe).recipeItems);
		else if(recipe instanceof ShapelessRecipes)
			ingredients.addAll(((ShapelessRecipes)recipe).recipeItems);
		return ingredients;
	}

	public void clear()
	{
		Arrays.fill(inv, null);
		recipe = null;
		recalculateOutput();
		markDirty();
	}
	public ItemStack getOutput()
	{
		return inv[OUTPUT];
	}

	public NBTTagList save()
	{
		return Utils.writeInventory(inv);
	}
	public void load(NBTTagList nbt)
	{
		ItemStack[] loaded = Utils.readInventory(nbt, inv.length);
		System.arraycopy(loaded, 0, inv, 0, inv.length);
		recipe = null;
		searched = false;
	}

	@Override
	public int getSizeInventory()
	{
		return inv.length;
	}
	@Override
	public ItemStack getStackInSlot(int slot)
	{
		return inv[slot];
	}
	@Override
	public ItemStack decrStackSize(int slot, int amount)
	{
		ItemStack stack = inv[slot];
		setInventorySlotContents(slot, null);
		return stack;
	}
	@Override
	public ItemStack getStackInSlotOnClosing(int slot)
	{
		return null;
	}
	@Override
	public void setInventorySlotContents(int slot, ItemStack stack)
	{
		if(slot<OUTPUT)
			inv[slot] = stack==null?null: Utils.copyStackWithAmount(stack, 1);
		recalculateOutput();
		markDirty();
	}
	@Override
	public String getInventoryName()
	{
		return "IECrafterPattern";
	}
	@Override
	public boolean hasCustomInventoryName()
	{
		return false;
	}
	@Override
	public int getInventoryStackLimit()
	{
		return 1;
	}
	@Override
	public void markDirty()
	{
		machine.markDirty();
	}
	@Override
	public boolean isUseableByPlayer(EntityPlayer player)
	{
		return true;
	}
	@Override
	public void openInventory()
	{
	}
	@Override
	public void closeInventory()
	{
	}
	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack)
	{
		return true;
	}
}
