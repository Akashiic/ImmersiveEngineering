package blusunrize.immersiveengineering.api.tool;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

import java.util.HashMap;
import java.util.Map;

public interface IElectricEquipment
{
	/**
	 * Called whenever an electric source attempts to damage the player, or is close to doing so
	 *
	 * @param equipped The current ItemStack
	 * @param slot     The equipment slot the Item is in: 0 for the hand, 1 to 4 for the armour from the boots up
	 * @param owner    The entity wearing/holding the item
	 * @param cache    A way for different IElectricEquipment items to communicate with each other. It is empty when starting to check the equipment and is discarded after checking is done
	 * @param dmg      The damage source that would be used. Set the amount to 0 to prevent any damage from being done. null if no damage would be done
	 * @param desc     A description of the specific type of electric source.
	 */
	void onStrike(ItemStack equipped, int slot, EntityLivingBase owner, Map<String, Object> cache, DamageSource dmg, ElectricSource desc);

	static void applyToEntity(EntityLivingBase entity, DamageSource dmg, ElectricSource source)
	{
		Map<String, Object> cache = new HashMap<String, Object>();
		for(int slot=0; slot<5; slot++)
		{
			ItemStack stack = entity.getEquipmentInSlot(slot);
			if(stack!=null && stack.getItem() instanceof IElectricEquipment)
				((IElectricEquipment)stack.getItem()).onStrike(stack, slot, entity, cache, dmg, source);
		}
	}

	/** This isn't just a float so it can be overridden, for special sources */
	class ElectricSource
	{
		/**
		 * How strong the source is. Negative numbers should indicate that no damage will be done.
		 * .25 is a low power TC, .5, 1, 1.5 are LV, MV and HV wires respectively, 2 is a high power TC
		 * Anything >=1.75 will destroy Faraday suits
		 */
		public final float level;

		public ElectricSource(float level)
		{
			this.level = level;
		}
	}
}
