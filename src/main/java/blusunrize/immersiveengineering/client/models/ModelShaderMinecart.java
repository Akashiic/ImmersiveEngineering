package blusunrize.immersiveengineering.client.models;

import blusunrize.immersiveengineering.common.entities.EntityPropertiesShaderCart;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;

import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseMinecart;
import blusunrize.immersiveengineering.client.ClientUtils;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelMinecart;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;

public class ModelShaderMinecart extends ModelMinecart
{
	public static boolean rendersReplaced = false;

	public ModelRenderer[] sideModelsMirrored = new ModelRenderer[7];

	public ModelShaderMinecart(ModelMinecart model)
	{
		super();
		this.sideModels = ClientUtils.copyModelRenderers(model, model.sideModels);
		this.sideModelsMirrored = ClientUtils.copyModelRenderers(model, model.sideModels);
		sideModelsMirrored[4].mirror = true;
		ArrayList<ModelBox> newCubes = new ArrayList<ModelBox>();
		for(ModelBox cube :  (List<ModelBox>)sideModelsMirrored[4].cubeList)
			newCubes.add(new ModelBox(sideModelsMirrored[4], 0,0, cube.posX1,cube.posY1,cube.posZ1, (int)(cube.posX2-cube.posX1),(int)(cube.posY2-cube.posY1),(int)(cube.posZ2-cube.posZ1), 0));
		sideModelsMirrored[4].cubeList = newCubes;
	}

	/** The cart itself, and then the layers of its shader, each a bit bigger */
	@Override
	public void render(Entity entity, float f0, float f1, float f2, float f3, float f4, float f5)
	{
		super.render(entity, f0, f1, f2, f3, f4, f5);
		EntityPropertiesShaderCart properties = EntityPropertiesShaderCart.get(entity);
		ShaderCase shader = properties==null||properties.getShader()==null?null: ShaderRegistry.getShader(properties.getShader(), ShaderCaseMinecart.TYPE);
		if(!(shader instanceof ShaderCaseMinecart))
			return;
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		sideModels[5].rotationPointY = 4.1f-f2;
		sideModelsMirrored[5].rotationPointY = 4.1f-f2;
		for(int pass = 0; pass < shader.getLayers().length; pass++)
		{
			ShaderLayer layer = shader.getLayers()[pass];
			if(layer.getTexture()==null)
				continue;
			int colour = layer.getColour();
			ClientUtils.bindTexture(layer.getTexture().toString());
			GL11.glColor4f((colour>>16&255)/255f, (colour>>8&255)/255f, (colour&255)/255f, (colour>>>24)/255f);
			float scale = 1+.001f*(pass+1);
			GL11.glPushMatrix();
			GL11.glScalef(scale, scale, scale);
			ModelRenderer[] sides = ((ShaderCaseMinecart)shader).mirrorSideForPass[pass]?sideModelsMirrored: sideModels;
			for(int part = 0; part < 6; part++)
				if(sides[part]!=null&&shader.shouldRenderGroupForPass(""+part, pass))
					sides[part].render(f5);
			GL11.glPopMatrix();
		}
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glDisable(GL11.GL_BLEND);
	}
}
