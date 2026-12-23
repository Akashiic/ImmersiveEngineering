package blusunrize.immersiveengineering.mixins;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import blusunrize.immersiveengineering.common.blocks.IProjectileTarget;

/** Tells blocks that they are hit */
@Mixin(EntityThrowable.class)
public class EntityThrowableMixin
{
	@ModifyArg(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityThrowable;onImpact(Lnet/minecraft/util/MovingObjectPosition;)V"))
	private MovingObjectPosition ie$tellBlock(MovingObjectPosition hit)
	{
		Entity self = (Entity)(Object)this;
		if(hit.typeOfHit==MovingObjectPosition.MovingObjectType.BLOCK)
			IProjectileTarget.hit(self.worldObj, hit.blockX, hit.blockY, hit.blockZ, self);
		return hit;
	}
}
