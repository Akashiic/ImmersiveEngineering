package blusunrize.immersiveengineering.common.items;

import java.util.Map;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import blusunrize.immersiveengineering.api.tool.IElectricEquipment;
import blusunrize.immersiveengineering.common.util.IEDamageSources.ElectricDamageSource;

/** All four pieces together lead weak shocks away; strong ones hurt all the more */
public class ItemFaradaySuit extends ItemIEArmor implements IElectricEquipment
{
	private static final String CACHE = "faraday";

	public ItemFaradaySuit(int piece)
	{
		super(IEMaterials.FARADAY, "faraday", "plateAluminum", piece);
	}

	@Override
	public void onStrike(ItemStack equipped, int slot, EntityLivingBase owner, Map<String, Object> cache, DamageSource source, ElectricSource electricSource)
	{
		if(!(source instanceof ElectricDamageSource) || slot==0)
			return;
		ElectricDamageSource shock = (ElectricDamageSource)source;
		if(shock.source.level<1.75)
		{
			int worn = (cache.containsKey(CACHE)?(Integer)cache.get(CACHE): 0)|1<<armorType;
			cache.put(CACHE, worn);
			if(worn==15)
				shock.dmg = 0;
		}
		else
		{
			shock.dmg *= 1.2f;
			if(!(owner instanceof EntityPlayer) || !((EntityPlayer)owner).capabilities.isCreativeMode)
			{
				equipped.damageItem(2, owner);
				if(equipped.stackSize<=0)
					owner.setCurrentItemOrArmor(slot, null);
			}
		}
	}
	@Override
	public boolean isBookEnchantable(ItemStack stack, ItemStack book)
	{
		return false;
	}
}
