package blusunrize.immersiveengineering.client.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/** A wave that needs a given time to get from one place to another */
public class EntityFXVibration extends EntityFX
{
	private static final ResourceLocation TEXTURE = new ResourceLocation("immersiveengineering", "textures/particles/vibration.png");
	private final Vec3 target;

	public EntityFXVibration(World world, double x, double y, double z, double targetX, double targetY, double targetZ, int time)
	{
		super(world, x, y, z);
		this.motionX = this.motionY = this.motionZ = 0;
		this.target = Vec3.createVectorHelper(targetX, targetY, targetZ);
		this.particleMaxAge = time;
		this.noClip = true;
	}

	@Override
	public int getFXLayer()
	{
		return 3;
	}
	@Override
	public int getBrightnessForRender(float partialTicks)
	{
		return 240;
	}
	@Override
	public void onUpdate()
	{
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		if(particleAge++>=particleMaxAge)
		{
			setDead();
			return;
		}
		double part = 1D/(particleMaxAge-particleAge+1);
		setPosition(posX+(target.xCoord-posX)*part, posY+(target.yCoord-posY)*part, posZ+(target.zCoord-posZ)*part);
	}
	@Override
	public void renderParticle(Tessellator tes, float partialTicks, float rotationX, float rotationXZ, float rotationZ, float rotationYZ, float rotationXY)
	{
		double x = prevPosX+(posX-prevPosX)*partialTicks, y = prevPosY+(posY-prevPosY)*partialTicks, z = prevPosZ+(posZ-prevPosZ)*partialTicks;
		double dx = target.xCoord-x, dy = target.yCoord-y, dz = target.zCoord-z;
		float yaw = (float)Math.toDegrees(Math.atan2(dx, dz));
		float pitch = (float)Math.toDegrees(Math.atan2(dy, Math.sqrt(dx*dx+dz*dz)));
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_COLOR_BUFFER_BIT);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glPushMatrix();
		GL11.glTranslated(x-interpPosX, y-interpPosY, z-interpPosZ);
		GL11.glRotatef(yaw, 0, 1, 0);
		GL11.glRotatef(-pitch, 1, 0, 0);
		//It lies along its way and rolls a little
		GL11.glRotatef(57*(float)Math.sin((particleAge+partialTicks-6.2832F)*.05F)*2, 0, 0, 1);
		int frame = particleAge/2%4;
		for(int i=0; i<2; i++)
		{
			tes.startDrawingQuads();
			tes.setBrightness(240);
			tes.setColorOpaque_F(1, 1, 1);
			tes.addVertexWithUV(-.3, 0, -.3, 0, (frame+1)/4F);
			tes.addVertexWithUV(.3, 0, -.3, 1, (frame+1)/4F);
			tes.addVertexWithUV(.3, 0, .3, 1, frame/4F);
			tes.addVertexWithUV(-.3, 0, .3, 0, frame/4F);
			tes.draw();
			GL11.glRotatef(90, 0, 0, 1);
		}
		GL11.glPopMatrix();
		GL11.glPopAttrib();
	}
}
