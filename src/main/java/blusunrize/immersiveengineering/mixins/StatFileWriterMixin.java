package blusunrize.immersiveengineering.mixins;

import blusunrize.immersiveengineering.common.util.IEAchievements;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatFileWriter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Our achievements can be unlocked before their parents, like advancements */
@Mixin(StatFileWriter.class)
public class StatFileWriterMixin
{
	@Inject(method = "canUnlockAchievement", at = @At("HEAD"), cancellable = true)
	private void ie$ignoreParents(Achievement achievement, CallbackInfoReturnable<Boolean> info)
	{
		if(achievement instanceof IEAchievements.AchievementIE)
			info.setReturnValue(true);
	}
}
