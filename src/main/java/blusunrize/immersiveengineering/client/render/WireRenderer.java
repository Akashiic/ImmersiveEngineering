package blusunrize.immersiveengineering.client.render;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.api.wires.CatenaryData;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.client.ClientWires;

/** Draws the wires at their ends. Each is a display list, which is made again now and then for the light */
public class WireRenderer extends TileEntitySpecialRenderer
{
	private static final int REFRESH_TICKS = 20;
	private static final int UNUSED_TICKS = 100;
	private static final Map<Connection, Drawn> DRAWN = new HashMap<Connection, Drawn>();
	public static IIcon icon;

	private static class Drawn
	{
		final int list = GL11.glGenLists(1);
		CatenaryData catenary;
		int light;
		long nextCheck;
		long lastUse;
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partial)
	{
		renderWires(tile, x, y, z);
	}
	/** For tiles that draw something else as well */
	public static void renderWires(TileEntity tile, double x, double y, double z)
	{
		World world = tile.getWorldObj();
		if(world==null || !(tile instanceof IImmersiveConnectable))
			return;
		GlobalWireNetwork net = GlobalWireNetwork.getNetwork(world);
		boolean prepared = false;
		for(ConnectionPoint point : ((IImmersiveConnectable)tile).getConnectionPoints())
		{
			LocalWireNetwork local = net.getNullableLocalNet(point);
			if(local==null)
				continue;
			for(Connection connection : local.getConnections(point))
			{
				if(connection.isInternal())
					continue;
				ConnectionPoint a = connection.getEndA();
				if(!a.equals(point) && world.getTileEntity(a.getX(), a.getY(), a.getZ()) instanceof IImmersiveConnectable)
					continue;
				if(!prepared)
				{
					prepare();
					prepared = true;
				}
				GL11.glPushMatrix();
				GL11.glTranslated(x+a.getX()-tile.xCoord, y+a.getY()-tile.yCoord, z+a.getZ()-tile.zCoord);
				draw(world, connection);
				GL11.glPopMatrix();
			}
		}
		if(prepared)
			GL11.glPopAttrib();
	}
	private static void prepare()
	{
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_LIGHTING_BIT|GL11.GL_CURRENT_BIT);
		ClientUtils.bindAtlas(0);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glShadeModel(GL11.GL_SMOOTH);
	}

	private static void draw(World world, Connection connection)
	{
		Drawn drawn = DRAWN.get(connection);
		if(drawn==null)
			DRAWN.put(connection, drawn = new Drawn());
		long now = world.getTotalWorldTime();
		drawn.lastUse = now;
		if(drawn.catenary!=connection.getCatenaryData() || now>=drawn.nextCheck || now<drawn.nextCheck-REFRESH_TICKS)
		{
			int[] light = getLight(world, connection);
			int hash = Arrays.hashCode(light);
			if(drawn.catenary!=connection.getCatenaryData() || drawn.light!=hash)
			{
				GL11.glNewList(drawn.list, GL11.GL_COMPILE);
				Tessellator tes = Tessellator.instance;
				tes.startDrawingQuads();
				addWire(tes, connection, connection.type.getRenderDiameter()/2, connection.type.getColour(connection), light);
				tes.draw();
				GL11.glEndList();
			}
			drawn.catenary = connection.getCatenaryData();
			drawn.light = hash;
			drawn.nextCheck = now+REFRESH_TICKS;
		}
		GL11.glCallList(drawn.list);
	}
	private static int[] getLight(World world, Connection connection)
	{
		int[] light = new int[Connection.RENDER_POINTS_PER_WIRE+1];
		ConnectionPoint a = connection.getEndA();
		for(int i=0; i<light.length; i++)
		{
			Vec3 point = connection.getCatenaryData().getRenderPoint(i);
			int x = a.getX()+MathHelper.floor_double(point.xCoord), y = a.getY()+MathHelper.floor_double(point.yCoord), z = a.getZ()+MathHelper.floor_double(point.zCoord);
			light[i] = world.getLightBrightnessForSkyBlocks(x, y, z, 0);
		}
		return light;
	}
	public static void addWire(Tessellator tes, Connection connection, double radius, int colour, int[] light)
	{
		addWire(tes, connection.getCatenaryData(), radius, colour, light);
	}
	static void addWire(Tessellator tes, CatenaryData catenary, double radius, int colour, int[] light)
	{
		Vec3 horizontal = catenary.isVertical?WireUtils.vec(1, 0, 0): WireUtils.vec(-catenary.delta.zCoord, 0, catenary.delta.xCoord).normalize();
		for(int i=0; i<Connection.RENDER_POINTS_PER_WIRE; i++)
		{
			Vec3 start = catenary.getRenderPoint(i), end = catenary.getRenderPoint(i+1);
			Vec3 along = WireUtils.vec(start.xCoord-end.xCoord, start.yCoord-end.yCoord, start.zCoord-end.zCoord);
			Vec3 vertical = along.crossProduct(horizontal).normalize();
			addQuad(tes, start, end, horizontal, radius, colour, vertical, light[i], light[i+1]);
			addQuad(tes, start, end, vertical, -radius, colour, horizontal, light[i], light[i+1]);
		}
	}
	/** Can be seen from both sides, lit like a block from each */
	private static void addQuad(Tessellator tes, Vec3 start, Vec3 end, Vec3 side, double radius, int colour, Vec3 normal, int lightStart, int lightEnd)
	{
		double x = side.xCoord*radius, y = side.yCoord*radius, z = side.zCoord*radius;
		double[][] corners = {
				{start.xCoord+x, start.yCoord+y, start.zCoord+z, icon.getMinU(), icon.getMinV()},
				{end.xCoord+x, end.yCoord+y, end.zCoord+z, icon.getMaxU(), icon.getMinV()},
				{end.xCoord-x, end.yCoord-y, end.zCoord-z, icon.getMaxU(), icon.getMaxV()},
				{start.xCoord-x, start.yCoord-y, start.zCoord-z, icon.getMinU(), icon.getMaxV()}
		};
		for(int face=0; face<2; face++)
		{
			double sign = face==0?1: -1;
			double shade = getShade(normal.xCoord*sign, normal.yCoord*sign, normal.zCoord*sign);
			tes.setColorOpaque((int)((colour>>16&255)*shade), (int)((colour>>8&255)*shade), (int)((colour&255)*shade));
			for(int i=0; i<4; i++)
			{
				int corner = face==0?i: 3-i;
				tes.setBrightness(corner==0||corner==3?lightStart: lightEnd);
				double[] c = corners[corner];
				tes.addVertexWithUV(c[0], c[1], c[2], c[3], c[4]);
			}
		}
	}
	private static double getShade(double x, double y, double z)
	{
		return Math.min(1, x*x*.6+y*y*(y>0?1: .5)+z*z*.8);
	}

	@SubscribeEvent
	public void onClientTick(ClientTickEvent event)
	{
		if(event.phase!=Phase.END || DRAWN.isEmpty())
			return;
		World world = ClientUtils.mc().theWorld;
		Iterator<Drawn> it = DRAWN.values().iterator();
		while(it.hasNext())
		{
			Drawn drawn = it.next();
			if(world==null || Math.abs(world.getTotalWorldTime()-drawn.lastUse)>UNUSED_TICKS)
			{
				GL11.glDeleteLists(drawn.list, 1);
				it.remove();
			}
		}
	}
	/** The place of the texture changed */
	public static void onTexturesLoaded()
	{
		for(Drawn drawn : DRAWN.values())
			drawn.catenary = null;
	}

	/** Shows in red which wires could not be placed, and what is in their way */
	@SubscribeEvent
	public void onWorldRendered(RenderWorldLastEvent event)
	{
		if(ClientWires.FAILED.isEmpty())
			return;
		GL11.glPushMatrix();
		GL11.glTranslated(-RenderManager.renderPosX, -RenderManager.renderPosY, -RenderManager.renderPosZ);
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_CURRENT_BIT|GL11.GL_LINE_BIT|GL11.GL_COLOR_BUFFER_BIT);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		GL11.glLineWidth(4);
		Tessellator tes = Tessellator.instance;
		for(Map.Entry<Connection, ClientWires.Failed> entry : ClientWires.FAILED.entrySet())
		{
			ConnectionPoint a = entry.getKey().getEndA();
			int time = entry.getValue().time;
			tes.startDrawing(GL11.GL_LINE_STRIP);
			for(int i=0; i<=Connection.RENDER_POINTS_PER_WIRE; i++)
			{
				double alpha = Math.min((2+Math.sin((time+i*8)*Math.PI/40))/3, time/20.);
				Vec3 point = entry.getKey().getCatenaryData().getRenderPoint(i);
				tes.setColorRGBA_F(1, 0, 0, (float)alpha);
				tes.addVertex(a.getX()+point.xCoord, a.getY()+point.yCoord, a.getZ()+point.zCoord);
			}
			tes.draw();
			tes.startDrawingQuads();
			tes.setColorRGBA(255, 0, 0, 128);
			for(ChunkCoordinates pos : entry.getValue().blocking)
				addBox(tes, pos.posX-.001, pos.posY-.001, pos.posZ-.001, 1.002);
			tes.draw();
		}
		GL11.glPopAttrib();
		GL11.glPopMatrix();
	}
	private static void addBox(Tessellator tes, double x, double y, double z, double size)
	{
		for(int axis=0; axis<3; axis++)
			for(int side=0; side<2; side++)
				for(int corner=0; corner<4; corner++)
				{
					double a = corner==1||corner==2?size: 0, b = corner>=2?size: 0, c = side*size;
					tes.addVertex(x+(axis==0?c: a), y+(axis==1?c: axis==0?a: b), z+(axis==2?c: b));
				}
	}
}
