package blusunrize.immersiveengineering.common.villagers;

import java.util.Random;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.world.VillageHousePiece;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

/** What the crates in the houses of engineers hold */
public final class EngineerCrateLoot
{
	private static final int ROLLS = 4;

	private EngineerCrateLoot()
	{
	}

	public static void register()
	{
		ChestGenHooks crate = ChestGenHooks.getInfo(VillageHousePiece.CRATE);
		crate.setMin(ROLLS);
		crate.setMax(ROLLS);
		add(crate, "immersiveengineering:stick_treated", 20, 2, 7);
		add(crate, "immersiveengineering:stick_iron", 10, 1, 4);
		add(crate, "immersiveengineering:stick_steel", 6, 1, 4);
		add(crate, "immersiveengineering:stick_aluminum", 10, 1, 4);
		add(crate, "immersiveengineering:hemp_fabric", 10, 1, 3);
		add(crate, "immersiveengineering:coal_coke", 10, 1, 3);
		add(crate, "immersiveengineering:component_iron", 8, 1, 2);
		add(crate, "immersiveengineering:component_steel", 5, 1, 1);
		add(crate, "minecraft:iron_ingot", 10, 1, 4);
		add(crate, "minecraft:copper_ingot", 10, 1, 4);
		add(crate, "immersiveengineering:ingot_aluminum", 10, 1, 4);
		add(crate, "immersiveengineering:nugget_lead", 9, 1, 4);
		add(crate, "immersiveengineering:nugget_silver", 7, 1, 2);
		add(crate, "immersiveengineering:nugget_nickel", 7, 1, 2);
		for(String category : new String[]{"components", "bullet", "specialBullet", "molds"})
			crate.addItem(new Blueprint(category));
	}
	private static void add(ChestGenHooks crate, String name, int weight, int min, int max)
	{
		ItemStack stack = CanonNames.instance().item(name);
		if(stack!=null)
			crate.addItem(new WeightedRandomChestContent(stack, min, max, weight));
	}

	private static class Blueprint extends WeightedRandomChestContent
	{
		private static final int WEIGHT = 4;
		private static final float SPECIAL_CHANCE = .125f;

		Blueprint(String category)
		{
			super(new ItemStack(IEContent.itemBlueprint, 1, BlueprintCraftingRecipe.blueprintCategories.indexOf(category)), 1, 1, WEIGHT);
		}
		@Override
		protected ItemStack[] generateChestContent(Random random, IInventory inventory)
		{
			ItemStack stack = theItemId.copy();
			if(random.nextFloat() < SPECIAL_CHANCE)
			{
				stack.setStackDisplayName("Super Special BluPrintz");
				NBTTagCompound display = stack.getTagCompound().getCompoundTag("display");
				NBTTagList lore = new NBTTagList();
				lore.appendTag(new NBTTagString("Congratulations!"));
				lore.appendTag(new NBTTagString("You have found an easter egg!"));
				display.setTag("Lore", lore);
			}
			return new ItemStack[]{stack};
		}
	}
}
