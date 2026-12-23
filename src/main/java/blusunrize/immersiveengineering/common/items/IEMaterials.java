package blusunrize.immersiveengineering.common.items;

import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraftforge.common.util.EnumHelper;

public final class IEMaterials
{
	public static final ToolMaterial STEEL_TOOLS = EnumHelper.addToolMaterial("IE_STEEL", 3, 641, 7, 3, 10);
	public static final ArmorMaterial STEEL_ARMOR = EnumHelper.addArmorMaterial("IE_STEEL", 21, new int[]{2, 7, 6, 2}, 10);
	public static final ArmorMaterial FARADAY = EnumHelper.addArmorMaterial("IE_FARADAY", 1, new int[]{1, 3, 2, 1}, 0);

	private IEMaterials()
	{
	}
}
