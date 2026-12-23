package blusunrize.immersiveengineering.common.entities.illager;

import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.function.Function;

/**
 * An attack of engineers on a village, in waves. This version of the game has no raids where they could take the place of
 * other illagers, so they come on their own: as many as would be in the waves of a raid, in some nights, to villages of
 * players who have built a weapon of an engineer.
 */
public class EngineerRaid
{
	/** How many of the others are in each wave of a raid, and who comes instead of them how often */
	private enum Replacement
	{
		PILLAGER(EntityFusilier::new, .5f, 4, 3, 3, 4, 4, 4, 2),
		VINDICATOR(EntityBulwark::new, .1f, 0, 2, 0, 1, 4, 2, 5),
		VINDICATOR_TOO(EntityCommando::new, .33f, 0, 2, 0, 1, 4, 2, 5),
		RAVAGER(EntityBulwark::new, .2f, 0, 0, 1, 0, 1, 0, 2),
		EVOKER(EntityCommando::new, .33f, 0, 0, 0, 0, 1, 1, 2);

		private final Function<World, EntityEngineerIllager> creator;
		private final float chance;
		private final int[] waves;

		Replacement(Function<World, EntityEngineerIllager> creator, float chance, int... waves)
		{
			this.creator = creator;
			this.chance = chance;
			this.waves = waves;
		}
	}

	private static final int CHECK_INTERVAL = 20;
	private static final long MIDNIGHT = 18000;
	private static final int DAY = 24000;
	/** In how many nights there is a raid */
	private static final int NIGHTS = 10;
	private static final int WAVE_DELAY = 300;
	private static final int MAX_DURATION = 48000;
	private static final int PLAYER_RANGE = 96;
	private static final Map<World, EngineerRaid> RAIDS = new WeakHashMap<>();

	private final World world;
	private final Village village;
	private final int waveCount;
	private final List<EntityEngineerIllager> raiders = new ArrayList<>();
	private int wave = 0;
	private int delay = WAVE_DELAY;
	private int age = 0;
	private boolean over;

	private EngineerRaid(World world, Village village)
	{
		this.world = world;
		this.village = village;
		this.waveCount = world.difficultySetting==EnumDifficulty.EASY?3: world.difficultySetting==EnumDifficulty.NORMAL?5: 7;
	}

	/** Called in each tick of a world on the server */
	public static void tick(World world)
	{
		if(world.getTotalWorldTime()%CHECK_INTERVAL!=0||world.villageCollectionObj==null)
			return;
		EngineerRaid raid = RAIDS.get(world);
		if(raid!=null)
		{
			raid.update();
			if(raid.over)
				RAIDS.remove(world);
			return;
		}
		long time = world.getWorldTime()%DAY;
		if(time < MIDNIGHT||time >= MIDNIGHT+CHECK_INTERVAL||!Config.getBoolean("engineerRaids")||world.rand.nextInt(NIGHTS)!=0)
			return;
		for(Object player : world.playerEntities)
			if(knowsWeapons((EntityPlayer)player)&&start(world, (EntityPlayer)player))
				return;
	}
	/** @return whether there is a village at the player that can be attacked */
	public static boolean start(World world, EntityPlayer player)
	{
		if(world.difficultySetting==EnumDifficulty.PEACEFUL||!world.getGameRules().getGameRuleBooleanValue("doMobSpawning")||RAIDS.containsKey(world))
			return false;
		Village village = world.villageCollectionObj.findNearestVillage(MathHelper.floor_double(player.posX),
				MathHelper.floor_double(player.posY), MathHelper.floor_double(player.posZ), 1);
		if(village==null||village.getNumVillagers() <= 0)
			return false;
		RAIDS.put(world, new EngineerRaid(world, village));
		return true;
	}
	/** Forgets what is going on when the world is closed */
	public static void clear()
	{
		RAIDS.clear();
	}
	private static boolean knowsWeapons(EntityPlayer player)
	{
		if(!(player instanceof EntityPlayerMP))
			return false;
		StatisticsFile stats = ((EntityPlayerMP)player).func_147099_x();
		return stats.hasAchievementUnlocked(IEAchievements.craftRevolver)||stats.hasAchievementUnlocked(IEAchievements.craftRailgun)
				||stats.hasAchievementUnlocked(IEAchievements.craftChemthrower);
	}

	public ChunkCoordinates getCenter()
	{
		return village.getCenter();
	}
	public boolean isOver()
	{
		return over;
	}

	private void update()
	{
		age += CHECK_INTERVAL;
		ChunkCoordinates center = getCenter();
		if(age > MAX_DURATION||village.isAnnihilated()||village.getNumVillagers() <= 0||world.difficultySetting==EnumDifficulty.PEACEFUL
				||world.getClosestPlayer(center.posX, center.posY, center.posZ, village.getVillageRadius()+PLAYER_RANGE)==null)
		{
			over = true;
			return;
		}
		for(Iterator<EntityEngineerIllager> it = raiders.iterator(); it.hasNext(); )
			if(!it.next().isEntityAlive())
				it.remove();
		if(!raiders.isEmpty())
			return;
		if(wave >= waveCount)
			over = true;
		else if((delay -= CHECK_INTERVAL) <= 0)
		{
			delay = WAVE_DELAY;
			spawnWave();
		}
	}
	private void spawnWave()
	{
		Random random = world.rand;
		int[] place = findPlace(random);
		if(place==null)
			return;
		//Some waves have none of them
		while(raiders.isEmpty()&&wave < waveCount)
		{
			for(Replacement replacement : Replacement.values())
				for(int i = 0; i < replacement.waves[wave]; i++)
					if(random.nextFloat() <= replacement.chance)
						spawn(replacement.creator.apply(world), place, random);
			wave++;
		}
	}
	private void spawn(EntityEngineerIllager raider, int[] place, Random random)
	{
		raider.setLocationAndAngles(place[0]+.5, place[1], place[2]+.5, random.nextFloat()*360, 0);
		raider.onSpawnWithEgg(null);
		if(random.nextFloat() <= .1f*(world.difficultySetting.getDifficultyId()-1))
			raider.applyRaidBuffs();
		raider.setRaid(this);
		raiders.add(raider);
		world.spawnEntityInWorld(raider);
	}
	/** @return a place outside of the village where they can stand, or null */
	private int[] findPlace(Random random)
	{
		ChunkCoordinates center = getCenter();
		for(int i = 0; i < 20; i++)
		{
			float angle = random.nextFloat()*2*(float)Math.PI;
			int distance = village.getVillageRadius()+random.nextInt(8);
			int x = center.posX+MathHelper.floor_float(MathHelper.cos(angle)*distance);
			int z = center.posZ+MathHelper.floor_float(MathHelper.sin(angle)*distance);
			if(!world.checkChunksExist(x-8, 0, z-8, x+8, 0, z+8))
				continue;
			int y = world.getTopSolidOrLiquidBlock(x, z);
			if(World.doesBlockHaveSolidTopSurface(world, x, y-1, z)&&!world.getBlock(x, y, z).getMaterial().isLiquid())
				return new int[]{x, y, z};
		}
		return null;
	}
}
