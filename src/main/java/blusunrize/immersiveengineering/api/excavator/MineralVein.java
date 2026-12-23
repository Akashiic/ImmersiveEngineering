package blusunrize.immersiveengineering.api.excavator;

import net.minecraft.nbt.NBTTagCompound;

/** A round area with one mix of minerals, richest at its center */
public class MineralVein
{
	public final int x;
	public final int z;
	public final String mineral;
	public final int radius;
	private int depletion = 0;

	public MineralVein(int x, int z, String mineral, int radius)
	{
		this.x = x;
		this.z = z;
		this.mineral = mineral;
		this.radius = radius;
	}

	/** @return null if the mix is not in the game anymore */
	public MineralMix getMineral()
	{
		return MineralMix.get(mineral);
	}
	public long getDistanceSq(int x, int z)
	{
		long dX = this.x-x, dZ = this.z-z;
		return dX*dX+dZ*dZ;
	}
	/** @return how likely it is to find no ore at this distance from the center */
	public double getFailChance(int x, int z)
	{
		double d = getDistanceSq(x, z)/(double)(radius*radius);
		return d*d*(-2*d+3);
	}

	public int getDepletion()
	{
		return depletion;
	}
	public void setDepletion(int depletion)
	{
		this.depletion = depletion;
	}
	public void deplete()
	{
		if(isDepleted())
			return;
		depletion++;
		ExcavatorHandler.markDirty.run();
	}
	public boolean isDepleted()
	{
		return ExcavatorHandler.mineralVeinYield>0 && depletion>=ExcavatorHandler.mineralVeinYield;
	}

	public NBTTagCompound writeToNBT()
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("x", x);
		nbt.setInteger("z", z);
		nbt.setString("mineral", mineral);
		nbt.setInteger("radius", radius);
		nbt.setInteger("depletion", depletion);
		return nbt;
	}
	public static MineralVein readFromNBT(NBTTagCompound nbt)
	{
		MineralVein vein = new MineralVein(nbt.getInteger("x"), nbt.getInteger("z"), nbt.getString("mineral"), nbt.getInteger("radius"));
		vein.depletion = nbt.getInteger("depletion");
		return vein;
	}
}
