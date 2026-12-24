package blusunrize.immersiveengineering.common.util;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import blusunrize.immersiveengineering.common.items.ItemBuzzsaw;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

/** Takes whole trees down, a few blocks in every tick */
public class TreeFeller
{
	private static final int MAX_HORIZONTAL_DISTANCE = 7;
	private static final int MAX_BLOCKS = 512;
	private static final int MAX_LOGS = 256;
	private static final int BLOCKS_PER_TICK = 5;
	/** Leaves count as far away from logs from here on */
	private static final int MAX_LEAF_DISTANCE = 7;
	private static final int[][] LEAF_NEIGHBORS = {{0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
	private static final int[][] NEIGHBORS = {{0, 1, 0}, {0, -1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};

	private static final List<TreeFeller> active = new ArrayList<TreeFeller>();

	private final World world;
	private final EntityPlayerMP player;
	private final ItemStack buzzsaw;
	private final Deque<ChunkCoordinates> blocks;

	private TreeFeller(World world, EntityPlayerMP player, ItemStack buzzsaw, Deque<ChunkCoordinates> blocks)
	{
		this.world = world;
		this.player = player;
		this.buzzsaw = buzzsaw;
		this.blocks = blocks;
	}

	private static boolean isLog(World world, int x, int y, int z)
	{
		return world.getBlock(x, y, z).isWood(world, x, y, z);
	}
	private static boolean isLeaves(World world, int x, int y, int z)
	{
		return world.getBlock(x, y, z).isLeaves(world, x, y, z);
	}

	/** @return whether logs go up from there, with leaves above them */
	public static boolean isTree(World world, int x, int y, int z)
	{
		int logs = 0;
		boolean leafTop = false;
		if(!isLog(world, x, y, z)&&!isLeaves(world, x, y, z))
			return false;
		for(int i = 0; i < 32; i++)
		{
			y++;
			if(isLog(world, x, y, z))
			{
				logs++;
				continue;
			}
			if(isLeaves(world, x, y, z))
			{
				leafTop = true;
				break;
			}
			boolean foundLog = false;
			for(int dz = -1; dz <= 1&&!foundLog; dz++)
				for(int dx = -1; dx <= 1&&!foundLog; dx++)
					if(isLog(world, x+dx, y, z+dz))
					{
						x += dx;
						z += dz;
						logs++;
						foundLog = true;
					}
			if(!foundLog)
				break;
		}
		return logs >= 3&&leafTop;
	}

	/** Collects the blocks of a tree from the bottom and starts to break them */
	public static void fell(World world, int startX, int startY, int startZ, EntityPlayerMP player, ItemStack buzzsaw)
	{
		int logs = 0;
		Map<ChunkCoordinates, Integer> distances = new HashMap<ChunkCoordinates, Integer>();
		Deque<ChunkCoordinates> open = new ArrayDeque<ChunkCoordinates>();
		Set<ChunkCoordinates> known = new HashSet<ChunkCoordinates>();
		Deque<ChunkCoordinates> found = new ArrayDeque<ChunkCoordinates>();
		open.add(new ChunkCoordinates(startX, startY, startZ));
		while(!open.isEmpty()&&found.size() < MAX_BLOCKS&&logs < MAX_LOGS)
		{
			ChunkCoordinates next = open.pollFirst();
			if(Math.abs(next.posX-startX) > MAX_HORIZONTAL_DISTANCE||Math.abs(next.posZ-startZ) > MAX_HORIZONTAL_DISTANCE||known.contains(next))
				continue;
			if(isLog(world, next.posX, next.posY, next.posZ))
			{
				known.add(next);
				found.add(next);
				logs++;
				for(int y = 0; y <= 1; y++)
					for(int z = -1; z <= 1; z++)
						for(int x = -1; x <= 1; x++)
							open.add(new ChunkCoordinates(next.posX+x, next.posY+y, next.posZ+z));
			}
			else if(isLeaves(world, next.posX, next.posY, next.posZ))
			{
				known.add(next);
				found.add(next);
				int distance = getDistance(world, next, distances);
				for(int[] offset : LEAF_NEIGHBORS)
				{
					ChunkCoordinates neighbor = new ChunkCoordinates(next.posX+offset[0], next.posY+offset[1], next.posZ+offset[2]);
					//Leaves that get closer to a log again belong to another tree
					if(!isLeaves(world, neighbor.posX, neighbor.posY, neighbor.posZ)||getDistance(world, neighbor, distances) >= distance)
						open.add(neighbor);
				}
			}
		}
		if(!found.isEmpty())
			active.add(new TreeFeller(world, player, buzzsaw, found));
	}
	/** Leaves of this version don't know how far they are from the next log */
	private static int getDistance(World world, ChunkCoordinates leaves, Map<ChunkCoordinates, Integer> distances)
	{
		Integer known = distances.get(leaves);
		if(known!=null)
			return known;
		Set<ChunkCoordinates> seen = new HashSet<ChunkCoordinates>();
		List<ChunkCoordinates> border = new ArrayList<ChunkCoordinates>();
		border.add(leaves);
		int distance = 0;
		while(++distance < MAX_LEAF_DISTANCE&&!border.isEmpty())
		{
			List<ChunkCoordinates> nextBorder = new ArrayList<ChunkCoordinates>();
			for(ChunkCoordinates pos : border)
				for(int[] offset : NEIGHBORS)
				{
					ChunkCoordinates neighbor = new ChunkCoordinates(pos.posX+offset[0], pos.posY+offset[1], pos.posZ+offset[2]);
					if(isLog(world, neighbor.posX, neighbor.posY, neighbor.posZ))
					{
						distances.put(leaves, distance);
						return distance;
					}
					if(isLeaves(world, neighbor.posX, neighbor.posY, neighbor.posZ)&&seen.add(neighbor))
						nextBorder.add(neighbor);
				}
			border = nextBorder;
		}
		distances.put(leaves, MAX_LEAF_DISTANCE);
		return MAX_LEAF_DISTANCE;
	}

	/** Has to be called once per tick of a world on the server */
	public static void tick(World world)
	{
		for(Iterator<TreeFeller> iterator = active.iterator(); iterator.hasNext(); )
		{
			TreeFeller feller = iterator.next();
			if(feller.world!=world)
				continue;
			for(int i = 0; i < BLOCKS_PER_TICK&&!feller.blocks.isEmpty(); i++)
			{
				ChunkCoordinates pos = feller.blocks.pollFirst();
				if(isLog(world, pos.posX, pos.posY, pos.posZ)||isLeaves(world, pos.posX, pos.posY, pos.posZ))
					((ItemBuzzsaw)feller.buzzsaw.getItem()).breakBlockOfTree(feller.buzzsaw, world, pos.posX, pos.posY, pos.posZ, feller.player);
			}
			if(feller.blocks.isEmpty())
				iterator.remove();
		}
	}
	public static void clear()
	{
		active.clear();
	}
}
