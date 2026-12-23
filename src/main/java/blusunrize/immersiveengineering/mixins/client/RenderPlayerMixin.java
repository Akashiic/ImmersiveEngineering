package blusunrize.immersiveengineering.mixins.client;

import blusunrize.immersiveengineering.client.BipedPoses;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Players who glide lie in the air */
@Mixin(RenderPlayer.class)
public class RenderPlayerMixin
{
	@Inject(method = "rotateCorpse(Lnet/minecraft/client/entity/AbstractClientPlayer;FFF)V", at = @At("TAIL"))
	private void ie$glide(AbstractClientPlayer player, float age, float yaw, float partialTicks, CallbackInfo info)
	{
		BipedPoses.turnGliding(player, partialTicks);
	}
}
