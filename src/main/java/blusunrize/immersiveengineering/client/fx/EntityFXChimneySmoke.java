package blusunrize.immersiveengineering.client.fx;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

/** Rises slowly and stays for a while, like the smoke of a campfire */
public class EntityFXChimneySmoke extends EntityFX
{
	public EntityFXChimneySmoke(World world, double x, double y, double z, double mx, double my, double mz)
	{
		super(world, x, y, z);
		this.setSize(.25f, .25f);
		this.particleScale = 6;
		this.particleMaxAge = rand.nextInt(50)+80;
		this.motionX = mx;
		this.motionY = my+rand.nextFloat()/500;
		this.motionZ = mz;
		this.particleAlpha = .9f;
		this.particleRed = this.particleGreen = this.particleBlue = .45f+rand.nextFloat()*.2f;
		this.noClip = false;
		this.setParticleTextureIndex(7-rand.nextInt(3));
	}

	@Override
	public void onUpdate()
	{
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		if(particleAge++>=particleMaxAge||particleAlpha<=0)
		{
			setDead();
			return;
		}
		motionX += rand.nextFloat()/5000*(rand.nextBoolean()?1: -1);
		motionZ += rand.nextFloat()/5000*(rand.nextBoolean()?1: -1);
		motionY -= 3e-6;
		moveEntity(motionX, motionY, motionZ);
		if(particleAge>=particleMaxAge-60&&particleAlpha>.01f)
			particleAlpha -= .015f;
	}
}
