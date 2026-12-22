package blusunrize.immersiveengineering.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.BeforeClass;
import org.junit.Test;

import blusunrize.immersiveengineering.api.DimensionChunkCoordinates;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFurnaceHeater;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySampleDrill;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;

/** State that used to be lost, or crash the tile, after a chunk reload. */
public class TilePersistenceTest
{
	@BeforeClass
	public static void config()
	{
		Config.setInt("heater_consumption", 8);
		Config.setInt("heater_speedupConsumption", 24);
	}

	@Test
	public void sampleDrillKeepsEnergy()
	{
		TileEntitySampleDrill saved = new TileEntitySampleDrill();
		saved.energyStorage.setEnergyStored(1234);
		NBTTagCompound nbt = new NBTTagCompound();
		saved.writeCustomNBT(nbt, false);
		TileEntitySampleDrill loaded = new TileEntitySampleDrill();
		loaded.readCustomNBT(nbt, false);
		assertEquals(1234, loaded.energyStorage.getEnergyStored());
	}

	@Test
	public void furnaceHeaterSurvivesMissingSockets()
	{
		TileEntityFurnaceHeater heater = new TileEntityFurnaceHeater();
		heater.readCustomNBT(new NBTTagCompound(), false);
		assertEquals(6, heater.sockets.length);
	}

	@Test
	public void networkCacheKeysSeparateDimensions()
	{
		ChunkCoordinates pos = new ChunkCoordinates(10, 64, -3);
		assertEquals(new DimensionChunkCoordinates(0, pos), new DimensionChunkCoordinates(0, pos));
		assertEquals(new DimensionChunkCoordinates(0, pos).hashCode(), new DimensionChunkCoordinates(0, pos).hashCode());
		assertNotEquals(new DimensionChunkCoordinates(0, pos), new DimensionChunkCoordinates(-1, pos));
	}
}
