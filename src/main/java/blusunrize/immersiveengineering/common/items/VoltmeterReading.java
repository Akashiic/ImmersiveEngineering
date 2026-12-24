package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.api.energy.IVoltmeterOverride;
import cofh.api.energy.IEnergyHandler;
import cofh.api.energy.IEnergyProvider;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** What a voltmeter shows of the block or entity that is looked at. The server measures, the client keeps the latest one */
public class VoltmeterReading
{
	/** Client side */
	public static VoltmeterReading latest = new VoltmeterReading();

	/** Stands for the height of an entity; worlds can have blocks below 0 */
	public static final int ENTITY = Integer.MIN_VALUE;

	/** Of a block; or the id of an entity and {@link #ENTITY}, -1 */
	public int x, y = ENTITY+1, z;
	/** World time on the client when it arrived */
	public long time;
	/** Null if there is none */
	public int[] energy;
	/** Pairs of a channel and its level; the channel is -1 for plain redstone. Null if the block is no source */
	public int[][] redstone;

	public boolean isAt(int x, int y, int z)
	{
		return this.x==x && this.y==y && this.z==z;
	}

	public static VoltmeterReading of(World world, int x, int y, int z)
	{
		VoltmeterReading reading = new VoltmeterReading();
		reading.x = x;
		reading.y = y;
		reading.z = z;
		if(y==ENTITY)
		{
			reading.energy = readEnergy(world.getEntityByID(x), -1);
			return reading;
		}
		if(!world.blockExists(x, y, z))
			return reading;
		TileEntity tile = world.getTileEntity(x, y, z);
		reading.energy = readEnergy(tile, -1);
		if(world.getBlock(x, y, z).canProvidePower())
		{
			if(tile instanceof IVoltmeterOverride)
				reading.redstone = ((IVoltmeterOverride)tile).overrideVoltmeterRead();
			if(reading.redstone==null)
				reading.redstone = new int[][]{{-1, readRedstone(world, x, y, z)}};
		}
		return reading;
	}

	/** @return stored and maximum, or null */
	public static int[] readEnergy(Object source, int side)
	{
		int[] energy = readEnergy(source, ForgeDirection.getOrientation(side));
		for(int i=0; i<6 && energy==null; i++)
			energy = readEnergy(source, ForgeDirection.getOrientation(i));
		return energy;
	}
	private static int[] readEnergy(Object source, ForgeDirection dir)
	{
		int max = 0, stored = 0;
		if(source instanceof IEnergyReceiver)
		{
			max = ((IEnergyReceiver)source).getMaxEnergyStored(dir);
			stored = ((IEnergyReceiver)source).getEnergyStored(dir);
		}
		else if(source instanceof IEnergyProvider)
		{
			max = ((IEnergyProvider)source).getMaxEnergyStored(dir);
			stored = ((IEnergyProvider)source).getEnergyStored(dir);
		}
		return max>0?new int[]{stored, max}: null;
	}

	/** What a source gives, or else what a block gets directly */
	public static int readRedstone(World world, int x, int y, int z)
	{
		Block block = world.getBlock(x, y, z);
		if(!block.canProvidePower())
			return world.getBlockPowerInput(x, y, z);
		int level = block instanceof BlockRedstoneWire?world.getBlockMetadata(x, y, z): 0;
		for(int side=0; side<6; side++)
			level = Math.max(level, block.isProvidingWeakPower(world, x, y, z, side));
		return level;
	}
}
