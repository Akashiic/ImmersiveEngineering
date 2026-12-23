package blusunrize.immersiveengineering.mixins.client;

import blusunrize.immersiveengineering.common.util.IEAchievements;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.AchievementPage;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Our pages look like those for advancements: with a background of their own, and showing only what comes next */
@Mixin(GuiAchievements.class)
public abstract class GuiAchievementsMixin extends GuiScreen
{
	@Unique
	private static final ResourceLocation ie$BACKGROUND = new ResourceLocation("immersiveengineering", "textures/gui/advancements_background.png");
	@Unique
	private static final int ie$FAR = 100;

	@Shadow(remap = false)
	private int currentPage;

	@Redirect(method = "func_146552_b", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/achievement/GuiAchievements;drawTexturedModelRectFromIcon(IILnet/minecraft/util/IIcon;II)V"))
	private void ie$drawBackground(GuiAchievements gui, int x, int y, IIcon icon, int width, int height)
	{
		if(currentPage < 0||!IEAchievements.isOwnPage(AchievementPage.getAchievementPage(currentPage)))
		{
			drawTexturedModelRectFromIcon(x, y, icon, width, height);
			return;
		}
		mc.getTextureManager().bindTexture(ie$BACKGROUND);
		GL11.glColor4f(1, 1, 1, 1);
		Gui.func_146110_a(x, y, 0, 0, width, height, 16, 16);
	}
	@Redirect(method = "func_146552_b", at = @At(value = "INVOKE", target = "Lnet/minecraft/stats/StatFileWriter;func_150874_c(Lnet/minecraft/stats/Achievement;)I"))
	private int ie$getDistance(StatFileWriter stats, Achievement achievement)
	{
		if(achievement instanceof IEAchievements.AchievementIE)
			return ((IEAchievements.AchievementIE)achievement).isVisible(stats)?0: ie$FAR;
		return stats.func_150874_c(achievement);
	}
	@Redirect(method = "func_146552_b", at = @At(value = "INVOKE", target = "Lnet/minecraft/stats/StatFileWriter;canUnlockAchievement(Lnet/minecraft/stats/Achievement;)Z"))
	private boolean ie$canUnlock(StatFileWriter stats, Achievement achievement)
	{
		if(achievement instanceof IEAchievements.AchievementIE)
			return ((IEAchievements.AchievementIE)achievement).isVisible(stats);
		return stats.canUnlockAchievement(achievement);
	}
}
