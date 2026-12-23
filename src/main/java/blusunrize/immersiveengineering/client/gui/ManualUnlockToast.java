package blusunrize.immersiveengineering.client.gui;

import blusunrize.immersiveengineering.api.ManualHelper;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/** Slides in when somebody can read more of the manual than before */
public class ManualUnlockToast
{
	private static final ResourceLocation TEXTURE = new ResourceLocation("immersiveengineering", "textures/gui/hud/toast_manual.png");
	private static final int WIDTH = 160;
	private static final int HEIGHT = 48;
	private static final int SHOW_TIME = 5000;
	private static final int SLIDE_TIME = 600;
	private static final int HEADLINE_COLOUR = 0xf78034;
	private static final int ENTRY_COLOUR = 0x555555;

	private static final Queue<ManualUnlockToast> WAITING = new ArrayDeque<ManualUnlockToast>();

	private final IEAchievements.AchievementIE achievement;
	private final List<String> entries = new ArrayList<String>();
	private long start = -1;

	private ManualUnlockToast(IEAchievements.AchievementIE achievement)
	{
		this.achievement = achievement;
		if(!ManualHelper.getManual().load())
			return;
		ManualHelper.getManual().getAllEntries().forEach(entry -> {
			if(entry.getRequiredAdvancement()!=null&&IEAchievements.getForManual(entry.getRequiredAdvancement())==achievement)
				entries.add(entry.getTitle());
		});
	}

	public static void show(IEAchievements.AchievementIE achievement)
	{
		WAITING.add(new ManualUnlockToast(achievement));
	}
	/** Draws the first one over everything else, below what is there already */
	public static void render(int y)
	{
		if(!WAITING.isEmpty()&&!WAITING.peek().draw(y))
			WAITING.remove();
	}

	/** @return whether there is more to see */
	private boolean draw(int y)
	{
		Minecraft mc = ClientUtils.mc();
		long now = Minecraft.getSystemTime();
		if(start < 0)
			start = now;
		long time = now-start;
		if(entries.isEmpty()||time > SHOW_TIME+SLIDE_TIME)
			return false;
		float shown = Math.max(0, Math.min(1, time > SHOW_TIME?1-(time-SHOW_TIME)/(float)SLIDE_TIME: time/(float)SLIDE_TIME));
		int width = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaledWidth();

		mc.entityRenderer.setupOverlayRendering();
		GL11.glPushMatrix();
		GL11.glTranslatef(width-WIDTH*shown*shown, y, 800);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(TEXTURE);
		Gui.func_146110_a(0, 0, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
		if(time < 1000)
		{
			GL11.glPushMatrix();
			GL11.glScalef(2, 2, 2);
			mc.fontRenderer.drawString(I18n.format("gui.immersiveengineering.toast.eureka"), 16, 4, HEADLINE_COLOUR);
			GL11.glPopMatrix();
		}
		else
		{
			mc.fontRenderer.drawString(I18n.format("gui.immersiveengineering.toast.manual_unlocked"), 32, 6, HEADLINE_COLOUR);
			mc.fontRenderer.drawString(entries.get((int)(time/1000%entries.size())), 32, 18, ENTRY_COLOUR);
		}
		RenderHelper.enableGUIStandardItemLighting();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		RenderItem.getInstance().renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), achievement.theItemStack, 7, 8);
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glPopMatrix();
		return true;
	}
}
