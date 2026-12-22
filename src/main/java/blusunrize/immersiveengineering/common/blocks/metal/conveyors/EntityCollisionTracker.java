package blusunrize.immersiveengineering.common.blocks.metal.conveyors;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.entity.Entity;

/** Remembers for some ticks who touched a block */
public class EntityCollisionTracker
{
	private final int ticksInMemory;
	private final Tick[] ticks;
	private int next = 0;
	private Tick current = new Tick(-1);
	private final Set<Integer> collided = new HashSet<Integer>();

	public EntityCollisionTracker(int ticksInMemory)
	{
		this.ticksInMemory = ticksInMemory;
		ticks = new Tick[ticksInMemory];
	}
	private void goTo(long time)
	{
		boolean changed = false;
		if(time!=current.time)
		{
			ticks[next] = current;
			next = (next+1)%ticksInMemory;
			current = new Tick(time);
			changed = true;
		}
		for(int i=0; i<ticksInMemory; i++)
			if(ticks[i]!=null && time-ticks[i].time>ticksInMemory+3)
			{
				ticks[i] = null;
				changed = true;
			}
		if(!changed)
			return;
		collided.clear();
		for(Tick tick : ticks)
			if(tick!=null)
				collided.addAll(tick.entities);
	}
	public void onEntityCollided(Entity entity)
	{
		goTo(entity.worldObj.getTotalWorldTime());
		current.entities.add(entity.getEntityId());
	}
	/** @return how many there were in the last ticks before this one */
	public int count(long time)
	{
		goTo(time);
		return collided.size();
	}

	private static class Tick
	{
		private final long time;
		private final Set<Integer> entities = new HashSet<Integer>();

		private Tick(long time)
		{
			this.time = time;
		}
	}
}
