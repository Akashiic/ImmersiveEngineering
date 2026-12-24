package blusunrize.immersiveengineering.client;

import blusunrize.immersiveengineering.common.items.ItemDrill;
import blusunrize.immersiveengineering.api.tool.IDrillHead;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.client.renderer.DestroyBlockProgress;
import net.minecraft.client.renderer.RenderGlobal;
import org.lwjgl.opengl.GL11;

import net.minecraft.block.Block;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorHandler;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockCatwalk;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityTurntable;
import blusunrize.immersiveengineering.common.entities.EntityIEMinecart;
import blusunrize.immersiveengineering.common.util.Utils;

/** What is shown about the block that a player looks at: texts, and arrows for tools */
public class BlockOverlays
{
	/** The cracks in blocks are listed by the entities that dig them. These numbers belong to none. */
	private static final int FIRST_DRILLED = -1000;
	private static int drilled = 0;

	private static final float[][] QUARTER_ARROW = {{.375f, 0}, {.5f, -.125f}, {.4375f, -.125f}, {.4375f, -.25f}, {.25f, -.4375f}, {0, -.4375f}, {0, -.3125f}, {.1875f, -.3125f}, {.3125f, -.1875f}, {.3125f, -.125f}, {.25f, -.125f}};
	private static final float[][] HALF_ARROW = {{.375f, 0}, {.5f, -.125f}, {.4375f, -.125f}, {.4375f, -.25f}, {.25f, -.4375f}, {-.25f, -.4375f}, {-.4375f, -.25f}, {-.4375f, -.0625f}, {-.3125f, -.0625f}, {-.3125f, -.1875f}, {-.1875f, -.3125f}, {.1875f, -.3125f}, {.3125f, -.1875f}, {.3125f, -.125f}, {.25f, -.125f}};
	/** The corners of an arrow, forwards on one side of it and backwards on the other */
	private static final float[][] ARROW = {{0, .375f}, {.3125f, .0625f}, {.125f, .0625f}, {.125f, -.375f}, {-.125f, -.375f}, {-.125f, .0625f}, {-.3125f, .0625f}};

	static void drawText(EntityPlayer player, MovingObjectPosition target, ScaledResolution resolution)
	{
		Object source = null;
		boolean hammer = false;
		if(target.typeOfHit==MovingObjectType.ENTITY && target.entityHit instanceof EntityIEMinecart)
			source = ((EntityIEMinecart<?>)target.entityHit).getContents();
		else if(target.typeOfHit==MovingObjectType.BLOCK)
		{
			source = player.worldObj.getTileEntity(target.blockX, target.blockY, target.blockZ);
			hammer = Utils.isHammer(player.getCurrentEquippedItem());
		}
		if(!(source instanceof IBlockOverlayText))
			return;
		String[] text = ((IBlockOverlayText)source).getOverlayText(player, target, hammer);
		if(text!=null)
			drawText(text, resolution);
	}
	public static void drawText(String[] text, ScaledResolution resolution)
	{
		FontRenderer font = ClientUtils.font();
		int width = 0, lines = 0;
		for(String line : text)
			if(line!=null)
			{
				width = Math.max(width, font.getStringWidth(line));
				lines++;
			}
		if(lines==0)
			return;
		int x = resolution.getScaledWidth()/2-width/2, y = resolution.getScaledHeight()/2+16;
		drawBox(x, y, width, (lines==1?-2: 0)+lines*10);
		for(String line : text)
			if(line!=null)
			{
				font.drawStringWithShadow(line, x, y, 0xffffff);
				y += 10;
			}
	}
	/** Like the box of a tooltip */
	private static void drawBox(int x, int y, int width, int height)
	{
		int left = x-3, top = y-3, right = x+width+3, bottom = y+height+3;
		int background = 0xb01c1d13, borderTop = 0x50ff5000, borderBottom = 0x507f2800;
		Gui.drawRect(left, top-1, right, top, background);
		Gui.drawRect(left, bottom, right, bottom+1, background);
		Gui.drawRect(left-1, top, right+1, bottom, background);
		Gui.drawRect(left, top, right, top+1, borderTop);
		Gui.drawRect(left, bottom-1, right, bottom, borderBottom);
		drawGradient(left, top+1, left+1, bottom-1, borderTop, borderBottom);
		drawGradient(right-1, top+1, right, bottom-1, borderTop, borderBottom);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glColor4f(1, 1, 1, 1);
	}
	private static void drawGradient(int left, int top, int right, int bottom, int from, int to)
	{
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		Tessellator tes = ClientUtils.tes();
		tes.startDrawingQuads();
		tes.setColorRGBA_I(from, from>>>24);
		tes.addVertex(right, top, 0);
		tes.addVertex(left, top, 0);
		tes.setColorRGBA_I(to, to>>>24);
		tes.addVertex(left, bottom, 0);
		tes.addVertex(right, bottom, 0);
		tes.draw();
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
	}

	/** Shows the other blocks that a drill would dig */
	static void drawDrilledBlocks(EntityPlayer player, MovingObjectPosition target, float partialTicks)
	{
		clearDrilledBlocks();
		ItemStack drill = player.getCurrentEquippedItem();
		if(drill==null || !(drill.getItem() instanceof ItemDrill) || player.isSneaking() || ItemDrill.isSingleBlockMode(drill))
			return;
		ItemStack head = ((ItemDrill)drill.getItem()).getHead(drill);
		World world = player.worldObj;
		if(head==null || !((ItemDrill)drill.getItem()).isEffective(drill, world.getBlock(target.blockX, target.blockY, target.blockZ), world.getBlockMetadata(target.blockX, target.blockY, target.blockZ)))
			return;
		RenderGlobal renderer = ClientUtils.mc().renderGlobal;
		DestroyBlockProgress progress = ClientUtils.mc().playerController.isHittingBlock?(DestroyBlockProgress)renderer.damagedBlocks.get(player.getEntityId()): null;
		double x = player.lastTickPosX+(player.posX-player.lastTickPosX)*partialTicks;
		double y = player.lastTickPosY+(player.posY-player.lastTickPosY)*partialTicks;
		double z = player.lastTickPosZ+(player.posZ-player.lastTickPosZ)*partialTicks;
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(0, 0, 0, .4f);
		GL11.glLineWidth(2);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDepthMask(false);
		for(ChunkCoordinates pos : ((IDrillHead)head.getItem()).getExtraBlocksDug(head, world, player, target))
		{
			if(!((ItemDrill)drill.getItem()).canBreakExtraBlock(world, pos.posX, pos.posY, pos.posZ, player, drill, head))
				continue;
			Block block = world.getBlock(pos.posX, pos.posY, pos.posZ);
			block.setBlockBoundsBasedOnState(world, pos.posX, pos.posY, pos.posZ);
			RenderGlobal.drawOutlinedBoundingBox(block.getSelectedBoundingBoxFromPool(world, pos.posX, pos.posY, pos.posZ).expand(.002, .002, .002).getOffsetBoundingBox(-x, -y, -z), -1);
			if(progress!=null)
			{
				int id = FIRST_DRILLED-drilled++;
				DestroyBlockProgress extra = new DestroyBlockProgress(id, pos.posX, pos.posY, pos.posZ);
				extra.setPartialBlockDamage(progress.getPartialBlockDamage());
				renderer.damagedBlocks.put(id, extra);
			}
		}
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_BLEND);
	}
	/** Takes the cracks off the blocks around that which is being dug */
	static void clearDrilledBlocks()
	{
		while(drilled>0)
			ClientUtils.mc().renderGlobal.damagedBlocks.remove(FIRST_DRILLED-(--drilled));
	}

	/** Shows how a tool or a block in the hand would be used. The offsets are from the block to the eyes. */
	static void drawHints(EntityPlayer player, MovingObjectPosition target, double x, double y, double z)
	{
		ItemStack held = player.getCurrentEquippedItem();
		if(held==null)
			return;
		World world = player.worldObj;
		int side = target.sideHit;
		boolean hammer = Utils.isHammer(held);
		TileEntity tile = world.getTileEntity(target.blockX, target.blockY, target.blockZ);
		boolean turntable = hammer && tile instanceof TileEntityTurntable && ((TileEntityTurntable)tile).getQuarters(side)!=0;
		boolean conveyor = side<2 && ConveyorHandler.isConveyor(Block.getBlockFromItem(held.getItem()));
		boolean catwalk = hammer && side==1 && player.isSneaking() && world.getBlock(target.blockX, target.blockY, target.blockZ) instanceof BlockCatwalk;
		if(!turntable && !conveyor && !catwalk)
			return;
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDepthMask(false);
		GL11.glLineWidth(2);
		if(turntable)
			drawRotation(player, side, ((TileEntityTurntable)tile).getQuarters(side));
		if(conveyor)
		{
			Block block = world.getBlock(target.blockX, target.blockY, target.blockZ);
			AxisAlignedBB box = block.getSelectedBoundingBoxFromPool(world, target.blockX, target.blockY, target.blockZ);
			double height = box==null?side: (side==0?box.minY: box.maxY)-target.blockY;
			drawCross(side==0?height-.002: height+.002);
			double hitX = target.hitVec.xCoord-target.blockX-.5, hitZ = target.hitVec.zCoord-target.blockZ-.5;
			int dirX = Math.abs(hitX)>=Math.abs(hitZ)?MathHelper.floor_double(Math.signum(hitX)): 0;
			int dirZ = dirX!=0?0: MathHelper.floor_double(Math.signum(hitZ));
			GL11.glTranslated(.5, side==0?height-.002: height+.002, .5);
			GL11.glRotated(dirX!=0?dirX*90: dirZ<0?180: 0, 0, 1, 0);
			drawArrow(ARROW, GL11.GL_TRIANGLE_FAN);
		}
		if(catwalk)
			drawCross(.127);
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
	}
	private static void drawRotation(EntityPlayer player, int side, int quarters)
	{
		boolean half = quarters==2;
		double progress = half?player.ticksExisted%40/20d: player.ticksExisted%80/40d;
		double step = (half?2: 4)*Math.PI;
		double angle = 180*(progress-Math.sin(progress*step)/step);
		GL11.glTranslated(.5, .5, .5);
		//So that up is out of the side
		switch(side)
		{
			case 0:
				GL11.glRotated(180, 1, 0, 0);
				break;
			case 1:
				break;
			default:
				GL11.glRotated(side==2?0: side==3?180: side==4?90: -90, 0, 1, 0);
				GL11.glRotated(-90, 1, 0, 0);
		}
		GL11.glTranslated(0, .502, 0);
		boolean flip = quarters==3;
		GL11.glRotated(flip?angle: -angle, 0, 1, 0);
		if(flip)
			GL11.glScaled(1, 1, -1);
		for(int i=0; i<2; i++)
		{
			drawArrow(half?HALF_ARROW: QUARTER_ARROW, GL11.GL_QUAD_STRIP);
			GL11.glRotated(180, 0, 1, 0);
		}
	}
	private static void drawArrow(float[][] corners, int mode)
	{
		Tessellator tes = ClientUtils.tes();
		tes.startDrawing(mode);
		tes.setColorRGBA_F(247/255f, 128/255f, 52/255f, .4f);
		if(mode==GL11.GL_TRIANGLE_FAN)
			for(float[] corner : corners)
				tes.addVertex(corner[0], 0, corner[1]);
		else
		{
			//Bent arrows go along both edges from their end to the tip
			int end = (corners.length-1)/2;
			for(int i=0; i<end; i++)
			{
				float[] outer = corners[end-i], inner = corners[end+1+i];
				tes.addVertex(outer[0], 0, outer[1]);
				tes.addVertex(inner[0], 0, inner[1]);
			}
			tes.addVertex(corners[0][0], 0, corners[0][1]);
			tes.addVertex(corners[0][0], 0, corners[0][1]);
		}
		tes.draw();
		tes.startDrawing(GL11.GL_LINE_LOOP);
		tes.setColorRGBA_F(0, 0, 0, .4f);
		for(float[] corner : corners)
			tes.addVertex(corner[0], 0, corner[1]);
		tes.draw();
	}
	/** Splits a side into the parts for each direction */
	private static void drawCross(double height)
	{
		Tessellator tes = ClientUtils.tes();
		tes.startDrawing(GL11.GL_LINES);
		tes.setColorRGBA_F(0, 0, 0, .4f);
		tes.addVertex(-.002, height, -.002);
		tes.addVertex(1.002, height, 1.002);
		tes.addVertex(-.002, height, 1.002);
		tes.addVertex(1.002, height, -.002);
		tes.draw();
	}
}
