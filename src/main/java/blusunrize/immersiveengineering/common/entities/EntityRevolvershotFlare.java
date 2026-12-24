package blusunrize.immersiveengineering.common.entities;

import blusunrize.immersiveengineering.common.items.bullets.FlareBullet;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Flies for two seconds, then bursts and sinks slowly. What it hits before that burns */
public class EntityRevolvershotFlare extends EntityRevolvershot
{
	private static final int FLIGHT_TIME = 40;

	public EntityRevolvershotFlare(World world)
	{
		super(world);
		setTickLimit(400);
	}

	public int getColour()
	{
		return FlareBullet.getFlareColour(getCartridge());
	}

	@Override
	public void onUpdate()
	{
		super.onUpdate();
		if(worldObj.isRemote)
		{
			spawnParticle(0, 0, 0);
			if(ticksExisted>FLIGHT_TIME)
				for(int i=0; i<20; i++)
					spawnParticle(rand.nextDouble()-.5, rand.nextDouble()-.5, rand.nextDouble()-.5);
		}
		if(ticksExisted==FLIGHT_TIME)
		{
			motionX = motionZ = 0;
			motionY = -.1;
			burst();
		}
	}

	@Override
	protected void onImpact(MovingObjectPosition mop)
	{
		if(ticksExisted<=FLIGHT_TIME)
		{
			if(!worldObj.isRemote)
				if(mop.entityHit!=null)
				{
					if(!mop.entityHit.isImmuneToFire())
						mop.entityHit.setFire(8);
				}
				else
				{
					ForgeDirection side = ForgeDirection.getOrientation(mop.sideHit);
					int x = mop.blockX+side.offsetX, y = mop.blockY+side.offsetY, z = mop.blockZ+side.offsetZ;
					if(worldObj.isAirBlock(x, y, z))
						worldObj.setBlock(x, y, z, Blocks.fire);
				}
			burst();
		}
		setDead();
	}

	private void burst()
	{
		if(worldObj.isRemote)
			for(int i=0; i<80; i++)
			{
				double size = i>40?2: 1;
				spawnParticle((rand.nextDouble()-.5)*size, (rand.nextDouble()-.5)*size, (rand.nextDouble()-.5)*size);
			}
	}
	private void spawnParticle(double x, double y, double z)
	{
		int colour = getColour();
		//the particle takes its colour as motion, and 0 as red
		worldObj.spawnParticle("reddust", posX+x, posY+y, posZ+z, Math.max(.001, (colour>>16&255)/255d), (colour>>8&255)/255d, (colour&255)/255d);
	}
}
