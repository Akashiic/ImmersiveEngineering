package blusunrize.immersiveengineering.client.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseBanner;
import blusunrize.immersiveengineering.client.ClientUtils;

/** All layers of a shader on top of each other, for models that are drawn only once */
public class ShaderTexture extends AbstractTexture
{
	private static final String CANVAS = "minecraft:textures/entity/banner_base.png";
	private static final int DEFAULT_SIZE = 64;
	/** How many ticks a picture of a pulsing shader stays */
	private static final int UPDATE_INTERVAL = 2;
	private static final Map<ResourceLocation, ShaderTexture> BANNERS = new HashMap<ResourceLocation, ShaderTexture>();

	private final ShaderLayer[] layers;
	private final boolean isDynamic;
	private BufferedImage canvas;
	private final BufferedImage[] images;
	private long lastUpdate;

	private ShaderTexture(ShaderLayer[] layers)
	{
		this.layers = layers;
		images = new BufferedImage[layers.length];
		boolean dynamic = false;
		for(ShaderLayer layer : layers)
			dynamic |= layer.isDynamicLayer();
		isDynamic = dynamic;
	}

	/** @return whether there is such a shader for banners */
	public static boolean bindBanner(ResourceLocation shader)
	{
		ShaderCase shaderCase = shader==null?null: ShaderRegistry.getShader(shader, ShaderCaseBanner.TYPE);
		if(shaderCase==null)
			return false;
		TextureManager manager = ClientUtils.mc().getTextureManager();
		ResourceLocation name = new ResourceLocation("immersiveengineering", "shader_banner/"+shader.getResourceDomain()+"/"+shader.getResourcePath());
		ShaderTexture texture = BANNERS.get(shader);
		if(texture==null)
		{
			texture = new ShaderTexture(shaderCase.getLayers());
			BANNERS.put(shader, texture);
			manager.loadTexture(name, texture);
		}
		else if(texture.isDynamic&&Math.abs(getTime()-texture.lastUpdate) >= UPDATE_INTERVAL)
			texture.upload();
		manager.bindTexture(name);
		return true;
	}
	private static long getTime()
	{
		return ClientUtils.mc().thePlayer==null?0: ClientUtils.mc().thePlayer.ticksExisted;
	}

	/** Is called again when the resource packs change */
	@Override
	public void loadTexture(IResourceManager manager) throws IOException
	{
		canvas = read(manager, new ResourceLocation(CANVAS));
		for(int i = 0; i < layers.length; i++)
			images[i] = layers[i].getTexture()==null?null: read(manager, getFile(layers[i].getTexture()));
		upload();
	}
	private static ResourceLocation getFile(ResourceLocation icon)
	{
		return new ResourceLocation(icon.getResourceDomain(), "textures/blocks/"+icon.getResourcePath()+".png");
	}
	private static BufferedImage read(IResourceManager manager, ResourceLocation name)
	{
		try(InputStream stream = manager.getResource(name).getInputStream())
		{
			return ImageIO.read(stream);
		} catch(IOException e)
		{
			return null;
		}
	}

	private void upload()
	{
		lastUpdate = getTime();
		int width = canvas==null?DEFAULT_SIZE: canvas.getWidth(), height = canvas==null?DEFAULT_SIZE: canvas.getHeight();
		BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		for(int i = 0; i < layers.length; i++)
			if(images[i]!=null)
				addLayer(result, images[i], layers[i]);
		TextureUtil.uploadTextureImage(getGlTextureId(), result);
	}
	private void addLayer(BufferedImage result, BufferedImage image, ShaderLayer layer)
	{
		int width = result.getWidth(), height = result.getHeight(), size = Math.min(image.getWidth(), image.getHeight());
		float[] colour = unpack(layer.getColour());
		//What can hardly be seen on a tool would be lost here
		if(colour[0] < .2f)
			colour[0] *= 2.5f;
		double[] bounds = layer.getTextureBounds();
		int minU = bounds==null?0: (int)(bounds[0]*width), maxU = bounds==null?width: (int)(bounds[2]*width);
		int minV = bounds==null?0: (int)(bounds[1]*height), maxV = bounds==null?height: (int)(bounds[3]*height);
		for(int v = minV; v < maxV; v++)
			for(int u = minU; u < maxU; u++)
			{
				int x = bounds==null?u: (int)Math.round((u-bounds[0]*width)*size/((bounds[2]-bounds[0])*width));
				int y = bounds==null?v: (int)Math.round((v-bounds[1]*height)*size/((bounds[3]-bounds[1])*height));
				int argb = image.getRGB(Math.abs(x%size), Math.abs(y%size));
				if((argb>>>24)==0||(argb&0xffffff)==0)
					continue;
				float[] added = unpack(argb), cloth = canvas==null?null: unpack(canvas.getRGB(u, v));
				for(int i = 0; i < 4; i++)
					added[i] *= cloth==null?colour[i]: colour[i]*cloth[i];
				float[] under = unpack(result.getRGB(u, v));
				result.setRGB(u, v, pack(blend(blend(added, under), under)));
			}
	}
	/** @return one colour over another one, as opaque as the more opaque one at least */
	private static float[] blend(float[] over, float[] under)
	{
		float[] result = new float[4];
		result[0] = Math.max(under[0], under[0]==0?over[0]: over[0]*over[0]+under[0]*(1-over[0]));
		for(int i = 1; i < 4; i++)
			result[i] = under[0]==0?over[i]: over[i]*over[0]+under[i]*(1-over[0]);
		return result;
	}
	private static float[] unpack(int argb)
	{
		return new float[]{(argb>>>24)/255f, (argb>>16&255)/255f, (argb>>8&255)/255f, (argb&255)/255f};
	}
	private static int pack(float[] colour)
	{
		int result = 0;
		for(float part : colour)
			result = result<<8|Math.max(0, Math.min(255, Math.round(part*255)));
		return result;
	}
}
