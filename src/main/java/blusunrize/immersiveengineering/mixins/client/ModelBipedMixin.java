package blusunrize.immersiveengineering.mixins.client;

import blusunrize.immersiveengineering.client.BipedPoses;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Players hold big tools with both hands */
@Mixin(ModelBiped.class)
public class ModelBipedMixin
{
	@Inject(method = "setRotationAngles", at = @At("TAIL"))
	private void ie$pose(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo info)
	{
		BipedPoses.apply((ModelBiped)(Object)this, entity);
	}
}
