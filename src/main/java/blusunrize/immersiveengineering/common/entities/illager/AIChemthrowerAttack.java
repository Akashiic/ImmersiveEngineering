package blusunrize.immersiveengineering.common.entities.illager;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.entities.EntityChemthrowerShot;
import blusunrize.immersiveengineering.common.items.ItemChemthrower;
import net.minecraft.util.Vec3;

import java.util.Random;

/** Sprays burning ethanol for two seconds */
public class AIChemthrowerAttack extends AIShieldCombat<EntityBulwark>
{
	private static final int SHOTS = 8;
	private static final float SCATTER = .15f;
	private static final int DURATION = 40;
	private int counter = -1;

	public AIChemthrowerAttack(EntityBulwark mob, float radius)
	{
		super(mob, radius, new int[]{120, 180}, new int[]{0, 1});
	}

	@Override
	protected boolean isHoldingWeapon()
	{
		return mob.getHeldItem()!=null&&mob.getHeldItem().getItem() instanceof ItemChemthrower;
	}
	@Override
	protected boolean performAttack()
	{
		counter++;
		Vec3 look = mob.getLookVec();
		Random random = mob.getRNG();
		for(int i = 0; i < SHOTS; i++)
		{
			Vec3 way = look.addVector(random.nextGaussian()*SCATTER, random.nextGaussian()*SCATTER, random.nextGaussian()*SCATTER);
			EntityChemthrowerShot shot = new EntityChemthrowerShot(mob.worldObj, mob, way.xCoord*.25, way.yCoord*.25, way.zCoord*.25, IEContent.fluidEthanol);
			shot.motionX = mob.motionX+way.xCoord;
			shot.motionY = mob.motionY+way.yCoord;
			shot.motionZ = mob.motionZ+way.zCoord;
			shot.setFire(10);
			mob.worldObj.spawnEntityInWorld(shot);
		}
		if(counter%4==0)
			mob.playSound("immersiveengineering:spray_fire", .5f, 1.5f);
		if(counter < DURATION)
			return false;
		counter = 0;
		return true;
	}
}
