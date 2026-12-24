package blusunrize.immersiveengineering.common.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import blusunrize.immersiveengineering.common.blocks.TileEntityIESlab;
import blusunrize.immersiveengineering.common.blocks.cloth.TileEntityShaderBanner;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** One of the canonical village houses, with states that can be turned */
public class VillageHouse
{
	private static final String PATH = "structures/houses/";
	private static final String[] FACINGS = {"north", "east", "south", "west"};
	/** Metadata of each kind of block for north, east, south and west */
	private static final int[] STAIRS = {3, 0, 2, 1}, DOORS = {3, 0, 1, 2}, TRAPDOORS = {0, 3, 1, 2}, WALL = {2, 5, 3, 4}, BUTTONS = {4, 1, 3, 2}, BEDS = {2, 3, 0, 1};
	private static final Map<String, VillageHouse> CACHE = new HashMap<String, VillageHouse>();

	public final int width, height, length;
	/** Height of the block that joins the path */
	public final int entranceHeight;
	private final int front;
	private final State[] palette;
	/** Index of the state of each block, -1 for air. Order is y, z, x */
	private final int[][][] blocks;
	/** Where the villager starts: x, y, z */
	private final int[] home;

	public static VillageHouse get(String name)
	{
		VillageHouse house = CACHE.get(name);
		if(house==null)
			CACHE.put(name, house = new VillageHouse(CanonNames.read(PATH+name)));
		return house;
	}

	private VillageHouse(JsonObject json)
	{
		JsonArray size = json.getAsJsonArray("size");
		width = size.get(0).getAsInt();
		height = size.get(1).getAsInt();
		length = size.get(2).getAsInt();
		entranceHeight = json.getAsJsonArray("entrance").get(1).getAsInt();
		front = getHorizontal(json.get("front").getAsString());
		List<State> states = new ArrayList<State>();
		for(JsonElement state : json.getAsJsonArray("palette"))
			states.add(new State(state.getAsJsonObject()));
		palette = states.toArray(new State[0]);
		blocks = new int[height][length][width];
		JsonArray layers = json.getAsJsonArray("layers");
		for(int y = 0; y < height; y++)
			for(int z = 0; z < length; z++)
			{
				String row = layers.get(y).getAsJsonArray().get(z).getAsString();
				for(int x = 0; x < width; x++)
					blocks[y][z][x] = row.charAt(x)==' '?-1: getIndex(row.charAt(x));
			}
		home = findHome();
	}

	/** Has to match tools/parity/bake_houses.py */
	private static int getIndex(char symbol)
	{
		return symbol >= 'a'?symbol-'a': symbol-'A'+26;
	}
	private static int getHorizontal(String facing)
	{
		for(int i = 0; i < 4; i++)
			if(FACINGS[i].equals(facing))
				return i;
		return -1;
	}

	/** @return the free place under a roof that is closest to the workstation */
	private int[] findHome()
	{
		int[] station = {width/2, 1, length/2};
		for(int y = 0; y < height; y++)
			for(int z = 0; z < length; z++)
				for(int x = 0; x < width; x++)
					if(blocks[y][z][x] >= 0&&palette[blocks[y][z][x]].isStation())
						station = new int[]{x, y, z};
		int[] best = station;
		int distance = Integer.MAX_VALUE;
		for(int y = 1; y < height-2; y++)
			for(int z = 0; z < length; z++)
				for(int x = 0; x < width; x++)
				{
					int d = (x-station[0])*(x-station[0])+4*(y-station[1])*(y-station[1])+(z-station[2])*(z-station[2]);
					if(d < distance&&blocks[y][z][x] < 0&&blocks[y+1][z][x] < 0&&blocks[y-1][z][x] >= 0&&hasRoof(x, y+2, z))
					{
						distance = d;
						best = new int[]{x, y, z};
					}
				}
		return best;
	}
	private boolean hasRoof(int x, int y, int z)
	{
		for(; y < height; y++)
			if(blocks[y][z][x] >= 0)
				return true;
		return false;
	}

	/** @return quarter turns clockwise that make the front face this side: 0 north, 1 east, 2 south, 3 west */
	public int getTurns(int side)
	{
		return side-front&3;
	}
	/** @return the size along the road */
	public int getFrontSize()
	{
		return front%2==0?width: length;
	}
	/** @return the size away from the road */
	public int getDepth()
	{
		return front%2==0?length: width;
	}
	public int[] getHome(int turns)
	{
		int[] place = turn(home[0], home[2], turns);
		return new int[]{place[0], home[1], place[1]};
	}
	private int[] turn(int x, int z, int turns)
	{
		switch(turns)
		{
			case 1:
				return new int[]{length-1-z, x};
			case 2:
				return new int[]{width-1-x, length-1-z};
			case 3:
				return new int[]{z, width-1-x};
			default:
				return new int[]{x, z};
		}
	}

	/** Receives each block of the house, air included */
	public interface Builder
	{
		/** @return whether this place can be built on now */
		boolean canBuild(int x, int y, int z);

		void fillCrate(IInventory crate);
	}

	public void build(World world, int minX, int minY, int minZ, int turns, Random random, Builder builder)
	{
		for(int y = 0; y < height; y++)
			for(int z = 0; z < length; z++)
				for(int x = 0; x < width; x++)
				{
					int[] turned = turn(x, z, turns);
					int xx = minX+turned[0], yy = minY+y, zz = minZ+turned[1];
					if(!builder.canBuild(xx, yy, zz))
						continue;
					int state = blocks[y][z][x];
					if(state < 0)
						world.setBlock(xx, yy, zz, Blocks.air, 0, 2);
					else
						palette[state].place(world, xx, yy, zz, turns, builder);
				}
	}
	/** @return whether the lowest layer has a full block here, seen from the turned house */
	public boolean hasFloor(int x, int z, int turns)
	{
		int[] place = turns%2==0?turn(x, z, turns): turns==1?new int[]{z, length-1-x}: new int[]{width-1-z, x};
		int state = blocks[0][place[1]][place[0]];
		return state >= 0&&palette[state].block.getMaterial().blocksMovement();
	}

	private static final class State
	{
		final Block block;
		final int meta, facing;
		final String kind, look;
		final boolean top, upper, head, open, right, second;
		final int rotation;
		final char axis;
		final boolean isDouble;

		State(JsonObject json)
		{
			Block found = Blocks.air;
			int foundMeta = 0;
			for(JsonElement candidate : json.getAsJsonArray("blocks"))
			{
				String[] name = candidate.getAsString().split(":");
				Block block = Block.getBlockFromName(name[0]+":"+name[1]);
				if(block!=null&&block!=Blocks.air)
				{
					found = block;
					foundMeta = name.length > 2?Integer.parseInt(name[2]): 0;
					break;
				}
			}
			block = found;
			meta = foundMeta;
			kind = get(json, "kind");
			look = get(json, "facing");
			facing = getHorizontal(look);
			top = "top".equals(get(json, "half"))||"top".equals(get(json, "type"));
			isDouble = "double".equals(get(json, "type"));
			upper = "upper".equals(get(json, "half"));
			head = "head".equals(get(json, "part"));
			open = json.has("open");
			right = json.has("right");
			second = json.has("multiblockslave");
			rotation = json.has("rotation")?json.get("rotation").getAsInt(): 0;
			String axis = get(json, "axis");
			this.axis = axis.isEmpty()?'y': axis.charAt(0);
		}
		private static String get(JsonObject json, String key)
		{
			return json.has(key)?json.get(key).getAsString(): "";
		}

		boolean isStation()
		{
			return !second&&(kind.equals("device")||kind.equals("banner"));
		}

		int getMeta(int turns)
		{
			int side = facing < 0?0: facing+turns&3;
			switch(kind)
			{
				case "stairs":
					return STAIRS[side]+(top?4: 0);
				case "log":
				{
					if(!(block instanceof BlockRotatedPillar))
						return meta;
					char turned = axis=='y'||turns%2==0?axis: axis=='x'?'z': 'x';
					return meta|(turned=='x'?4: turned=='z'?8: 0);
				}
				case "slab":
					return top&&!isIESlab()?meta|8: meta;
				case "door":
					return upper?8|(right?1: 0): DOORS[side]|(open?4: 0);
				case "trapdoor":
					return TRAPDOORS[side]|(open?4: 0)|(top?8: 0);
				case "ladder":
					return WALL[side];
				case "button":
					return BUTTONS[side];
				case "bed":
					return BEDS[side]|(head?8: 0);
				case "lantern":
				case "device":
					return look.equals("down")?0: look.equals("up")?1: WALL[side];
				case "banner":
					return rotation+4*turns&15;
				default:
					return meta;
			}
		}
		private boolean isIESlab()
		{
			return Block.blockRegistry.getNameForObject(block).startsWith("ImmersiveEngineering:");
		}

		void place(World world, int x, int y, int z, int turns, Builder builder)
		{
			world.setBlock(x, y, z, block, getMeta(turns), 2);
			// some blocks choose their own metadata when they are added
			world.setBlockMetadataWithNotify(x, y, z, getMeta(turns), 2);
			TileEntity tile = world.getTileEntity(x, y, z);
			if(tile instanceof TileEntityDevice&&second)
				((TileEntityDevice)tile).dummy = 1;
			if(tile instanceof TileEntityIESlab)
				((TileEntityIESlab)tile).slabType = isDouble?2: top?1: 0;
			if(tile instanceof TileEntityShaderBanner)
				((TileEntityShaderBanner)tile).setShader(new ResourceLocation("immersiveengineering", "rosequartz"));
			if(kind.equals("cactus")&&tile instanceof TileEntityFlowerPot)
				((TileEntityFlowerPot)tile).func_145964_a(Item.getItemFromBlock(Blocks.cactus), 0);
			if(kind.equals("crate")&&tile instanceof IInventory)
				builder.fillCrate((IInventory)tile);
			if(tile!=null)
				tile.markDirty();
		}
	}
}
