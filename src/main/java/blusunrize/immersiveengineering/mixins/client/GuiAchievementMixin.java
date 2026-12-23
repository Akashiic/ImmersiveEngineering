package blusunrize.immersiveengineering.mixins.client;

import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import blusunrize.immersiveengineering.client.gui.ManualUnlockToast;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import net.minecraft.client.gui.achievement.GuiAchievement;
import net.minecraft.stats.Achievement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells about new pages in the manual instead of the achievements behind them */
@Mixin(GuiAchievement.class)
public class GuiAchievementMixin
{
	@Unique
	private static final int ie$HEIGHT = 32;

	@Shadow
	private Achievement field_146266_k;
	@Shadow
	private long field_146263_l;

	@Inject(method = "func_146254_a", at = @At("HEAD"))
	private void ie$drawUnlocked(CallbackInfo info)
	{
		ManualUnlockToast.render(field_146266_k!=null&&field_146263_l!=0?ie$HEIGHT: 0);
	}
	@Inject(method = "func_146256_a", at = @At("HEAD"), cancellable = true)
	private void ie$show(Achievement achievement, CallbackInfo info)
	{
		if(!(achievement instanceof IEAchievements.AchievementIE))
			return;
		IEAchievements.AchievementIE own = (IEAchievements.AchievementIE)achievement;
		if(own.isForManual())
			ManualUnlockToast.show(own);
		if(own.isQuiet())
			info.cancel();
	}
}
