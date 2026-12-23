package blusunrize.immersiveengineering.common;

import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.SawmillRecipe;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.crafting.CrusherRecipe;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.api.crafting.MultiblockRecipe;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import java.util.Locale;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.common.villagers.IEProfession;
import blusunrize.immersiveengineering.common.world.IEWorldGen;
import blusunrize.immersiveengineering.api.wires.WireLogger;
import java.util.HashMap;

import com.google.common.collect.Sets;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.common.items.ItemJerrycan;
import blusunrize.immersiveengineering.common.util.IELogger;
import blusunrize.immersiveengineering.common.util.IEPotions;
import blusunrize.immersiveengineering.common.util.compat.IECompatModule;

public class Config
{
	public static HashMap<String, Boolean> config_boolean = new HashMap();
	public static HashMap<String, Integer> config_int = new HashMap();
	public static HashMap<String, Double> config_double = new HashMap();
	public static HashMap<String, double[]> config_doubleArray = new HashMap();
	public static HashMap<String, int[]> config_intArray = new HashMap();
	public static HashMap<String, String[]> config_stringArray = new HashMap();

	static Configuration config;
	public static void init(FMLPreInitializationEvent event)
	{
		config = new Configuration(event.getSuggestedConfigurationFile());
		config.load();

		double currentVersion = ImmersiveEngineering.VERSION_D;
		Property propLastVersion = config.get("general","LastVersion",.54, "The last version of IE that was run in this instance. DO NOT CHANGE THIS, IT WILL BREAK THINGS.");
		//		Property propReGen = config.get("general", "RegenTransferValues", true);
		double lastVersion = propLastVersion.getDouble();
		if(lastVersion<currentVersion)
		{
			propLastVersion.set(currentVersion);
			IELogger.info("The Previous Version of IE was outdated!");
			if(lastVersion<.6)
			{
				IELogger.info("The config on transfer rates of IE wires will be reset to the default.");
				config.getCategory("general").remove("Cable transfer rates");
				config.getCategory("general").remove("Cable loss");
			}
			if(lastVersion<.61)
			{
				IELogger.info("The config on bullet damage will be reset to the default.");
				config.getCategory("tools").remove("BulletDamage-Casull");
				config.getCategory("tools").remove("BulletDamage-AP");
				config.getCategory("tools").remove("BulletDamage-Buck");
				config.getCategory("tools").remove("BulletDamage-Dragon");
				config.getCategory("tools").remove("BulletDamage-Homing");
				config.getCategory("tools").remove("BulletDamage-Wolfpack");
				config.getCategory("tools").remove("BulletDamage-WolfpackPart");
				config.getCategory("tools").remove("BulletDamage-Silver");
				config.getCategory("tools").remove("BulletDamage-Potion");
			}
			if(lastVersion<.73)
			{
				IELogger.info("Values that now follow modern Immersive Engineering will be reset to the default.");
				config.getCategory("general").remove("Cable loss");
				config.getCategory("machines").remove("Core Sample Drill: Evaluation Time");
				config.getCategory("machines").remove("Excavator: Mineral Depletion");
				config.getCategory("machines").remove("ChargingStation: Charge");
				config.getCategory("tools").remove("BulletDamage-Dragon");
				config.getCategory("tools").remove("BulletDamage-Wolfpack");
				config.getCategory("tools").remove("BulletDamage-WolfpackPart");
			}
			if(lastVersion<.74)
			{
				IELogger.info("The config on colour and length of IE wires will be reset to the default.");
				config.getCategory("general").remove("Cable colouration");
				config.getCategory("general").remove("Cable length");
			}
			config.getCategory("general").remove("Show Update News");
		}

		Property connectionValidation = config.get("general", "Validate Connections", false, "Drop connections with non-existing endpoints when loading the world. Use with care and backups and only when suspecting corrupted data. This option will check and load all connection endpoints and may slow down the world loading process.");
		if(connectionValidation.getBoolean())
		{
			IELogger.warn("Connection validation enabled");
		}
		setBoolean("validateConnections", connectionValidation.getBoolean());

		Property cableProperty = config.get("general", "Cable transfer rates", new int[]{2048,8192,32768,0,0}, "The transfer rates in RF/t for the cable tiers (copper, electrum, HV, Structural Rope & Cable(no transfer) )");
		if(cableProperty.getIntList().length<5)
			cableProperty.set(new int[]{2048,8192,32768,0,0});
		setIntArray("cableTransferRate", cableProperty.getIntList());

		cableProperty = config.get("general", "Cable loss", new double[]{.0125,.003,.0008,1,1}, "The share of received power lost over the full length of a wire, compounding along the path, for the cable tiers (copper, electrum, HV, Structural Rope & Cable(no transfer) )");
		if(cableProperty.getDoubleList().length<5)
			cableProperty.set(new double[]{.0125,.003,.0008,1,1});
		setDoubleArray("cableLossRatio", cableProperty.getDoubleList());

		int[] colours = {0xb36c3f,0xeda045,0x6f6f6f,0x967e6d,0x6f6f6f,0xff2f2f,0xfaf1de,0x9d857a};
		cableProperty = config.get("general", "Cable colouration", colours, "The colours of the wires (copper, electrum, HV, Structural Rope & Cable, Redstone, insulated copper, insulated electrum)");
		if(cableProperty.getIntList().length<8)
			cableProperty.set(colours);
		setIntArray("cableColouration", cableProperty.getIntList());

		int[] lengths = {16,16,32,32,32,32,16,16};
		cableProperty = config.get("general", "Cable length", lengths, "The maximum length cables can have, in the same order as the colours. Copper and Electrum should be similar, Steel is meant for long range transport, Structural Rope & Cables are purely decorational");
		if(cableProperty.getIntList().length<8)
			cableProperty.set(lengths);
		setIntArray("cableLength", cableProperty.getIntList());

		setBoolean("enableWireDamage", config.get("general", "Wire Damage", true, "If this is enabled, wires connected to power sources will cause damage to entities touching them. This shouldn't cause significant lag but possibly will.").getBoolean());
		setBoolean("blocksBreakWires", config.get("general", "Blocks Break Wires", true, "If this is enabled, placing a block in a wire will break it (drop the wire coil)").getBoolean());
		WireLogger.enabled = config.get("general", "Wire Logger", false, "Enable detailed logging for the wire network. This can be useful for developers to track down issues related to wires.").getBoolean();

		setBoolean("increasedRenderboxes", config.get("general", "Increased Renderboxes", true, "By default all devices that accept cables have increased renderbounds to show cables even if the block itself is not in view. Disabling this reduces them to their minimum sizes, which might improve FPS on low-power PCs").getBoolean());
		setBoolean("showTextOverlay", config.get("general", "Show Text Overlay", true, "Show the text overlay for various blocks, such as the configuration of capacitors or pumps").getBoolean());
		setBoolean("nixietubeFont", config.get("general", "NixietubeFont", true, "Set this to false to disable the super awesome looking nixie tube front for the voltmeter and other things").getBoolean());
		setBoolean("fancyItemHolding", config.get("general", "Fancy Item Holding", true, "Allows revolvers and other IE items to look properly held in 3rd person. This uses a coremod. Can be disabled in case of conflicts with other animation mods.").getBoolean());
		setInt("manualGuiScale", config.get("general", "Manual GUI Scale", 4, "Set the GUI scale of the Engineer's Manual. This uses the same numbers as Vanilla's GUI Scale and is therefor limited to the highest value available ingame.", 0, 32).getInt());
		setBoolean("badEyesight", config.get("general", "Bad Eyesight", false, "Set this to true if you suffer from bad eyesight. The Engineer's manual will be switched to a bold and darker text to improve readability.").getBoolean());
		ApiUtils.enableFractionDisplay = config.get("general", "Fluid Fractions", true, "Show fractions of fluids as fractions instead of decimals").getBoolean();
		setBoolean("tagTooltips", config.get("general", "Tag Tooltips", false, "Controls if item tooltips should contain the ore dictionary names of items. These tooltips are only visible in advanced tooltip mode (F3+H)").getBoolean());
		setDouble("increasedTileRenderdistance", config.get("general", "Increased Tile Renderdistance", 1.5, "Increase the distance at which certain TileEntities (specifically windmills) are still visible. This is a modifier, so set it to 1 for default render distance, to 2 for doubled distance and so on.").getDouble());
		setBoolean("disableHammerCrushing", config.get("general", "Disable Hammer Crushing", false, "Set this to true to completely disable the ore-crushing recipes with the Engineers Hammer").getBoolean());
		setInt("hammerDurabiliy", config.get("general", "Hammer Durability", 100, "The maximum durability of the Engineer's Hammer. Used up when hammering ingots into plates.").getInt());
		setInt("cutterDurabiliy", config.get("general", "Wire Cutter Durability", 250, "The maximum durability of the Engineer's Wire Cutters. Used up when cutting plates into wire.").getInt());
		setStringArray("preferredOres", config.get("general", "Preferred Ores", new String[]{"ImmersiveEngineering", "minecraft"}, "A list of preferred Mod IDs that results of IE processes should stem from, aka which mod you want the copper to come from. This affects the ores dug by the excavator, as well as those crushing recipes that don't have associated IE items. This list is in order of priority.").getStringList());
		setBoolean("showUpdateNews", config.get("general", "Show Update News", true, "Set this to false to hide the update news in the manual").getBoolean());
		setStringArray("blacklistBosses", config.get("general", "Shaderbag Blacklist", new String[]{"entitynpc", "entitycustomnpc", "entitywither", "entityirongolem"}, "A list entity class names that can not drop shader bags. This is necessary because some developers use the IBossDisplayData interface on entities that aren't actually bosses.").getStringList());
		setStringArray("earDefenders_SoundBlacklist", config.get("general", "Earmuffs Blacklist", new String[0], "A list of sounds that should not be muffled by the Ear Defenders. Adding to this list requires knowledge of the correct sound resource names.").getStringList());
		setBoolean("buildVillage", config.get("general", "Enable Village House", true, "Set this to false to prevent the engineer's village house from being generated").getBoolean());

        //adding option to disable autoreplacement for Graphit Electrodes


		setBoolean("ic2compat", config.get("general", "IC2 Compatability", true, "Set this to false to prevent wires from accepting and outputting EU").getBoolean());
		setBoolean("gregtechcompat", config.get("general", "GregTech Compatability", true, "Set this to false to prevent wires from outputting GregTech EU").getBoolean());
		setInt("euConversion", config.get("general", "EU Conversion", 4, "The amount of RF that equal 1 EU. 4 by default, so 4RF == 1EU and .25EU == 1RF").getInt());

		setBoolean("engineerRaids", config.get("general", "Engineer Raids", true, "Set this to false to stop engineers from attacking villages in some nights").getBoolean());
		IEProfession.readConfig(config);

		Property propConnectorInput = config.get("machines", "Wire Connector Input", new int[]{256,1024,4096}, "In- and output rates of LV,MV and HV Wire Conenctors. This is independant of the transferrate of the wires.");
		if(propConnectorInput.getIntList().length<3)
			propConnectorInput.set(new int[]{256,1024,4096});
		setIntArray("wireConnectorInput", propConnectorInput.getIntList());

		setInt("capacitorLV_storage", config.get("machines", "Capacitor LV: RF Storage", 100000, "The maximum amount of RF that can be stored in a low-voltage capacitor").getInt());
		setInt("capacitorLV_input", config.get("machines", "Capacitor LV: Input", 256, "The maximum amount of RF that can be input into a low-voltage capacitor (by IE net or other means)").getInt());
		setInt("capacitorLV_output", config.get("machines", "Capacitor LV: Output", 256, "The maximum amount of RF that can be output from a low-voltage capacitor (by IE net or other means)").getInt());

		setInt("capacitorMV_storage", config.get("machines", "Capacitor MV: RF Storage", 1000000, "The maximum amount of RF that can be stored in a medium-voltage capacitor").getInt());
		setInt("capacitorMV_input", config.get("machines", "Capacitor MV: Input", 1024, "The maximum amount of RF that can be input into a medium-voltage capacitor (by IE net or other means)").getInt());
		setInt("capacitorMV_output", config.get("machines", "Capacitor MV: Output", 1024, "The maximum amount of RF that can be output from a medium-voltage capacitor (by IE net or other means)").getInt());

		setInt("capacitorHV_storage", config.get("machines", "Capacitor HV: RF Storage", 4000000, "The maximum amount of RF that can be stored in a high-voltage capacitor").getInt());
		setInt("capacitorHV_input", config.get("machines", "Capacitor HV: Input", 4096, "The maximum amount of RF that can be input into a high-voltage capacitor (by IE net or other means)").getInt());
		setInt("capacitorHV_output", config.get("machines", "Capacitor HV: Output", 4096, "The maximum amount of RF that can be output from a high-voltage capacitor (by IE net or other means)").getInt());

		setDouble("dynamo_output", config.get("machines", "Dynamo: Output", 3d, "The base RF that is output by the dynamo. This will be modified by the rotation modifier of the attached water- or windmill").getDouble());
		setDouble("thermoelectric_output", config.get("machines", "Thermoelectric: Output", 1d, "Output modifier for the energy created by the Thermoelectric Generator").getDouble());
		setInt("lightning_output", config.get("machines", "Lightning Rod: Output", 4*4000000, "The RF that will be output by the lightning rod when it is struck").getInt());
		setInt("dieselGen_output", config.get("machines", "Diesel Generator: Output", 4096, "The RF per tick that the Diesel Generator will output. The burn time of the fuel determines the total output").getInt());

		setInt("heater_consumption", config.get("machines", "Heater: RF per Heat", 8, "The RF per tick consumed to add one heat to a furnace. Creates up to 4 heat in the startup time and then 1 heat per tick to keep it running").getInt());
		setInt("heater_speedupConsumption", config.get("machines", "Heater: Speedup", 24, "The RF per tick consumed to double the speed of the furnace. Only happens if furnace is at maximum heat.").getInt());

		setInt("sawmill_bladeDamage", Math.max(1, config.get("machines", "Sawmill: Blade Damage", 5, "The amount of damage a sawblade in the sawmill takes for a single recipe").getInt()));
		setInt("resonanz_observer_consumption", Math.max(1, config.get("machines", "Resonanz Observer: Consumption", 128, "The RF the Resonanz Observer will consume per tick to remain active").getInt()));
		setInt("resonanz_observer_paper_duration", Math.max(1, config.get("machines", "Resonanz Observer: Paper Duration", 60, "The duration in seconds that a single piece of paper will fuel the Resonanz Observer for").getInt()));
		setInt("resonanz_observer_radius", Math.max(1, config.get("machines", "Resonanz Observer: Radius", 32, "The radius in blocks the Resonanz Observer will cover. The actual loaded chunks may extend beyond this radius.").getInt()));
		setInt("radio_tower_consumption", Math.max(1, config.get("machines", "Radio Tower: Consumption", 128, "The RF the Radio Tower will consume per tick to remain active").getInt()));
		setInt("excavator_consumption", config.get("machines", "Excavator: Consumed", 4096, "The RF per tick the Excavator will consume to dig").getInt());
		setDouble("excavator_speed", config.get("machines", "Excavator: Speed", 1d, "The speed of the Excavator. Basically translates to how many degrees per tick it will turn.").getDouble());
		setBoolean("excavator_particles", config.get("machines", "Excavator: Particles", true, "Set this to false to disable the ridiculous amounts of particles the Excavator spawns").getBoolean());
		setInt("excavator_yield", config.get("machines", "Excavator: Vein Yield", 38400, "The maximum amount of yield one can get out of a vein with the excavator. Set zero or less to make it infinite").getInt());
		setDouble("excavator_chance", config.get("machines", "Excavator: Vein Threshold", .9, "What the noise has to exceed for a mineral vein to be generated, from 0 to 1. Higher means less likely.").getDouble());
		setDouble("excavator_initial_depletion", config.get("machines", "Excavator: Initial Depletion", .2, "The maximum depletion a vein can start with, from 0 to 1. A random part up to this value is depleted from a new vein.").getDouble());

		setInt("coredrill_time", config.get("machines", "Core Sample Drill: Evaluation Time", 200, "The length in ticks it takes for the Core Sample Drill to figure out which mineral is found in a chunk").getInt());
		setInt("coredrill_consumption", config.get("machines", "Core Sample Drill: Consumption", 40, "The RF per tick consumed by the Core Sample Drill").getInt());

		setInt("arcfurnace_electrodeDamage", config.get("machines", "Arc Furnace: Graphite Electrodes", 96000, "The maximum amount of damage Graphite Electrodes can take. While the furnace is working, electrodes sustain 1 damage per tick, so this is effectively the lifetime in ticks. The default value of 96000 makes them last for 8 consecutive ingame days").getInt());
		setBoolean("arcfurnace_recycle", config.get("machines", "Arc Furnace: Recycling", true, "Set this to false to disable the Arc Furnace's recycling of armors and tools").getBoolean());
		
		setInt("lantern_consumption", config.get("machines", "Powered Lantern: RF per tick", 1, "How much RF per tick the powered lantern draws").getInt());
		setInt("lantern_storage", config.get("machines", "Powered Lantern: Storage", 10, "How much RF the powered lantern can hold (should be greater than the power draw)").getInt());
		setInt("floodlight_consumption", config.get("machines", "Floodlight: RF per tick", 5, "How much RF per tick the floodlight draws").getInt());
		setInt("floodlight_storage", config.get("machines", "Floodlight: Storage", 80, "How much RF the floodlight can hold (must be at least 10x the power draw)").getInt());
		setBoolean("lantern_spawnPrevent", config.get("machines", "Powered Lantern: Spawn Prevention", true, "Set this to false to disable the mob-spawn prevention of the Powered Lantern").getBoolean());
		setBoolean("floodlight_spawnPrevent", config.get("machines", "Floodlight: Spawn Prevention", true, "Set this to false to disable the mob-spawn prevention of the Floodlight").getBoolean());
		
		setInt("pump_consumption", config.get("machines", "Fluid Pump: Consumed", 250, "The RF the Fluid Pump will consume to pick up a fluid block in the world").getInt());
		setInt("pump_consumption_accelerate", config.get("machines", "Fluid Pump: Acceleration", 5, "The RF the Fluid Pump will consume pressurize+accellerate fluids, increasing the transferrate").getInt());
		setBoolean("pump_infiniteWater", config.get("machines", "Fluid Pump: Infinite Water", true, "Set this to false to disable the fluid pump being able to draw infinite water from sources").getBoolean());
		setBoolean("pump_placeCobble", config.get("machines", "Fluid Pump: Cobble", true, "If this is set to true (default) the pump will replace fluids it picks up with cobblestone in order to reduce lag caused by flowing fluids.").getBoolean());
		setInt("assembler_consumption", config.get("machines", "Assembler: Consumed", 80, "The RF the Assembler will consume to craft an item from a recipe").getInt());
		setInt("charger_consumption", config.get("machines", "ChargingStation: Charge", 256, "The RF per tick the Charging Station can insert into an item. It goes faster while more than this is being supplied").getInt());
		setInt("cloche_consumption", config.get("machines", "Garden Cloche: Consumption", 8, "The RF per tick the Garden Cloche consumes to grow plants").getInt());
		setInt("cloche_fertilizer", config.get("machines", "Garden Cloche: Fertilizer", 6000, "The amount of ticks one dose of fertilizer lasts in the Garden Cloche").getInt());
		setInt("cloche_fluid", config.get("machines", "Garden Cloche: Fluid", 250, "The amount of fluid the Garden Cloche uses per dose of fertilizer").getInt());
		setDouble("cloche_growth_mod", config.get("machines", "Garden Cloche: Growth", 1d, "A modifier to apply to the total growing speed of the Garden Cloche").getDouble());
		setInt("preheater_consumption", config.get("machines", "BlastFurnacePreheater: Charge", 32, "The RF per tick the Blast Furnace Preheater will consume to speed up the Blast Furnace").getInt());
		setInt("teslacoil_consumption", config.get("machines", "Tesla Coil: Consumption", 256, "The RF the Tesla Coil will consume, simply to run").getInt());
		setInt("teslacoil_consumption_active", config.get("machines", "Tesla Coil: Active Consumption", 512, "The RF the Tesla Coil will consume when shocking an entity").getInt());
		setDouble("teslacoil_damage", config.get("machines", "Tesla Coil: Damage", 6d, "The amount of damage the Tesla Coil will do when shocking an entity").getDouble());
		setInt("turret_consumption", config.get("machines", "Turret: Consumption", 64, "The RF per tick any turret consumes to monitor the area").getInt());
		setInt("turret_chem_consumption", config.get("machines", "Chemthrower Turret: Consumption", 32, "The RF per tick the chemthrower turret consumes to shoot").getInt());
		setInt("turret_gun_consumption", config.get("machines", "Gun Turret: Consumption", 32, "The RF per tick the gun turret consumes to shoot").getInt());
		

		setModifiers(MetalPressRecipe.class, "Metal Press", true);
		setModifiers(CrusherRecipe.class, "Crusher", true);
		setModifiers(DieselHandler.SqueezerRecipe.class, "Squeezer", true);
		setModifiers(DieselHandler.FermenterRecipe.class, "Fermenter", true);
		setModifiers(BlueprintCraftingRecipe.class, "Auto Workbench", true);
		setModifiers(BottlingMachineRecipe.class, "Bottling Machine", true);
		setModifiers(MixerRecipe.class, "Mixer", true);
		setModifiers(SawmillRecipe.class, "Sawmill", true);
		setModifiers(ArcFurnaceRecipe.class, "Arc Furnace", true);
		setModifiers(DieselHandler.RefineryRecipe.class, "Refinery", false);

		IEWorldGen.readConfig(config);

		setDouble("BulletDamage-Casull", config.get("tools", "BulletDamage-Casull", 10d, "The amount of base damage a Casull Cartridge inflicts").getDouble());
		setDouble("BulletDamage-AP", config.get("tools", "BulletDamage-AP", 10d, "The amount of base damage an ArmorPiercing Cartridge inflicts").getDouble());
		setDouble("BulletDamage-Buck", config.get("tools", "BulletDamage-Buck", 2d, "The amount of base damage a single part of Buckshot inflicts").getDouble());
		setDouble("BulletDamage-Dragon", config.get("tools", "BulletDamage-Dragon", 1d, "The amount of base damage a DragonsBreath Cartridge inflicts").getDouble());
		setDouble("BulletDamage-Homing", config.get("tools", "BulletDamage-Homing", 10d, "The amount of base damage a Homing Cartridge inflicts").getDouble());
		setDouble("BulletDamage-Wolfpack", config.get("tools", "BulletDamage-Wolfpack", 4d, "The amount of base damage a Wolfpack Cartridge inflicts").getDouble());
		setDouble("BulletDamage-WolfpackPart", config.get("tools", "BulletDamage-WolfpackPart", 8d, "The amount of damage the sub-projectiles of the Wolfpack Cartridge inflict").getDouble());
		setDouble("BulletDamage-Silver", config.get("tools", "BulletDamage-Silver", 10d, "The amount of damage a silver bullet inflicts").getDouble());
		setDouble("BulletDamage-Potion", config.get("tools", "BulletDamage-Potion", 1d, "The amount of base damage a Phial Cartridge inflicts").getDouble());
		
		setBoolean("chemthrower_scroll", config.get("tools", "ChemThrower: Scroll", true, "Set this to false to disable the use of Sneak+Scroll to switch Chemthrower tanks.").getBoolean());
		setInt("chemthrower_consumption", config.get("tools", "ChemThrower: Consumed", 10, "The mb of fluid the Chemical Thrower will consume per tick of usage").getInt());
		
		setInt("railgun_consumption", config.get("tools", "Railgun: Consumed", 800, "The base amount of RF consumed per shot by the Railgun").getInt());
		setDouble("railgun_damage_multiplier", config.get("tools", "Railgun: Damage multiplier", 1D, "When something is hurt by a railgun, the default damage for the used projectile is multiplied by this value").getDouble());
		
		ItemJerrycan.blacklist = Sets.newHashSet(config.get("tools", "Jerrycan Blacklist", new String[]{}, "Using their fluid registry names, fluids can be specified here that won't be allowed in the jerrycan").getStringList());
		
		for(String key : IECompatModule.moduleClasses.keySet())
			setBoolean("compat_"+key, config.get("compatability", "Enable Compatmodule: "+key, true, "Set this to false to disable IE's built in compatability with "+key).getBoolean());

		config.save();
	}

	private static void setModifiers(Class<? extends MultiblockRecipe> recipes, String machine, boolean hasTime)
	{
		double energy = config.get("machines", machine+": Energy Modifier", 1d, "A modifier to apply to the energy costs of every "+machine.toLowerCase(Locale.ENGLISH)+" recipe", 1e-3, 1e3).getDouble();
		double time = !hasTime?1: config.get("machines", machine+": Time Modifier", 1d, "A modifier to apply to the time of every "+machine.toLowerCase(Locale.ENGLISH)+" recipe", 1e-3, 1e3).getDouble();
		MultiblockRecipe.setModifiers(recipes, time, energy);
	}

	public static void setBoolean(String key, boolean b)
	{
		config_boolean.put(key, b);
	}
	public static boolean getBoolean(String key)
	{
		Boolean b = config_boolean.get(key);
		return b!=null?b.booleanValue():false;
	}

	public static void setInt(String key, int i)
	{
		config_int.put(key, i);
	}
	public static int getInt(String key)
	{
		Integer i = config_int.get(key);
		return i!=null?i.intValue():0;
	}

	public static void setDouble(String key, double d)
	{
		config_double.put(key, d);
	}
	public static double getDouble(String key)
	{
		Double d = config_double.get(key);
		return d!=null?d.floatValue():0;
	}

	public static void setDoubleArray(String key, double[] dA)
	{
		config_doubleArray.put(key, dA);
	}
	public static double[] getDoubleArray(String key)
	{
		return config_doubleArray.get(key);
	}

	public static void setIntArray(String key, int[] iA)
	{
		config_intArray.put(key, iA);
	}
	public static int[] getIntArray(String key)
	{
		return config_intArray.get(key);
	}

	public static void setStringArray(String key, String[] dA)
	{
		config_stringArray.put(key, dA);
	}
	public static String[] getStringArray(String key)
	{
		return config_stringArray.get(key);
	}

	public static void removePotionID(String key)
	{
		config.getCategory("potions").remove(key);
	}
	public static int getPotionID(int base, String key)
	{
//		config.load();
		int i = config.get("potions", key, IEPotions.getNextPotionId(base), "The potion ID for the "+key+" potion effect").getInt();
		config.save();
		return i;
	}
}
