package blusunrize.immersiveengineering.api.wires.utils;

import net.minecraft.entity.Entity;

public interface IElectricDamageSource
{
	/** @return whether the entity was not protected from it */
	boolean apply(Entity entity);
	float getDamage();
}
