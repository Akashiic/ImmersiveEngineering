package blusunrize.immersiveengineering.common.entities.illager;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;

/** Walks to the middle of the village that is under attack */
public class AIWalkToVillage extends EntityAIBase
{
	private static final double CLOSE_ENOUGH = 10*10;
	private final EntityEngineerIllager mob;
	private Vec3 way;

	public AIWalkToVillage(EntityEngineerIllager mob)
	{
		this.mob = mob;
		setMutexBits(1);
	}

	@Override
	public boolean shouldExecute()
	{
		if(mob.getRaid()==null||mob.getAttackTarget()!=null)
			return false;
		ChunkCoordinates center = mob.getRaid().getCenter();
		if(mob.getDistanceSq(center.posX+.5, center.posY, center.posZ+.5) < CLOSE_ENOUGH)
			return false;
		way = RandomPositionGenerator.findRandomTargetBlockTowards(mob, 15, 4, Vec3.createVectorHelper(center.posX, center.posY, center.posZ));
		return way!=null;
	}
	@Override
	public boolean continueExecuting()
	{
		return mob.getAttackTarget()==null&&!mob.getNavigator().noPath();
	}
	@Override
	public void startExecuting()
	{
		mob.getNavigator().tryMoveToXYZ(way.xCoord, way.yCoord, way.zCoord, 1);
	}
}
