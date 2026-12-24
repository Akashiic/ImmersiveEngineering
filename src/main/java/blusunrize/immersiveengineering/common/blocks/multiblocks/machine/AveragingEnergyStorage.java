package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import net.minecraft.nbt.NBTTagCompound;
import cofh.api.energy.EnergyStorage;

/** Knows how much energy went in and out lately, for machines that run faster on a good supply */
public class AveragingEnergyStorage extends EnergyStorage
{
	private static final double DECAY = .5;
	private int averageInsertion;
	private int averageExtraction;
	private int tickInsertion;
	private int tickExtraction;

	public AveragingEnergyStorage(int capacity)
	{
		super(capacity);
	}

	/** To be called once per tick */
	public void updateAverage()
	{
		averageInsertion = (int)Math.round(averageInsertion*DECAY+tickInsertion*(1-DECAY));
		averageExtraction = (int)Math.round(averageExtraction*DECAY+tickExtraction*(1-DECAY));
		tickInsertion = tickExtraction = 0;
	}

	@Override
	public int receiveEnergy(int amount, boolean simulate)
	{
		int received = super.receiveEnergy(amount, simulate);
		//The offered amount counts, not the accepted one
		if(!simulate)
			tickInsertion += amount;
		return received;
	}
	@Override
	public int extractEnergy(int amount, boolean simulate)
	{
		int extracted = super.extractEnergy(amount, simulate);
		if(!simulate)
			tickExtraction += amount;
		return extracted;
	}

	public int getAverageInsertion()
	{
		return averageInsertion;
	}
	public int getAverageExtraction()
	{
		return averageExtraction;
	}

	public NBTTagCompound save()
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("energy", energy);
		nbt.setInteger("averageInsertion", averageInsertion);
		nbt.setInteger("averageExtraction", averageExtraction);
		return nbt;
	}
	public void load(NBTTagCompound nbt)
	{
		energy = Math.min(capacity, nbt.getInteger("energy"));
		averageInsertion = nbt.getInteger("averageInsertion");
		averageExtraction = nbt.getInteger("averageExtraction");
	}
}
