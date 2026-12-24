package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.client.canon.CanonModels;
import blusunrize.immersiveengineering.client.canon.CanonQuad;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;

/** Draws the moving parts of a machine */
public abstract class MachineRenderer<T extends TileEntityMachine> extends TileEntitySpecialRenderer
{
	/** Models without a turn, ready to be drawn */
	private static final Map<String, Integer> lists = new HashMap<String, Integer>();

	/**
	 * Is called with the corner of the master block as origin, turned so that the front is in the north.
	 * The machine is not mirrored here.
	 */
	protected abstract void render(T machine, float partialTicks);

	@Override
	@SuppressWarnings("unchecked")
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		TileEntityMachine machine = (TileEntityMachine)tile;
		if(!machine.isMaster())
			return;
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		turn(machine.facing);
		ClientUtils.bindAtlas(0);
		GL11.glColor3f(1, 1, 1);
		render((T)machine, partialTicks);
		GL11.glPopMatrix();
	}
	private static void turn(int facing)
	{
		GL11.glTranslatef(.5f, 0, .5f);
		GL11.glRotatef(facing==3?180: facing==4?90: facing==5?-90: 0, 0, 1, 0);
		GL11.glTranslatef(-.5f, 0, -.5f);
	}
	/** Swaps left and right around the middle of the master block. Has to be undone with {@link #endMirror}. */
	protected static void mirror()
	{
		GL11.glTranslatef(1, 0, 0);
		GL11.glScalef(-1, 1, 1);
		GL11.glCullFace(GL11.GL_FRONT);
	}
	protected static void endMirror()
	{
		GL11.glCullFace(GL11.GL_BACK);
	}

	/** Draws a model that tools/parity/bake_models.py made, or only some parts of it, like it stands in its file */
	public static void draw(String model, String... parts)
	{
		drawLook(parts.length==0?model: model+"{"+String.join(",", parts)+"}");
	}
	private static void drawLook(String look)
	{
		Integer list = lists.get(look);
		if(list==null)
		{
			list = GLAllocation.generateDisplayLists(1);
			GL11.glNewList(list, GL11.GL_COMPILE);
			Tessellator tes = Tessellator.instance;
			tes.startDrawingQuads();
			for(CanonQuad[][] part : CanonModels.getParts(look))
				for(CanonQuad quad : part[0])
					addQuad(tes, quad, quad.icon);
			tes.draw();
			GL11.glEndList();
			lists.put(look, list);
		}
		GL11.glCallList(list);
	}
	protected static void addQuad(Tessellator tes, CanonQuad quad, IIcon icon)
	{
		tes.setNormal(quad.normalX, quad.normalY, quad.normalZ);
		for(int i=0; i<20; i+=5)
			tes.addVertexWithUV(quad.corners[i], quad.corners[i+1], quad.corners[i+2], icon.getInterpolatedU(quad.corners[i+3]*16), icon.getInterpolatedV(quad.corners[i+4]*16));
	}
	/** To be called when the textures change their places */
	public static void clear()
	{
		for(Integer list : lists.values())
			GLAllocation.deleteDisplayLists(list);
		lists.clear();
	}

	/** Draws the whole machine around the origin */
	public static void renderInManual(MultiblockTemplate template)
	{
		renderInManual(template, template.master.x-template.size.x/2f, template.master.y-template.size.y/2f, template.master.z-template.size.z/2f, 0);
	}
	/** Draws the whole machine with the corner of its master block at the given place, and turned around the middle of that block */
	public static void renderInManual(MultiblockTemplate template, float x, float y, float z, float angle)
	{
		ClientUtils.bindAtlas(0);
		GL11.glPushMatrix();
		GL11.glTranslatef(x+.5f, y, z+.5f);
		GL11.glRotatef(angle, 0, 1, 0);
		GL11.glTranslatef(-.5f, 0, -.5f);
		drawLook(template.getBlock().getWholeLook());
		//Always turns, so it is not in the look of the block
		if(template==IEMultiblocks.BUCKET_WHEEL)
			TileRenderBucketWheel.renderWheel(0, false);
		GL11.glPopMatrix();
	}
}
