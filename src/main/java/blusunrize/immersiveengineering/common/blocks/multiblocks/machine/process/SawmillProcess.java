package blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process;

import java.util.List;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.api.crafting.SawmillRecipe;

/** Something on the conveyor of the sawmill. Without a recipe it only passes through. */
public class SawmillProcess
{
	private static final double STRIPPING = .3125;
	private static final double SAWING = .8625;

	public final ItemStack input;
	private final SawmillRecipe recipe;
	private final int maxTicks;
	private final int energyPerTick;
	private int processTick;
	private boolean stripped;
	private boolean sawed;

	public SawmillProcess(ItemStack input)
	{
		this.input = input;
		this.recipe = SawmillRecipe.findRecipe(input);
		this.maxTicks = recipe==null?80: recipe.getTotalProcessTime();
		this.energyPerTick = recipe==null?40: recipe.getTotalProcessEnergy()/maxTicks;
	}
	/** @return null if the item is gone */
	public static SawmillProcess load(NBTTagCompound nbt)
	{
		ItemStack input = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("input"));
		if(input==null)
			return null;
		SawmillProcess process = new SawmillProcess(input);
		process.processTick = nbt.getInteger("processTick");
		process.stripped = nbt.getBoolean("stripped");
		process.sawed = nbt.getBoolean("sawed");
		return process;
	}
	public NBTTagCompound save()
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setTag("input", input.writeToNBT(new NBTTagCompound()));
		nbt.setInteger("processTick", processTick);
		nbt.setBoolean("stripped", stripped);
		nbt.setBoolean("sawed", sawed);
		return nbt;
	}

	/** @param secondaries gets what falls off
	 * @return whether there was enough energy */
	public boolean tick(IEnergyStorage energy, boolean hasBlade, List<ItemStack> secondaries)
	{
		if(energy.extractEnergy(energyPerTick, true)<energyPerTick)
			return false;
		energy.extractEnergy(energyPerTick, false);
		processTick++;
		if(recipe!=null&&!stripped&&getProgress()>=STRIPPING)
		{
			stripped = true;
			secondaries.addAll(recipe.secondaryStripping);
		}
		if(recipe!=null&&!sawed&&getProgress()>=SAWING)
		{
			sawed = true;
			if(hasBlade)
				secondaries.addAll(recipe.secondaryOutputs);
		}
		return true;
	}
	public void tickClient()
	{
		processTick++;
	}
	public float getProgress()
	{
		return processTick/(float)maxTicks;
	}
	public boolean isFinished()
	{
		return processTick>=maxTicks;
	}
	/** Whether it touches the blade */
	public boolean isSawing()
	{
		return getProgress()>.5375&&!sawed;
	}
	/** What it is by now */
	public ItemStack getCurrentStack(boolean hasBlade)
	{
		double progress = processTick/(double)maxTicks;
		if(recipe==null||progress<STRIPPING)
			return input;
		if(progress>SAWING&&hasBlade)
			return recipe.output;
		return recipe.stripped==null?input: recipe.stripped;
	}
}
