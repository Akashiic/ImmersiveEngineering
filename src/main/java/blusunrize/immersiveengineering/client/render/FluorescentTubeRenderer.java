package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.common.items.ItemFluorescentTube;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.util.Random;

public class FluorescentTubeRenderer extends ToolRenderer
{
	private static final String MODEL = "tool_fluorescent_tube";
	private static final float ENDS = .067f;
	private static final Random RANDOM = new Random();

	public FluorescentTubeRenderer()
	{
		super("fluorescent_tube");
	}

	@Override
	protected void render(ItemStack stack, Place place, EntityLivingBase holder)
	{
		draw(ItemFluorescentTube.getColour(stack), ItemFluorescentTube.isLit(stack)?ItemFluorescentTube.getLitStrength(stack): 0);
	}
	/** @param strength of the light, from 0 for none to 1 */
	static void draw(int colour, float strength)
	{
		float brightness = .3f+strength*.68f;
		if(strength > 0)
			brightness += RANDOM.nextFloat()*Math.min(1-brightness, .1f);
		GL11.glColor4f(ENDS, ENDS, ENDS, 1);
		MachineRenderer.draw(MODEL, "ends");
		float lightX = OpenGlHelper.lastBrightnessX, lightY = OpenGlHelper.lastBrightnessY;
		if(strength > 0)
		{
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
			GL11.glDisable(GL11.GL_LIGHTING);
		}
		GL11.glColor4f((colour>>16&255)/255f*brightness, (colour>>8&255)/255f*brightness, (colour&255)/255f*brightness, 1);
		MachineRenderer.draw(MODEL, "tube");
		if(strength > 0)
		{
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
			GL11.glEnable(GL11.GL_LIGHTING);
		}
		GL11.glColor4f(1, 1, 1, 1);
	}
}
