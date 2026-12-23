package blusunrize.immersiveengineering.mixins;

import blusunrize.immersiveengineering.common.util.IEAchievements;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Some of our achievements are not announced in the chat */
@Mixin(StatisticsFile.class)
public class StatisticsFileMixin
{
	@Redirect(method = "func_150873_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;func_147136_ar()Z"))
	private boolean ie$isAnnounced(MinecraftServer server, EntityPlayer player, StatBase stat, int value)
	{
		return server.func_147136_ar()&&!(stat instanceof IEAchievements.AchievementIE&&((IEAchievements.AchievementIE)stat).isQuiet());
	}
}
