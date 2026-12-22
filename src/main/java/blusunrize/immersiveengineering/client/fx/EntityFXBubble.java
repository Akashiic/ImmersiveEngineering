package blusunrize.immersiveengineering.client.fx;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

/** A bubble that comes out of a fluid in a machine */
public class EntityFXBubble extends EntityFX
{
	public EntityFXBubble(World world, double x, double y, double z)
	{
		super(world, x, y, z);
		this.setParticleTextureIndex(32);
		this.setSize(.02f, .02f);
		this.particleScale *= rand.nextFloat()*.6f+.2f;
		this.motionX = (Math.random()*2-1)*.02;
		this.motionY = (Math.random()*2-1)*.02;
		this.motionZ = (Math.random()*2-1)*.02;
		this.particleMaxAge = (int)(8/(Math.random()*.8+.2));
	}

	@Override
	public void onUpdate()
	{
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		motionY += .002;
		moveEntity(motionX, motionY, motionZ);
		motionX *= .85;
		motionY *= .85;
		motionZ *= .85;
		if(particleMaxAge--<=0)
			setDead();
	}
}
