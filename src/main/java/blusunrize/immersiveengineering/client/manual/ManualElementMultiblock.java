package blusunrize.immersiveengineering.client.manual;

import blusunrize.immersiveengineering.api.MultiblockHandler.IMultiblock;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.SpecialManualElements;
import blusunrize.lib.manual.gui.GuiButtonManualNavigation;
import blusunrize.lib.manual.gui.ManualButton;
import blusunrize.lib.manual.gui.ManualScreen;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.ForgeHooksClient;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

/** A multiblock that is put together block by block and can be turned with the mouse */
public class ManualElementMultiblock extends SpecialManualElements
{
	private static final int STEP_TIME = 500;
	private static final String TICK = EnumChatFormatting.GREEN+""+EnumChatFormatting.BOLD+"\u2713"+EnumChatFormatting.RESET+" ";
	private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

	private final IMultiblock multiblock;
	private final StructureWorld world = new StructureWorld();
	private final RenderBlocks blockRenderer = new RenderBlocks(world);
	private final float scale;
	private final float centerX;
	private final float centerY;
	private final int height;

	private final Matrix4f rotation = new Matrix4f();
	private boolean running = true;
	private boolean showCompleted;
	/** Everything up to it is visible */
	private int lastBlock;
	/** -1 for all */
	private int layer = -1;
	private long lastStep = -1;
	private List<String> materials;

	public ManualElementMultiblock(ManualInstance manual, IMultiblock multiblock)
	{
		super(manual);
		this.multiblock = multiblock;
		multiblock.placeForManual(world);
		lastBlock = getBlockCount();
		world.filter = index -> index<=lastBlock;
		float diagonal = (float)Math.sqrt(world.width*world.width+world.height*world.height+world.depth*world.depth);
		scale = multiblock.getManualScale();
		centerX = 60+world.depth/2f;
		centerY = 35+diagonal/2;
		height = (int)(centerY+scale*diagonal/2);
		rotation.rotate((float)Math.toRadians(25), new Vector3f(1, 0, 0));
		rotation.rotate((float)Math.toRadians(-45), new Vector3f(0, 1, 0));
	}

	private int getBlockCount()
	{
		return world.width*world.height*world.depth;
	}
	private void showLayer(int layer)
	{
		this.layer = layer;
		lastBlock = layer<0?getBlockCount(): (layer+1)*world.width*world.depth-1;
	}
	private void step()
	{
		int start = lastBlock;
		do
			lastBlock = lastBlock+1>=getBlockCount()?0: lastBlock+1;
		while(world.isEmpty(lastBlock)&&lastBlock!=start);
	}

	@Override
	public void onOpened(ManualScreen gui, int x, int y, List<ManualButton> pageButtons)
	{
		boolean formed = multiblock.canRenderFormedStructure();
		int middle = y+(int)centerY;
		GuiButtonManualNavigation[] pause = new GuiButtonManualNavigation[1];
		pause[0] = new GuiButtonManualNavigation(gui, x+4, middle-(formed?11: 5), 10, 10, running?4: 5, () -> {
			running = !running;
			lastStep = -1;
			pause[0].type = running?4: 5;
		});
		pageButtons.add(pause[0]);
		if(world.height>1)
		{
			pageButtons.add(new GuiButtonManualNavigation(gui, x+4, middle-(formed?14: 8)-16, 10, 16, 3, () -> showLayer(Math.min(layer+1, world.height-1))));
			pageButtons.add(new GuiButtonManualNavigation(gui, x+4, middle+(formed?14: 8), 10, 16, 2, () -> showLayer(Math.max(layer-1, -1))));
		}
		if(formed)
			pageButtons.add(new GuiButtonManualNavigation(gui, x+4, middle+1, 10, 10, 6, () -> showCompleted = !showCompleted));
		listMaterials();
		super.onOpened(gui, x, y, pageButtons);
	}
	private void listMaterials()
	{
		ItemStack[] needed = multiblock.getTotalMaterials();
		materials = null;
		if(needed==null)
			return;
		boolean[] owned = new boolean[needed.length];
		boolean ownsAny = false;
		int digits = 1;
		for(int i = 0; i<needed.length; i++)
		{
			int missing = needed[i].stackSize;
			for(ItemStack stack : ManualUtils.mc().thePlayer.inventory.mainInventory)
				if(stack!=null&&stack.isItemEqual(needed[i]))
					missing -= stack.stackSize;
			owned[i] = missing<=0;
			ownsAny |= owned[i];
			digits = Math.max(digits, Integer.toString(needed[i].stackSize).length());
		}
		materials = new ArrayList<String>();
		materials.add(I18n.format("desc.immersiveengineering.info.reqMaterial"));
		for(int i = 0; i<needed.length; i++)
			materials.add((owned[i]?TICK: ownsAny?"   ": "")+EnumChatFormatting.GRAY+String.format("%0"+digits+"d", needed[i].stackSize)+"x "
					+EnumChatFormatting.RESET+needed[i].getRarity().rarityColor+needed[i].getDisplayName());
	}

	@Override
	public void render(ManualScreen gui, int x, int y, int mouseX, int mouseY)
	{
		long time = System.currentTimeMillis();
		if(lastStep<0)
			lastStep = time;
		else if(running&&time-lastStep>STEP_TIME)
		{
			step();
			lastStep = time;
		}

		GL11.glPushMatrix();
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glTranslatef(x+centerX, y+centerY, Math.max(world.height, Math.max(world.width, world.depth)));
		GL11.glScalef(scale, -scale, 1);
		RenderHelper.enableGUIStandardItemLighting();
		MATRIX.clear();
		rotation.store(MATRIX);
		MATRIX.flip();
		GL11.glMultMatrix(MATRIX);
		GL11.glRotatef(90, 0, 1, 0);
		if(showCompleted&&multiblock.canRenderFormedStructure())
		{
			GL11.glDisable(GL11.GL_LIGHTING);
			multiblock.renderFormedStructure();
		}
		else
		{
			GL11.glTranslatef(-world.width/2f, -world.height/2f, -world.depth/2f);
			renderBlocks();
		}
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glPopMatrix();

		if(materials!=null)
		{
			int textY = y+height/2-4;
			manual.fontRenderer.drawString("?", x+116, textY, manual.getTextColour());
			if(mouseX>=x+116&&mouseX<x+122&&mouseY>=textY&&mouseY<textY+8)
				gui.showTooltip(materials);
		}
	}
	private void renderBlocks()
	{
		Minecraft mc = ManualUtils.mc();
		for(int pass = 0; pass<2; pass++)
		{
			ForgeHooksClient.setRenderPass(pass);
			for(int y = 0; y<world.height; y++)
				for(int x = 0; x<world.width; x++)
					for(int z = 0; z<world.depth; z++)
					{
						TileEntity tile = world.getTileEntity(x, y, z);
						if(tile!=null&&tile.shouldRenderInPass(pass)&&TileEntityRendererDispatcher.instance.hasSpecialRenderer(tile))
						{
							TileEntityRendererDispatcher.instance.field_147553_e = mc.renderEngine;
							GL11.glEnable(GL11.GL_LIGHTING);
							TileEntityRendererDispatcher.instance.renderTileEntityAt(tile, x, y, z, 0);
						}
					}
			GL11.glDisable(GL11.GL_LIGHTING);
			GL11.glEnable(GL11.GL_BLEND);
			OpenGlHelper.glBlendFunc(770, 771, 1, 0);
			GL11.glColor4f(1, 1, 1, 1);
			ClientUtils.bindAtlas(0);
			int light = mc.gameSettings.ambientOcclusion;
			mc.gameSettings.ambientOcclusion = 0;
			Tessellator.instance.startDrawingQuads();
			for(int y = 0; y<world.height; y++)
				for(int x = 0; x<world.width; x++)
					for(int z = 0; z<world.depth; z++)
						renderBlock(x, y, z, pass);
			Tessellator.instance.draw();
			mc.gameSettings.ambientOcclusion = light;
			markTrigger(pass);
		}
		ForgeHooksClient.setRenderPass(-1);
	}
	private void renderBlock(int x, int y, int z, int pass)
	{
		Block block = world.getBlock(x, y, z);
		if(block!=Blocks.air&&block.canRenderInPass(pass))
			blockRenderer.renderBlockByRenderType(block, x, y, z);
	}
	/** The block to be hit with the hammer is red */
	private void markTrigger(int pass)
	{
		ChunkCoordinates trigger = multiblock.getTriggerForManual();
		if(trigger==null)
			return;
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDepthFunc(GL11.GL_EQUAL);
		GL11.glColor4f(1, 0, 0, .3f);
		Tessellator.instance.startDrawingQuads();
		Tessellator.instance.disableColor();
		renderBlock(trigger.posX, trigger.posY, trigger.posZ, pass);
		Tessellator.instance.draw();
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glDepthFunc(GL11.GL_LEQUAL);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
	}

	@Override
	public void mouseDragged(int x, int y, int clickX, int clickY, int mouseX, int mouseY, int lastX, int lastY, int mouseButton)
	{
		if(clickX<40||clickX>=144||mouseX<20||mouseX>=164||clickY<30||clickY>=130||mouseY<30||mouseY>=180)
			return;
		Vector3f axis = new Vector3f((mouseY-lastY)*.8f, (mouseX-lastX)*80/104f, 0);
		float angle = axis.length();
		if(angle<.03f)
			return;
		axis.normalise();
		Matrix4f turn = new Matrix4f();
		turn.rotate((float)Math.toRadians(angle), axis);
		Matrix4f.mul(turn, rotation, rotation);
	}

	@Override
	public int getPixelsTaken()
	{
		return height;
	}
}
