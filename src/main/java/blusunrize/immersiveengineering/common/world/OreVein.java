package blusunrize.immersiveengineering.common.world;

import blusunrize.immersiveengineering.common.IEContent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.BitSet;
import java.util.Random;

/**
 * The veins of ores in the world.
 * Later versions are 64 blocks deeper. Their heights from there up to 64 are squeezed into what is left here: (y+64)/2
 */
public enum OreVein
{
	/** Later versions have this one without the mod, as does Et Futurum. The attempts of all others share one place per chunk */
	COPPER("copper", 0, true, 0, 10, 24, 112, 16, true),
	BAUXITE("bauxite", 1, true, 0, 6, 48, 112, 16, false),
	LEAD("lead", 2, true, 0, 8, 16, 80, 12, false),
	SILVER("silver", 3, true, .25, 9, 8, 48, 10, false),
	NICKEL("nickel", 4, false, 0, 5, 0, 44, 7, false),
	DEEP_NICKEL("deep_nickel", 4, true, 0, 6, -28, 28, 11, false),
	URANIUM("uranium", 5, true, .5, 4, 0, 24, 9, false);

	private final String name;
	private final int meta;
	private final boolean scattered;

	private boolean trapezoid;
	private double airExposure;
	private int size;
	private int minY;
	private int maxY;
	private int attempts;
	boolean retrogen;

	OreVein(String name, int meta, boolean trapezoid, double airExposure, int size, int minY, int maxY, int attempts, boolean scattered)
	{
		this.name = name;
		this.meta = meta;
		this.trapezoid = trapezoid;
		this.airExposure = airExposure;
		this.size = size;
		this.minY = minY;
		this.maxY = maxY;
		this.attempts = attempts;
		this.scattered = scattered;
	}

	void readConfig(Configuration config, String parent)
	{
		String category = parent+Configuration.CATEGORY_SPLITTER+name;
		config.setCategoryComment(category, "Ore generation config - "+name);
		trapezoid = !config.get(category, "distribution", trapezoid?"TRAPEZOID": "UNIFORM", "The distribution shape. UNIFORM is evenly distributed across the height range, TRAPEZOID favors the middle of the range.", new String[]{"UNIFORM", "TRAPEZOID"}).getString().equals("UNIFORM");
		airExposure = config.get(category, "air_exposure", airExposure, "Chance for ores to not generate, if they are exposed to air. 0 means ignoring air exposure, 1 requires being burried.", 0, 1).getDouble();
		size = config.get(category, "vein_size", size, "The maximum size of a vein. Set to 0 to disable generation", 0, Integer.MAX_VALUE).getInt();
		minY = config.get(category, "min_y", minY, "The minimum Y coordinate this ore can spawn at").getInt();
		maxY = config.get(category, "max_y", maxY, "The maximum Y coordinate this ore can spawn at").getInt();
		attempts = config.get(category, "attempts_per_chunk", attempts, "The number of veins attempted to be generated per chunk", 0, Integer.MAX_VALUE).getInt();
		retrogen = config.get(category, "retrogen_enable", false, "Set this to true to allow retro-generation of "+name+" Ore.").getBoolean();
	}

	public int getMinY()
	{
		return minY;
	}
	public int getMaxY()
	{
		return maxY;
	}

	void generate(World world, Random random, int chunkX, int chunkZ)
	{
		if(size<=0 || (this==COPPER && GameRegistry.findBlock("etfuturum", "copper_ore")!=null))
			return;
		int x = 0, y = 0, z = 0;
		for(int i = 0; i<attempts; i++)
		{
			if(i==0 || scattered)
			{
				y = getHeight(random);
				//Reaching evenly into the chunks around, which are all there
				x = chunkX*16+8+random.nextInt(16);
				z = chunkZ*16+8+random.nextInt(16);
			}
			generateVein(world, random, x, y, z);
		}
	}
	private int getHeight(Random random)
	{
		if(minY>maxY)
			return minY;
		int range = maxY-minY;
		if(!trapezoid)
			return minY+random.nextInt(range+1);
		int half = range/2;
		return minY+random.nextInt(range-half+1)+random.nextInt(half+1);
	}

	/** Lines up a few balls of ore, as later versions do */
	private void generateVein(World world, Random random, int x, int y, int z)
	{
		float angle = random.nextFloat()*(float)Math.PI;
		float length = size/8f;
		int margin = MathHelper.ceiling_float_int((size/16f*2+1)/2);
		double sin = Math.sin(angle)*length, cos = Math.cos(angle)*length;
		int startY = y+random.nextInt(3)-2, endY = y+random.nextInt(3)-2;
		int minX = x-MathHelper.ceiling_float_int(length)-margin;
		int lowest = y-2-margin;
		int minZ = z-MathHelper.ceiling_float_int(length)-margin;
		int width = 2*(MathHelper.ceiling_float_int(length)+margin);
		int height = 2*(2+margin);
		if(!isBelowSurface(world, minX, lowest, minZ, width))
			return;

		double[][] balls = new double[size][4];
		for(int i = 0; i<size; i++)
		{
			float progress = i/(float)size;
			balls[i][0] = x+sin-2*sin*progress;
			balls[i][1] = startY+(endY-startY)*(double)progress;
			balls[i][2] = z+cos-2*cos*progress;
			balls[i][3] = ((MathHelper.sin((float)Math.PI*progress)+1)*random.nextDouble()*size/16+1)/2;
		}
		removeInner(balls);

		BitSet done = new BitSet(width*height*width);
		for(double[] ball : balls)
		{
			double radius = ball[3];
			if(radius<0)
				continue;
			int fromX = Math.max(MathHelper.floor_double(ball[0]-radius), minX), toX = Math.max(MathHelper.floor_double(ball[0]+radius), fromX);
			int fromY = Math.max(MathHelper.floor_double(ball[1]-radius), lowest), toY = Math.max(MathHelper.floor_double(ball[1]+radius), fromY);
			int fromZ = Math.max(MathHelper.floor_double(ball[2]-radius), minZ), toZ = Math.max(MathHelper.floor_double(ball[2]+radius), fromZ);
			for(int xx = fromX; xx<=toX; xx++)
			{
				double dx = (xx+.5-ball[0])/radius;
				if(dx*dx<1)
					for(int yy = fromY; yy<=toY; yy++)
					{
						double dy = (yy+.5-ball[1])/radius;
						if(dx*dx+dy*dy<1)
							for(int zz = fromZ; zz<=toZ; zz++)
							{
								double dz = (zz+.5-ball[2])/radius;
								int index = xx-minX+(yy-lowest)*width+(zz-minZ)*width*height;
								if(dx*dx+dy*dy+dz*dz>=1 || yy<0 || yy>255 || done.get(index))
									continue;
								done.set(index);
								replace(world, random, xx, yy, zz);
							}
					}
			}
		}
	}
	private static boolean isBelowSurface(World world, int minX, int y, int minZ, int width)
	{
		for(int xx = minX; xx<=minX+width; xx++)
			for(int zz = minZ; zz<=minZ+width; zz++)
				if(y<=world.getTopSolidOrLiquidBlock(xx, zz))
					return true;
		return false;
	}
	/** Balls inside of larger ones are not needed */
	private static void removeInner(double[][] balls)
	{
		for(int i = 0; i<balls.length-1; i++)
			for(int j = i+1; j<balls.length && balls[i][3]>0; j++)
				if(balls[j][3]>0)
				{
					double dx = balls[i][0]-balls[j][0], dy = balls[i][1]-balls[j][1], dz = balls[i][2]-balls[j][2];
					double difference = balls[i][3]-balls[j][3];
					if(difference*difference>dx*dx+dy*dy+dz*dz)
						balls[difference>0?j: i][3] = -1;
				}
	}

	private void replace(World world, Random random, int x, int y, int z)
	{
		Block block = world.getBlock(x, y, z);
		String name = Block.blockRegistry.getNameForObject(block);
		boolean deepslate = "etfuturum:deepslate".equals(name) || "etfuturum:tuff".equals(name);
		//Granite, diorite and andesite are metadata of this one
		if(!deepslate && !"etfuturum:stone".equals(name) && !block.isReplaceableOreGen(world, x, y, z, Blocks.stone))
			return;
		if(airExposure>0 && (airExposure>=1 || random.nextFloat()<airExposure) && isExposed(world, x, y, z))
			return;
		if(deepslate && meta>0)
			world.setBlock(x, y, z, IEContent.blockDeepslateOres, meta-1, 2);
		else
			world.setBlock(x, y, z, IEContent.blockOres, meta, 2);
	}
	private static boolean isExposed(World world, int x, int y, int z)
	{
		for(ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS)
			if(world.isAirBlock(x+dir.offsetX, y+dir.offsetY, z+dir.offsetZ))
				return true;
		return false;
	}
}
