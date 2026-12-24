package blusunrize.immersiveengineering.client.render;

import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.client.canon.CanonModels;

/** Shows a tool that can wear a shader */
public class ShadedToolRenderer extends ToolRenderer
{
	public ShadedToolRenderer(String name)
	{
		super(name);
	}

	/** @param texture for the parts instead of their own, or null */
	protected void drawShaded(ItemStack stack, String texture, String... parts)
	{
		ShaderCase shader = ShaderRegistry.getStoredCase(stack);
		if(shader==null)
		{
			String[] textured = parts.clone();
			if(texture!=null)
				for(int i = 0; i < parts.length; i++)
					textured[i] += "="+texture;
			MachineRenderer.draw(model, textured);
			return;
		}
		for(int pass = 0; pass < shader.getLayers().length; pass++)
		{
			ShaderLayer layer = shader.getLayers()[pass];
			for(String part : parts)
				if(shader.shouldRenderGroupForPass(part, pass))
				{
					int colour = shader.getRenderColour(part, pass, 0xffffffff);
					GL11.glColor4f((colour>>16&255)/255f, (colour>>8&255)/255f, (colour&255)/255f, (colour>>>24)/255f);
					MachineRenderer.draw(model, CanonModels.getPart(part, layer, texture));
				}
		}
		GL11.glColor4f(1, 1, 1, 1);
	}
}
