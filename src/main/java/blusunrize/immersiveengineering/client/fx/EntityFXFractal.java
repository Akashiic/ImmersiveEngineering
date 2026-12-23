package blusunrize.immersiveengineering.client.fx;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/** A ring of jagged lines and points that turns, grows, and then vanishes from its ends */
public class EntityFXFractal extends EntityFX
{
	private static final int POINTS = 16;
	private final double[][] points = new double[POINTS][3];
	private final int colourOut;
	private final int colourIn;

	public EntityFXFractal(World world, double x, double y, double z, Vec3 dir, double scale, int colourOut, int colourIn)
	{
		super(world, x, y, z);
		motionX = motionY = motionZ = 0;
		particleMaxAge = 10;
		noClip = true;
		this.colourOut = colourOut;
		this.colourIn = colourIn;
		for(int i = 0; i < POINTS; i++)
		{
			double along = scale*(i/(double)POINTS-.5);
			double spread = scale-.45*Math.abs((i-POINTS/2)/(POINTS/2));
			points[i][0] = dir.xCoord*along+(rand.nextDouble()-.5)*spread;
			points[i][1] = dir.yCoord*along+(rand.nextDouble()-.5)*spread;
			points[i][2] = dir.zCoord*along+(rand.nextDouble()-.5)*spread;
		}
	}

	@Override
	public int getFXLayer()
	{
		return 3;
	}
	@Override
	public void onUpdate()
	{
		if(particleAge++ >= particleMaxAge)
			setDead();
	}
	@Override
	public void renderParticle(Tessellator tes, float partialTicks, float rotationX, float rotationXZ, float rotationZ, float rotationYZ, float rotationXY)
	{
		float time = (particleAge+partialTicks)/particleMaxAge;
		int start = 0, end = POINTS;
		if(time >= .76f)
		{
			float gone = (time-.7599f)%.25f*24;
			start += (int)Math.ceil(gone);
			end -= (int)Math.floor(gone);
		}
		if(start >= end)
			return;
		float size = .3f+time*time;
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_COLOR_BUFFER_BIT|GL11.GL_LINE_BIT|GL11.GL_POINT_BIT|GL11.GL_CURRENT_BIT|GL11.GL_DEPTH_BUFFER_BIT);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDepthMask(false);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		GL11.glPushMatrix();
		GL11.glTranslated(posX-interpPosX, posY-interpPosY, posZ-interpPosZ);
		GL11.glScalef(size, size, size);
		GL11.glRotatef(180*size, 0, 1, 0);
		GL11.glLineWidth(4);
		draw(tes, GL11.GL_LINE_LOOP, start, end, colourOut);
		GL11.glLineWidth(1);
		draw(tes, GL11.GL_LINE_LOOP, start, end, colourIn);
		GL11.glPointSize(4);
		draw(tes, GL11.GL_POINTS, start, end, colourOut);
		GL11.glPointSize(1);
		draw(tes, GL11.GL_POINTS, start, end, colourIn);
		GL11.glPopMatrix();
		GL11.glPopAttrib();
	}
	private void draw(Tessellator tes, int mode, int start, int end, int colour)
	{
		tes.startDrawing(mode);
		tes.setColorRGBA_I(colour&0xffffff, colour>>>24);
		for(int i = start; i < end; i++)
			tes.addVertex(points[i][0], points[i][1], points[i][2]);
		tes.draw();
	}
}
