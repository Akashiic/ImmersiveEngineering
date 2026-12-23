package blusunrize.immersiveengineering.common.world;

import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.common.util.IELogger;
import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.world.ChunkDataEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Puts the ores and the mineral veins into new chunks and, if wanted, into those that were made without them */
public class IEWorldGen implements IWorldGenerator
{
	private static final String CONFIG = "ores";
	private static final String CHUNK_TAG = "ImmersiveEngineering";

	public static final Set<Integer> oreDimBlacklist = new HashSet<Integer>();
	private static boolean retrogenVeins;
	private static String retrogenKey;
	private static boolean logFlagged;
	private static boolean logRemaining;

	/** Chunks that still need their ores. They are loaded on other threads too */
	private static final Map<Integer, List<ChunkCoordIntPair>> RETROGEN_CHUNKS = new HashMap<Integer, List<ChunkCoordIntPair>>();
	private static int nextRetrogen;

	public static void readConfig(Configuration config)
	{
		for(OreVein vein : OreVein.values())
			vein.readConfig(config, CONFIG);
		retrogenVeins = config.get(CONFIG, "retrogen_excavator_veins", false, "Set to true to generate excavator veins in chunks not generated with IE").getBoolean();
		retrogenKey = config.get(CONFIG, "retrogen_key", "DEFAULT", "The retrogeneration key. Basically IE checks if this key is saved in the chunks data. If it isn't, it will perform retrogen on all ores marked for retrogen.\nChange this in combination with the retrogen booleans to regen only some of the ores.").getString();
		logFlagged = config.get(CONFIG, "retrogen_log_flagChunk", true, "Set this to false to disable the logging of the chunks that were flagged for retrogen.").getBoolean();
		logRemaining = config.get(CONFIG, "retrogen_log_remaining", true, "Set this to false to disable the logging of the chunks that are still left to retrogen.").getBoolean();
		oreDimBlacklist.clear();
		for(int dimension : config.get(CONFIG, "dimension_blacklist", new int[]{-1, 1}, "The dimensions in which IE ores don't generate. By default this is Nether (-1) and End (1)").getIntList())
			oreDimBlacklist.add(dimension);
	}

	@Override
	public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider)
	{
		if(!oreDimBlacklist.contains(world.provider.dimensionId))
			for(OreVein vein : OreVein.values())
				vein.generate(world, random, chunkX, chunkZ);
		ExcavatorHandler.generatePotentialVein(world, chunkX, chunkZ, random);
	}

	private static boolean hasRetrogen(int dimension)
	{
		if(retrogenVeins)
			return true;
		if(!oreDimBlacklist.contains(dimension))
			for(OreVein vein : OreVein.values())
				if(vein.retrogen)
					return true;
		return false;
	}

	@SubscribeEvent
	public void onChunkSave(ChunkDataEvent.Save event)
	{
		NBTTagCompound nbt = new NBTTagCompound();
		//One that still waits for its ores must not be forgotten
		if(!isWaiting(event.world.provider.dimensionId, event.getChunk().getChunkCoordIntPair()))
			nbt.setBoolean(retrogenKey, true);
		event.getData().setTag(CHUNK_TAG, nbt);
	}
	@SubscribeEvent
	public void onChunkLoad(ChunkDataEvent.Load event)
	{
		int dimension = event.world.provider.dimensionId;
		if(!event.getChunk().isTerrainPopulated || !hasRetrogen(dimension) || event.getData().getCompoundTag(CHUNK_TAG).hasKey(retrogenKey))
			return;
		ChunkCoordIntPair position = event.getChunk().getChunkCoordIntPair();
		if(logFlagged)
			IELogger.info("Chunk "+position+" has been flagged for Ore RetroGeneration by IE.");
		synchronized(RETROGEN_CHUNKS)
		{
			List<ChunkCoordIntPair> chunks = RETROGEN_CHUNKS.computeIfAbsent(dimension, d -> new ArrayList<ChunkCoordIntPair>());
			if(!chunks.contains(position))
				chunks.add(position);
		}
	}
	private static boolean isWaiting(int dimension, ChunkCoordIntPair position)
	{
		synchronized(RETROGEN_CHUNKS)
		{
			List<ChunkCoordIntPair> chunks = RETROGEN_CHUNKS.get(dimension);
			return chunks!=null && chunks.contains(position);
		}
	}
	/** Forgets the chunks of another world */
	public static void clear()
	{
		synchronized(RETROGEN_CHUNKS)
		{
			RETROGEN_CHUNKS.clear();
		}
	}

	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event)
	{
		if(event.side!=Side.SERVER || event.phase!=TickEvent.Phase.END)
			return;
		List<ChunkCoordIntPair> ready = new ArrayList<ChunkCoordIntPair>();
		int remaining;
		synchronized(RETROGEN_CHUNKS)
		{
			List<ChunkCoordIntPair> chunks = RETROGEN_CHUNKS.get(event.world.provider.dimensionId);
			if(chunks==null || chunks.isEmpty())
				return;
			if(nextRetrogen>=chunks.size())
				nextRetrogen = 0;
			for(int i = 0; i<2 && nextRetrogen<chunks.size(); i++)
				if(canRetrogen(event.world, chunks.get(nextRetrogen)))
					ready.add(chunks.remove(nextRetrogen));
				else
					nextRetrogen++;
			remaining = chunks.size();
		}
		for(ChunkCoordIntPair chunk : ready)
			retrogen(event.world, chunk);
		if(!ready.isEmpty() && logRemaining)
			IELogger.info("Retrogen was performed on "+ready.size()+" Chunks, "+remaining+" chunks remaining");
	}
	/** The ores of a chunk also reach into the next ones */
	private static boolean canRetrogen(World world, ChunkCoordIntPair chunk)
	{
		return world.checkChunksExist(chunk.chunkXPos*16, 0, chunk.chunkZPos*16, chunk.chunkXPos*16+31, 0, chunk.chunkZPos*16+31);
	}
	private static void retrogen(World world, ChunkCoordIntPair chunk)
	{
		Random random = new Random(world.getSeed());
		long xSeed = random.nextLong()>>3;
		long zSeed = random.nextLong()>>3;
		random.setSeed(xSeed*chunk.chunkXPos+zSeed*chunk.chunkZPos^world.getSeed());
		if(!oreDimBlacklist.contains(world.provider.dimensionId))
			for(OreVein vein : OreVein.values())
				if(vein.retrogen)
					vein.generate(world, random, chunk.chunkXPos, chunk.chunkZPos);
		if(retrogenVeins)
			ExcavatorHandler.generatePotentialVein(world, chunk.chunkXPos, chunk.chunkZPos, random);
		world.getChunkFromChunkCoords(chunk.chunkXPos, chunk.chunkZPos).setChunkModified();
	}
}
