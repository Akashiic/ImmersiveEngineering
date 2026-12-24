package blusunrize.immersiveengineering.common.blocks.connectors;

import net.minecraft.util.MathHelper;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;

/** Sends a villager into the nearest house for a while */
class SirenAlarm extends EntityAIBase
{
	private static final int DURATION = 300;

	private final EntityVillager villager;
	private int ticksLeft;

	private SirenAlarm(EntityVillager villager)
	{
		this.villager = villager;
		setMutexBits(1);
	}
	static void start(EntityVillager villager)
	{
		for(Object entry : villager.tasks.taskEntries)
		{
			EntityAIBase task = ((EntityAITasks.EntityAITaskEntry)entry).action;
			if(task instanceof SirenAlarm)
			{
				((SirenAlarm)task).ticksLeft = DURATION;
				return;
			}
		}
		SirenAlarm alarm = new SirenAlarm(villager);
		alarm.ticksLeft = DURATION;
		villager.tasks.addTask(1, alarm);
	}

	@Override
	public boolean shouldExecute()
	{
		return ticksLeft>0;
	}
	@Override
	public boolean continueExecuting()
	{
		return ticksLeft>0;
	}
	@Override
	public void updateTask()
	{
		ticksLeft--;
		if(!villager.getNavigator().noPath())
			return;
		int x = MathHelper.floor_double(villager.posX), y = MathHelper.floor_double(villager.posY), z = MathHelper.floor_double(villager.posZ);
		Village village = villager.worldObj.villageCollectionObj.findNearestVillage(x, y, z, 14);
		VillageDoorInfo door = village==null?null: village.findNearestDoorUnrestricted(x, y, z);
		if(door!=null && door.getInsideDistanceSquare(x, y, z)>2)
			villager.getNavigator().tryMoveToXYZ(door.getInsidePosX()+.5, door.getInsidePosY(), door.getInsidePosZ()+.5, .8);
	}
}
