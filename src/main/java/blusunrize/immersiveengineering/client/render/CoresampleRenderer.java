package blusunrize.immersiveengineering.client.render;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import blusunrize.immersiveengineering.api.crafting.StackWithChance;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.stone.CoreSample;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityCoresample;

/** Draws a core sample as a pillar with a layer for each ore, as an item and on its stand */
public class CoresampleRenderer extends TileEntitySpecialRenderer implements IItemRenderer
{
	private static final float MIN = .375f;
	private static final float MAX = .625f;

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		TileEntityCoresample sample = (TileEntityCoresample)tile;
		int facing = sample.getFacing();
		GL11.glPushMatrix();
		GL11.glTranslated(x+.5, y+.5, z+.5);
		GL11.glRotatef(facing==2?180: facing==4?-90: facing==5?90: 0, 0, 1, 0);
		GL11.glRotatef(-45, 1, 0, 0);
		GL11.glTranslatef(0, .04864f, .02903f);
		GL11.glScalef(1.5f, 1.5f, 1.5f);
		GL11.glRotatef(180, 1, 0, 0);
		draw(sample.getSample());
		GL11.glPopMatrix();
	}

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type)
	{
		return type!=ItemRenderType.FIRST_PERSON_MAP;
	}
	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper)
	{
		return type!=ItemRenderType.INVENTORY;
	}
	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data)
	{
		GL11.glPushMatrix();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		switch(type)
		{
			case INVENTORY:
				GL11.glTranslatef(8, 8, 10);
				GL11.glScalef(20, -20, 20);
				GL11.glRotatef(180, 1, 0, 0);
				GL11.glRotatef(20, 0, 1, 0);
				GL11.glRotatef(-30, 0, 0, 1);
				break;
			case ENTITY:
				scale(1.5f/ItemRenderCanon.GROUND_SCALE);
				GL11.glRotatef(180, 1, 0, 0);
				break;
			case EQUIPPED:
				GL11.glTranslatef(.5f, .5f, .5f);
				scale(.625f/ItemRenderCanon.THIRD_PERSON_SCALE);
				break;
			default:
				GL11.glTranslatef(.5f, .5f, .5f);
				scale(1/ItemRenderCanon.FIRST_PERSON_SCALE);
				GL11.glRotatef(180, 1, 0, 0);
		}
		draw(CoreSample.get(stack));
		GL11.glPopMatrix();
	}

	private static void scale(float scale)
	{
		GL11.glScalef(scale, scale, scale);
	}

	/** Around the origin */
	private static void draw(CoreSample sample)
	{
		List<IIcon> icons = new ArrayList<IIcon>();
		List<Integer> heights = new ArrayList<Integer>();
		IIcon stone = Blocks.stone.getIcon(2, 0);
		int total = 0;
		List<MineralMix> mixes = new ArrayList<MineralMix>();
		for(CoreSample.Vein vein : sample.veins)
			if(MineralMix.get(vein.mineral)!=null)
				mixes.add(MineralMix.get(vein.mineral));
		for(MineralMix mix : mixes)
		{
			stone = getIcon(mix.background, stone);
			for(StackWithChance output : mix.outputs)
			{
				int height = Math.round(16/mixes.size()*output.chance);
				icons.add(getIcon(output.stack, stone));
				heights.add(height);
				total += height;
			}
		}
		ClientUtils.bindAtlas(0);
		GL11.glColor3f(1, 1, 1);
		GL11.glPushMatrix();
		GL11.glTranslatef(-.5f, -.5f, -.5f);
		Tessellator tes = Tessellator.instance;
		tes.startDrawingQuads();
		tes.setNormal(0, -1, 0);
		quad(tes, stone, 6, 6, 10, 10, MIN, 0, MIN, MAX, 0, MIN, MAX, 0, MAX, MIN, 0, MAX);
		tes.setNormal(0, 1, 0);
		quad(tes, stone, 6, 6, 10, 10, MIN, 1, MIN, MIN, 1, MAX, MAX, 1, MAX, MAX, 1, MIN);
		if(total==0)
			drawLayer(tes, stone, 0, 1, 0, 16);
		else
		{
			float from = 0;
			for(int i = 0; i<icons.size(); i++)
			{
				int height = heights.get(i);
				int v = height>8?16-height: 8;
				float to = from+height/(float)total;
				drawLayer(tes, icons.get(i), from, to, v, v+height);
				from = to;
			}
		}
		tes.draw();
		GL11.glPopMatrix();
	}
	private static IIcon getIcon(ItemStack stack, IIcon stone)
	{
		Block block = Block.getBlockFromItem(stack.getItem());
		IIcon icon = block==Blocks.air?null: block.getIcon(2, stack.getItem().getMetadata(stack.getItemDamage()));
		return icon==null?stone: icon;
	}
	private static void drawLayer(Tessellator tes, IIcon icon, float y0, float y1, int v0, int v1)
	{
		tes.setNormal(0, 0, -1);
		quad(tes, icon, 0, v1, 4, v0, MIN, y0, MIN, MIN, y1, MIN, MAX, y1, MIN, MAX, y0, MIN);
		tes.setNormal(1, 0, 0);
		quad(tes, icon, 4, v1, 8, v0, MAX, y0, MIN, MAX, y1, MIN, MAX, y1, MAX, MAX, y0, MAX);
		tes.setNormal(0, 0, 1);
		quad(tes, icon, 8, v1, 12, v0, MAX, y0, MAX, MAX, y1, MAX, MIN, y1, MAX, MIN, y0, MAX);
		tes.setNormal(-1, 0, 0);
		quad(tes, icon, 12, v1, 16, v0, MIN, y0, MAX, MIN, y1, MAX, MIN, y1, MIN, MIN, y0, MIN);
	}
	/** @param p four corners, going up from the first to the second */
	private static void quad(Tessellator tes, IIcon icon, int u0, int v0, int u1, int v1, float... p)
	{
		for(int i = 0; i<4; i++)
			tes.addVertexWithUV(p[3*i], p[3*i+1], p[3*i+2], icon.getInterpolatedU(i<2?u0: u1), icon.getInterpolatedV(i==0||i==3?v0: v1));
	}
}
