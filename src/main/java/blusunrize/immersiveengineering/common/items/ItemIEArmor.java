package blusunrize.immersiveengineering.common.items;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.util.Utils;

public class ItemIEArmor extends ItemArmor
{
	private static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};
	private final String kind;
	private final String repairOre;

	public ItemIEArmor(ArmorMaterial material, String kind, String repairOre, int piece)
	{
		super(material, 0, piece);
		this.kind = kind;
		this.repairOre = repairOre;
		ItemSteelTools.register(this, "armor_"+kind+"_"+PIECES[piece]);
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack)
	{
		return CanonNames.getDisplayName(stack, super.getItemStackDisplayName(stack));
	}
	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type)
	{
		return "immersiveengineering:textures/armor/"+kind+"_layer_"+(slot==2?2: 1)+".png";
	}
	@Override
	public boolean getIsRepairable(ItemStack stack, ItemStack material)
	{
		return Utils.compareToOreName(material, repairOre);
	}
}
