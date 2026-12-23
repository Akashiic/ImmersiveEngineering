package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import blusunrize.immersiveengineering.api.shader.IShaderItem;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;

/** Shows a tool that can wear a shader */
public class ShadedToolRenderer extends ToolRenderer
{
	private final String shaderType;

	public ShadedToolRenderer(String name, String shaderType)
	{
		super(name);
		this.shaderType = shaderType;
	}

	/** @param texture for the parts instead of their own, or null */
	protected void drawShaded(ItemStack stack, Place place, String texture, String... parts)
	{
		ItemStack shader = ((IShaderEquipableItem)stack.getItem()).getShaderItem(stack);
		ShaderCase shaderCase = shader!=null&&shader.getItem() instanceof IShaderItem?((IShaderItem)shader.getItem()).getShaderCase(shader, stack, shaderType): null;
		if(shaderCase==null)
		{
			if(texture==null)
				MachineRenderer.draw(model, parts);
			else
			{
				String[] textured = new String[parts.length];
				for(int i = 0; i < parts.length; i++)
					textured[i] = parts[i]+"="+texture;
				MachineRenderer.draw(model, textured);
			}
			return;
		}
		for(String part : parts)
			for(int pass = 0; pass < shaderCase.getPasses(shader, stack, part); pass++)
			{
				IIcon icon = shaderCase.getReplacementIcon(shader, stack, part, pass);
				int[] colour = shaderCase.getRGBAColourModifier(shader, stack, part, pass);
				if(colour==null||colour.length < 4)
					colour = new int[]{255, 255, 255, 255};
				shaderCase.modifyRender(shader, stack, part, pass, true, place==Place.GUI);
				GL11.glColor4f(colour[0]/255f, colour[1]/255f, colour[2]/255f, colour[3]/255f);
				MachineRenderer.draw(model, icon!=null?part+"="+icon.getIconName(): texture!=null?part+"="+texture: part);
				shaderCase.modifyRender(shader, stack, part, pass, false, place==Place.GUI);
			}
		GL11.glColor4f(1, 1, 1, 1);
	}
}
