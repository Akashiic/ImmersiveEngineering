package blusunrize.immersiveengineering.common.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.Map;

public class ItemRevolverPart extends ItemIEBase
{
	public static final int BARREL = 0;
	public static final int DRUM = 1;
	public static final int HAMMER = 2;

	public ItemRevolverPart()
	{
		super("gunpart", 1, "barrel", "drum", "hammer");
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack)
	{
		String name = super.getItemStackDisplayName(stack);
		Map<RevolverPerk, Double> perks = RevolverPerk.read(stack);
		return perks.isEmpty()?name: RevolverPerk.getFormattedName(name, perks);
	}
	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		RevolverPerk.addTooltip(stack, list);
	}
}
