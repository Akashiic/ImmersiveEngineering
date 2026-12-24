package blusunrize.immersiveengineering.mixins.client;

import blusunrize.immersiveengineering.client.EarmuffHandler;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundManager;
import net.minecraft.client.audio.SoundPoolEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Those who wear earmuffs hear less */
@Mixin(SoundManager.class)
public class SoundManagerMixin
{
	@Inject(method = "getNormalizedVolume", at = @At("RETURN"), cancellable = true)
	private void ie$muffle(ISound sound, SoundPoolEntry entry, SoundCategory category, CallbackInfoReturnable<Float> info)
	{
		float multiplier = EarmuffHandler.getVolumeMultiplier(sound, category);
		if(multiplier!=1)
			info.setReturnValue(info.getReturnValue()*multiplier);
	}
}
