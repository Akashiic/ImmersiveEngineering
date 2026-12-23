package blusunrize.immersiveengineering.client.render;

import net.minecraftforge.client.ForgeHooksClient;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import blusunrize.immersiveengineering.client.canon.CanonModels;
import blusunrize.immersiveengineering.client.canon.CanonQuad;
import blusunrize.immersiveengineering.common.blocks.BlockIEBase;
import blusunrize.immersiveengineering.common.blocks.ICanonBlock;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;

/** Draws every {@link ICanonBlock} */
public class BlockRenderCanon implements ISimpleBlockRenderingHandler
{
	public static final int renderID = RenderingRegistry.getNextAvailableRenderId();

	@Override
	public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer)
	{
		renderItem((ICanonBlock)block, null, metadata);
	}

	public static void renderItem(ICanonBlock block, ItemStack stack, int damage)
	{
		renderItem(block, stack, damage, -1);
	}
	/** @param whiteAlpha to draw everything in white instead of its colours, from 0 to 255, or -1 */
	public static void renderItem(ICanonBlock block, ItemStack stack, int damage, int whiteAlpha)
	{
		String look = block.getItemLook(stack, damage);
		if(look==null)
			return;
		GL11.glPushMatrix();
		//Items showed their north side since 1.8, and their south side before
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glTranslatef(-.5f, -.5f, -.5f);
		Tessellator tes = Tessellator.instance;
		tes.startDrawingQuads();
		for(CanonQuad[][] part : CanonModels.getParts(look))
			for(CanonQuad quad : part[0])
			{
				if(whiteAlpha>=0)
					tes.setColorRGBA(255, 255, 255, whiteAlpha);
				else
					tes.setColorOpaque_I(block.getItemTint(stack, damage, quad.tint, quad.part));
				tes.setNormal(quad.normalX, quad.normalY, quad.normalZ);
				for(int i=0; i<20; i+=5)
					addCorner(tes, 0, 0, 0, quad, quad.icon, i);
			}
		tes.draw();
		GL11.glPopMatrix();
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer)
	{
		return renderLook(world, x, y, z, block, ((ICanonBlock)block).getLook(world, x, y, z), renderer);
	}

	public static boolean renderLook(IBlockAccess world, int x, int y, int z, Block block, String look, RenderBlocks renderer)
	{
		if(look==null)
			return false;
		Tessellator tes = Tessellator.instance;
		boolean smooth = Minecraft.isAmbientOcclusionEnabled() && block.getLightValue(world, x, y, z)==0;
		int ownLight = block.getMixedBrightnessForBlock(world, x, y, z);
		boolean drawn = false;
		//Blocks with two passes have parts of glass
		boolean twoPasses = block.getRenderBlockPass()==1 && block.canRenderInPass(0);
		boolean glass = ForgeHooksClient.getWorldRenderPass()==1;
		for(CanonQuad[][] part : CanonModels.getParts(look))
			for(CanonQuad quad : part[part.length==1?0: BlockIEBase.getVariant(x, y, z, part.length)])
			{
				if(twoPasses && glass!=("glass".equals(quad.part) || "tubes".equals(quad.part) || quad.tint>=CanonQuad.LAYERS))
					continue;
				if(quad.cullSide>=0 && !block.shouldSideBeRendered(world, x+offset(quad.cullSide, 0), y+offset(quad.cullSide, 1), z+offset(quad.cullSide, 2), quad.cullSide))
					continue;
				drawn = true;
				int tint = ((ICanonBlock)block).getTint(world, x, y, z, quad.tint, quad.part);
				float r = (tint>>16&255)/255f*quad.shade, g = (tint>>8&255)/255f*quad.shade, b = (tint&255)/255f*quad.shade;
				IIcon icon = renderer.hasOverrideBlockTexture()?renderer.overrideBlockTexture: quad.icon;
				boolean smoothQuad = smooth && quad.borderSide>=0 && quad.tint<CanonQuad.LAYERS;
				if(!smoothQuad)
				{
					tes.setBrightness(quad.borderSide<0?ownLight: block.getMixedBrightnessForBlock(world,
							x+offset(quad.borderSide, 0), y+offset(quad.borderSide, 1), z+offset(quad.borderSide, 2)));
					if(quad.tint>=CanonQuad.LAYERS)
						tes.setColorRGBA_F(r, g, b, (tint>>>24)/255f);
					else
						tes.setColorOpaque_F(r, g, b);
				}
				for(int i=0; i<20; i+=5)
				{
					if(smoothQuad)
					{
						float occlusion = setSmoothLight(tes, world, x, y, z, block, quad, i);
						tes.setColorOpaque_F(r*occlusion, g*occlusion, b*occlusion);
					}
					addCorner(tes, x, y, z, quad, icon, i);
				}
			}
		return drawn;
	}

	private static void addCorner(Tessellator tes, int x, int y, int z, CanonQuad quad, IIcon icon, int i)
	{
		float[] c = quad.corners;
		tes.addVertexWithUV(x+c[i], y+c[i+1], z+c[i+2], icon.getInterpolatedU(c[i+3]*16), icon.getInterpolatedV(c[i+4]*16));
	}

	/** How far a side is along an axis: x, y, z */
	private static int offset(int side, int axis)
	{
		return (side<2?1: side<4?2: 0)!=axis?0: (side&1)==1?1: -1;
	}

	/**
	 * Blends the light of the blocks around a point on the outside of a block, like the game does it for whole blocks
	 * @return the ambient occlusion
	 */
	private static float setSmoothLight(Tessellator tes, IBlockAccess world, int x, int y, int z, Block block, CanonQuad quad, int corner)
	{
		int side = quad.borderSide;
		int axisA = side<2?0: side<4?0: 2;
		int axisB = side<2?2: 1;
		float a = quad.corners[corner+axisA], b = quad.corners[corner+axisB];
		x += offset(side, 0);
		y += offset(side, 1);
		z += offset(side, 2);
		int center = block.getMixedBrightnessForBlock(world, x, y, z);
		float sky = 0, light = 0, occlusion = 0;
		for(int i=0; i<4; i++)
		{
			float weight = ((i&1)==1?a: 1-a)*((i&2)==2?b: 1-b);
			if(weight<=0)
				continue;
			int da = (i&1)==1?1: -1, db = (i&2)==2?1: -1;
			for(int j=0; j<4; j++)
			{
				int sx = x, sy = y, sz = z;
				if((j&1)==1)
				{
					if(axisA==0)
						sx += da;
					else
						sz += da;
				}
				if((j&2)==2)
				{
					if(axisB==1)
						sy += db;
					else
						sz += db;
				}
				int sample = block.getMixedBrightnessForBlock(world, sx, sy, sz);
				if(sample==0)
					sample = center;
				sky += (sample>>16&255)*weight/4;
				light += (sample&255)*weight/4;
				occlusion += world.getBlock(sx, sy, sz).getAmbientOcclusionLightValue()*weight/4;
			}
		}
		tes.setBrightness((int)sky<<16|(int)light);
		return Math.min(1, occlusion);
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId)
	{
		return true;
	}
	@Override
	public int getRenderId()
	{
		return renderID;
	}
}
