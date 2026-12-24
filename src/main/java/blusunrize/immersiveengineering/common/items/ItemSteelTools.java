package blusunrize.immersiveengineering.common.items;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.util.Utils;

/** They hit as hard as the canonical ones do next to the tools of the game: attack speeds don't exist here */
public final class ItemSteelTools
{
	private ItemSteelTools()
	{
	}

	public static <T extends Item> T register(T item, String name)
	{
		item.setUnlocalizedName(ImmersiveEngineering.MODID+"."+name);
		item.setTextureName("immersiveengineering:"+name);
		item.setCreativeTab(ImmersiveEngineering.creativeTab);
		GameRegistry.registerItem(item, name);
		return item;
	}

	public static class Sword extends ItemSword
	{
		public Sword()
		{
			super(IEMaterials.STEEL_TOOLS);
		}
		@Override
		public String getItemStackDisplayName(ItemStack stack)
		{
			return CanonNames.getDisplayName(stack, super.getItemStackDisplayName(stack));
		}
		@Override
		public boolean getIsRepairable(ItemStack stack, ItemStack material)
		{
			return Utils.compareToOreName(material, "ingotSteel");
		}
	}

	public static class Pickaxe extends ItemPickaxe
	{
		public Pickaxe()
		{
			super(IEMaterials.STEEL_TOOLS);
		}
		@Override
		public String getItemStackDisplayName(ItemStack stack)
		{
			return CanonNames.getDisplayName(stack, super.getItemStackDisplayName(stack));
		}
		@Override
		public boolean getIsRepairable(ItemStack stack, ItemStack material)
		{
			return Utils.compareToOreName(material, "ingotSteel");
		}
	}

	public static class Axe extends ItemAxe
	{
		public Axe()
		{
			super(IEMaterials.STEEL_TOOLS);
		}
		@Override
		public String getItemStackDisplayName(ItemStack stack)
		{
			return CanonNames.getDisplayName(stack, super.getItemStackDisplayName(stack));
		}
		@Override
		public boolean getIsRepairable(ItemStack stack, ItemStack material)
		{
			return Utils.compareToOreName(material, "ingotSteel");
		}
	}

	public static class Shovel extends ItemSpade
	{
		public Shovel()
		{
			super(IEMaterials.STEEL_TOOLS);
		}
		@Override
		public String getItemStackDisplayName(ItemStack stack)
		{
			return CanonNames.getDisplayName(stack, super.getItemStackDisplayName(stack));
		}
		@Override
		public boolean getIsRepairable(ItemStack stack, ItemStack material)
		{
			return Utils.compareToOreName(material, "ingotSteel");
		}
	}

	public static class Hoe extends ItemHoe
	{
		public Hoe()
		{
			super(IEMaterials.STEEL_TOOLS);
		}
		@Override
		public String getItemStackDisplayName(ItemStack stack)
		{
			return CanonNames.getDisplayName(stack, super.getItemStackDisplayName(stack));
		}
		@Override
		public boolean getIsRepairable(ItemStack stack, ItemStack material)
		{
			return Utils.compareToOreName(material, "ingotSteel");
		}
	}
}
