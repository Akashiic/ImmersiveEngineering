package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.common.blocks.shaped.BlockIESign;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

/** Signs and hanging signs, with the canonical textures */
public class TileRenderSign extends TileEntitySpecialRenderer
{
	private final ModelSign sign = new ModelSign();
	private final HangingModel hanging = new HangingModel();

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		if(!(tile.getBlockType() instanceof BlockIESign))
			return;
		BlockIESign block = (BlockIESign)tile.getBlockType();
		int meta = tile.getBlockMetadata();
		float turn = !block.onWall?meta*22.5f: meta==2?180: meta==4?90: meta==5?-90: 0;
		GL11.glPushMatrix();
		this.bindTexture(new ResourceLocation("immersiveengineering", "textures/entity/signs/"+(block.hanging?"hanging/": "")+block.metal+".png"));
		float textScale;
		if(block.hanging)
		{
			GL11.glTranslated(x+.5, y+.9375, z+.5);
			GL11.glRotatef(-turn, 0, 1, 0);
			GL11.glTranslatef(0, -.3125f, 0);
			GL11.glPushMatrix();
			GL11.glScalef(1, -1, -1);
			boolean straight = !block.onWall&&meta%4==0&&!(tile.getWorldObj()!=null&&isChained(tile));
			hanging.render(block.onWall, block.onWall||straight);
			GL11.glPopMatrix();
			GL11.glTranslatef(0, -.32f, .073f);
			textScale = .9f/64;
		}
		else
		{
			float scale = 2/3f;
			GL11.glTranslated(x+.5, y+.5, z+.5);
			GL11.glRotatef(-turn, 0, 1, 0);
			if(block.onWall)
				GL11.glTranslatef(0, -.3125f, -.4375f);
			sign.signStick.showModel = !block.onWall;
			GL11.glPushMatrix();
			GL11.glScalef(scale, -scale, -scale);
			sign.renderSign();
			GL11.glPopMatrix();
			textScale = scale/60;
			GL11.glTranslatef(0, .5f*scale, .07f*scale);
		}
		drawText((TileEntitySign)tile, textScale, block.hanging?9: 10);
		GL11.glPopMatrix();
	}
	/** Below another hanging sign or a thin block, both chains meet in the middle */
	private static boolean isChained(TileEntity tile)
	{
		return !tile.getWorldObj().getBlock(tile.xCoord, tile.yCoord+1, tile.zCoord).isSideSolid(tile.getWorldObj(), tile.xCoord, tile.yCoord+1, tile.zCoord, ForgeDirection.DOWN);
	}

	private void drawText(TileEntitySign tile, float scale, int lineHeight)
	{
		FontRenderer font = this.func_147498_b();
		GL11.glScalef(scale, -scale, scale);
		GL11.glNormal3f(0, 0, -scale);
		GL11.glDepthMask(false);
		for(int i=0; i<tile.signText.length; i++)
		{
			String line = tile.signText[i];
			if(i==tile.lineBeingEdited)
				line = "> "+line+" <";
			font.drawString(line, -font.getStringWidth(line)/2, i*lineHeight-tile.signText.length*lineHeight/2, 0);
		}
		GL11.glDepthMask(true);
		GL11.glColor4f(1, 1, 1, 1);
	}

	private static class HangingModel extends ModelBase
	{
		private final ModelRenderer board;
		private final ModelRenderer plank;
		private final ModelRenderer[] chains = new ModelRenderer[4];
		private final ModelRenderer vChains;

		HangingModel()
		{
			this.textureWidth = 64;
			this.textureHeight = 32;
			this.board = new ModelRenderer(this, 0, 12);
			board.addBox(-7, 0, -1, 14, 10, 2);
			this.plank = new ModelRenderer(this, 0, 0);
			plank.addBox(-8, -6, -2, 16, 2, 4);
			for(int i=0; i<4; i++)
			{
				chains[i] = new ModelRenderer(this, i%2==0?0: 6, 6);
				chains[i].addBox(-1.5f, 0, 0, 3, 6, 0);
				chains[i].setRotationPoint(i<2?-5: 5, -6, 0);
				chains[i].rotateAngleY = (float)(i%2==0?-Math.PI/4: Math.PI/4);
			}
			this.vChains = new ModelRenderer(this, 14, 6);
			vChains.addBox(-6, -6, 0, 12, 6, 0);
		}

		void render(boolean withPlank, boolean straight)
		{
			board.render(.0625f);
			if(withPlank)
				plank.render(.0625f);
			GL11.glDisable(GL11.GL_CULL_FACE);
			if(straight)
				for(ModelRenderer chain : chains)
					chain.render(.0625f);
			else
				vChains.render(.0625f);
			GL11.glEnable(GL11.GL_CULL_FACE);
		}
	}
}
