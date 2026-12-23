package blusunrize.immersiveengineering.mixins;

import blusunrize.immersiveengineering.common.util.GliderFlight;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Players with an open glider fly instead of falling */
@Mixin(EntityPlayer.class)
public class EntityPlayerMixin
{
	@Inject(method = "moveEntityWithHeading", at = @At("HEAD"), cancellable = true)
	private void ie$glide(float strafe, float forward, CallbackInfo info)
	{
		if(GliderFlight.move((EntityPlayer)(Object)this))
			info.cancel();
	}
}
