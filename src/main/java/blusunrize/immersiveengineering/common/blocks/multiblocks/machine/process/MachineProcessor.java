package blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntToDoubleFunction;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;

/** The queue of a machine */
public class MachineProcessor<R extends MultiblockRecipe, P extends MachineProcess<R>>
{
	private final TileEntityMachine machine;
	private final int maxQueueLength;
	private final IntToDoubleFunction minDelayAfter;
	private final int maxProcessesPerTick;
	private final BiFunction<Function<String, R>, NBTTagCompound, P> loader;
	private final Function<String, R> recipes;
	private final List<P> queue = new ArrayList<P>();
	private Runnable onQueueChange = () -> {
	};

	/**
	 * @param minDelayAfter how far a process, that takes the given time, has to be before the next one can start, from 0 to 1
	 * @param recipes       finds a recipe by its id
	 */
	public MachineProcessor(TileEntityMachine machine, int maxQueueLength, IntToDoubleFunction minDelayAfter, int maxProcessesPerTick, BiFunction<Function<String, R>, NBTTagCompound, P> loader, Function<String, R> recipes)
	{
		this.machine = machine;
		this.maxQueueLength = maxQueueLength;
		this.minDelayAfter = minDelayAfter;
		this.maxProcessesPerTick = maxProcessesPerTick;
		this.loader = loader;
		this.recipes = recipes;
	}
	public MachineProcessor(TileEntityMachine machine, int maxQueueLength, float minDelayAfter, int maxProcessesPerTick, BiFunction<Function<String, R>, NBTTagCompound, P> loader, Function<String, R> recipes)
	{
		this(machine, maxQueueLength, time -> minDelayAfter, maxProcessesPerTick, loader, recipes);
	}
	public MachineProcessor<R, P> onQueueChange(Runnable action)
	{
		this.onQueueChange = action;
		return this;
	}

	/** @return whether anything moved on */
	public boolean tick(ProcessContext<R> context, boolean canWork)
	{
		context.getEnergy().updateAverage();
		if(!canWork)
			return false;
		boolean ticked = false;
		boolean changed = false;
		int i = 0;
		Iterator<P> it = queue.iterator();
		while(it.hasNext()&&i++<maxProcessesPerTick)
		{
			P process = it.next();
			if(process.canProcess(context))
			{
				process.doProcessTick(context);
				ticked = true;
			}
			if(process.finished)
			{
				it.remove();
				changed = true;
			}
		}
		if(changed)
			onQueueChange.run();
		if(ticked)
			machine.markDirty();
		return ticked;
	}

	/** @param addToPrevious whether it may join one of the same recipe that waits already */
	public boolean add(P process, boolean simulate, boolean addToPrevious)
	{
		if(addToPrevious&&process instanceof ProcessInWorld)
			for(P other : queue)
				if(other.getRecipeId().equals(process.getRecipeId())&&join((ProcessInWorld<?>)other, (ProcessInWorld<?>)process, simulate))
				{
					if(!simulate)
						machine.markDirty();
					return true;
				}
		if(maxQueueLength>=0&&queue.size()>=maxQueueLength)
			return false;
		if(!queue.isEmpty())
		{
			P last = queue.get(queue.size()-1);
			if(last.processTick/(float)last.maxTicks<minDelayAfter.applyAsDouble(last.maxTicks))
				return false;
		}
		if(!simulate)
		{
			queue.add(process);
			machine.markDirty();
			onQueueChange.run();
		}
		return true;
	}
	private static boolean join(ProcessInWorld<?> old, ProcessInWorld<?> added, boolean simulate)
	{
		if(old.inputItems.size()!=added.inputItems.size())
			return false;
		for(int i=0; i<old.inputItems.size(); i++)
		{
			ItemStack here = old.inputItems.get(i);
			ItemStack more = added.inputItems.get(i);
			if(!ItemPort.areSame(here, more)||here.stackSize+more.stackSize>here.getMaxStackSize())
				return false;
		}
		if(!simulate)
			for(int i=0; i<old.inputItems.size(); i++)
				old.inputItems.get(i).stackSize += added.inputItems.get(i).stackSize;
		return true;
	}

	public List<P> getQueue()
	{
		return Collections.unmodifiableList(queue);
	}
	public int getQueueSize()
	{
		return queue.size();
	}
	public int getMaxQueueSize()
	{
		return maxQueueLength;
	}
	/** @param allowStacking whether half a stack counts as half a process */
	public float getQueueFill(boolean allowStacking)
	{
		if(maxQueueLength<=0)
			return 0;
		if(!allowStacking)
			return queue.size()/(float)maxQueueLength;
		float fill = 0;
		for(P process : queue)
			if(process instanceof ProcessInWorld)
			{
				List<ItemStack> inputs = ((ProcessInWorld<?>)process).inputItems;
				if(!inputs.isEmpty())
				{
					ItemStack last = inputs.get(inputs.size()-1);
					fill += last.stackSize/(float)last.getMaxStackSize()/inputs.size();
				}
			}
			else
				fill++;
		return fill/maxQueueLength;
	}
	public void clear()
	{
		queue.clear();
		machine.markDirty();
		onQueueChange.run();
	}

	public NBTTagList save()
	{
		NBTTagList list = new NBTTagList();
		for(P process : queue)
		{
			NBTTagCompound nbt = new NBTTagCompound();
			process.save(nbt);
			list.appendTag(nbt);
		}
		return list;
	}
	public void load(NBTTagList list)
	{
		queue.clear();
		for(int i=0; i<list.tagCount(); i++)
			queue.add(loader.apply(recipes, list.getCompoundTagAt(i)));
	}
}
