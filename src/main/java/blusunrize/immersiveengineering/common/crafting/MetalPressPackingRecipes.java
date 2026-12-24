package blusunrize.immersiveengineering.common.crafting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraftforge.common.DimensionManager;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.Utils;

/** What the metal press packs and unpacks is what a crafting grid would do with it */
public class MetalPressPackingRecipes
{
	private static final int ENERGY = 3200;
	private static final Map<String, MetalPressRecipe> CACHE = new HashMap<String, MetalPressRecipe>();

	public static void init()
	{
		new Packing(new ItemStack(IEContent.itemMold, 1, 3), 2);
		new Packing(new ItemStack(IEContent.itemMold, 1, 4), 3);
		new Packing(new ItemStack(IEContent.itemMold, 1, 5), 1);
	}

	private static class Packing extends MetalPressRecipe
	{
		private final ItemStack moldItem;
		/** 1 is for unpacking */
		private final int size;

		private Packing(ItemStack mold, int size)
		{
			super(null, new ArrayList<ItemStack>(), mold, ENERGY);
			this.moldItem = mold;
			this.size = size;
			specialRecipes.put(this.mold, this);
		}
		@Override
		public MetalPressRecipe getActualRecipe(ItemStack input)
		{
			return input.stackSize<size*size?null: find(moldItem, size, input.getItem(), input.getItemDamage());
		}
	}
	private static class Result extends MetalPressRecipe
	{
		private final String id;

		private Result(String id, ItemStack output, ItemStack input, ItemStack mold)
		{
			super(output, input, mold, ENERGY);
			this.id = id;
		}
		@Override
		public String getId()
		{
			return id;
		}
	}

	private static MetalPressRecipe find(ItemStack mold, int size, Item item, int meta)
	{
		String id = "packing;"+size+";"+Item.itemRegistry.getNameForObject(item)+";"+meta;
		if(!CACHE.containsKey(id))
		{
			ItemStack single = new ItemStack(item, 1, meta);
			ItemStack output = size==1?unpack(single): craft(size, single);
			CACHE.put(id, output==null?null: new Result(id, output, new ItemStack(item, size*size, meta), mold));
		}
		return CACHE.get(id);
	}
	/** Finds a recipe that a machine wrote down */
	public static MetalPressRecipe findById(String id)
	{
		String[] parts = id.split(";");
		if(parts.length!=4||!parts[0].equals("packing"))
			return MultiblockRecipe.findById(MetalPressRecipe.recipeList.values(), id);
		Object item = Item.itemRegistry.getObject(parts[2]);
		int size = Integer.parseInt(parts[1]);
		return item==null?null: find(new ItemStack(IEContent.itemMold, 1, size==1?5: size+1), size, (Item)item, Integer.parseInt(parts[3]));
	}

	private static ItemStack craft(int size, ItemStack stack)
	{
		InventoryCrafting grid = new InventoryCrafting(new Container()
		{
			@Override
			public boolean canInteractWith(EntityPlayer player)
			{
				return false;
			}
			@Override
			public void onCraftMatrixChanged(IInventory inventory)
			{
			}
		}, size, size);
		for(int i=0; i<size*size; i++)
			grid.setInventorySlotContents(i, Utils.copyStackWithAmount(stack, 1));
		ItemStack result = CraftingManager.getInstance().findMatchingRecipe(grid, DimensionManager.getWorld(0));
		return result==null||result.stackSize<=0?null: result.copy();
	}
	/** Only what can be packed again */
	private static ItemStack unpack(ItemStack stack)
	{
		ItemStack result = craft(1, stack);
		if(result==null||result.stackSize!=4&&result.stackSize!=9)
			return null;
		return ItemStack.areItemStacksEqual(stack, craft(result.stackSize==4?2: 3, result))?result: null;
	}
}
