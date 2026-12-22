package blusunrize.immersiveengineering.client.fx;

import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;

/** A drop of any fluid */
public class EntityFXFluidSplash extends EntityFX
{
	public EntityFXFluidSplash(World world, FluidStack fluid, double x, double y, double z)
	{
		super(world, x, y, z, 0, 0, 0);
		this.motionX *= .3;
		this.motionY = Math.random()*.2+.1;
		this.motionZ *= .3;
		this.setSize(.01f, .01f);
		this.particleGravity = .06f;
		this.particleMaxAge = (int)(8/(Math.random()*.8+.2));
		this.particleScale *= .375f;
		IIcon icon = fluid.getFluid().getIcon(fluid);
		if(icon!=null)
			this.setParticleIcon(icon);
		int color = fluid.getFluid().getColor(fluid);
		this.setRBGColorF((color>>16&255)/255f, (color>>8&255)/255f, (color&255)/255f);
	}

	@Override
	public int getFXLayer()
	{
		return 1;
	}
	@Override
	public void onUpdate()
	{
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		motionY -= particleGravity;
		moveEntity(motionX, motionY, motionZ);
		motionX *= .98;
		motionY *= .98;
		motionZ *= .98;
		if(particleMaxAge--<=0)
			setDead();
		if(onGround)
		{
			if(Math.random()<.5)
				setDead();
			motionX *= .7;
			motionZ *= .7;
		}
		int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
		Material material = worldObj.getBlock(x, y, z).getMaterial();
		if((material.isLiquid()||material.isSolid())&&posY<y+worldObj.getBlock(x, y, z).getBlockBoundsMaxY())
			setDead();
	}
}
