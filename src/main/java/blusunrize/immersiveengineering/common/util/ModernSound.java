package blusunrize.immersiveengineering.common.util;

import cpw.mods.fml.common.Loader;
import net.minecraft.world.World;

import java.lang.reflect.Method;

/**
 * Sounds of later versions of the game. Et Futurum gets them from the servers of the game, for those who ask for them
 * before it starts; without it there is a similar sound of this version, or none.
 */
public enum ModernSound
{
	WORK_MASON("entity.villager.work_mason", "neutral", null),
	WORK_TOOLSMITH("entity.villager.work_toolsmith", "neutral", null),
	WORK_CARTOGRAPHER("entity.villager.work_cartographer", "neutral", null),
	VINDICATOR_AMBIENT("entity.vindicator.ambient", "hostile", "mob.villager.idle"),
	VINDICATOR_DEATH("entity.vindicator.death", "hostile", "mob.villager.death"),
	PILLAGER_AMBIENT("entity.pillager.ambient", "hostile", "mob.villager.idle"),
	PILLAGER_DEATH("entity.pillager.death", "hostile", "mob.villager.death"),
	SHIELD_BLOCK("item.shield.block", "player", "mob.zombie.wood"),
	SHIELD_BREAK("item.shield.break", "player", "random.break"),
	BUNDLE_INSERT("item.bundle.insert", "player", "random.pop"),
	STONECUTTER_SELECT("ui.stonecutter.select_recipe", "block", "gui.button.press"),
	STONECUTTER_TAKE("ui.stonecutter.take_result", "block", "dig.stone"),
	PAGE_TURN("item.book.page_turn", "player", null),
	AXE_STRIP("item.axe.strip", "block", null),
	COPPER_BULB_ON("block.copper_bulb.turn_on", "block", "random.click"),
	COPPER_BULB_OFF("block.copper_bulb.turn_off", "block", "random.click"),
	COPPER_DOOR_OPEN("block.copper_door.open", "block", "random.door_open"),
	COPPER_DOOR_CLOSE("block.copper_door.close", "block", "random.door_close"),
	IRON_DOOR_OPEN("block.iron_door.open", "block", "random.door_open"),
	IRON_DOOR_CLOSE("block.iron_door.close", "block", "random.door_close"),
	IRON_TRAPDOOR_OPEN("block.iron_trapdoor.open", "block", "random.door_open"),
	IRON_TRAPDOOR_CLOSE("block.iron_trapdoor.close", "block", "random.door_close");

	private static final String MOD = "etfuturum";
	private static final String VERSION = "1.21.10";
	private static boolean available;

	private final String event;
	private final String category;
	private final String substitute;

	ModernSound(String event, String category, String substitute)
	{
		this.event = event;
		this.category = category;
		this.substitute = substitute;
	}

	/** Asks for the sounds; has to be done while the mods are constructed */
	public static void register()
	{
		if(Loader.isModLoaded(MOD))
			try
			{
				Class<?> configClass = Class.forName("makamys.mclib.ext.assetdirector.ADConfig");
				Object config = configClass.newInstance();
				Method adder = configClass.getMethod("addSoundEvent", String.class, String.class, String.class);
				for(ModernSound sound : values())
					adder.invoke(config, VERSION, sound.event, sound.category);
				Class.forName("makamys.mclib.ext.assetdirector.AssetDirectorAPI").getMethod("register", configClass).invoke(null, config);
				available = true;
			} catch(ReflectiveOperationException|LinkageError e)
			{
				IELogger.info("This version of Et Futurum can't get the sounds of later versions: "+e);
			}
	}

	/** @return how the game knows the sound, or null if there is nothing to hear */
	public String getName()
	{
		return available?"minecraft_"+VERSION+":"+event: substitute;
	}
	/** Plays the sound on the server for everyone who is close */
	public void play(World world, double x, double y, double z, float volume, float pitch)
	{
		if(!world.isRemote&&getName()!=null)
			world.playSoundEffect(x, y, z, getName(), volume, pitch);
	}
	/** Plays the sound on the server like doors do */
	public void playInBlock(World world, int x, int y, int z)
	{
		play(world, x+.5, y+.5, z+.5, 1, world.rand.nextFloat()*.1f+.9f);
	}
}
