package blusunrize.immersiveengineering;

import java.io.InputStreamReader;
import java.net.URL;
import java.util.Arrays;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonStreamParser;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.MinecraftForge;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.common.CommonProxy;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.EventHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityChunkLoader;
import blusunrize.immersiveengineering.common.crafting.ArcRecycling;
import blusunrize.immersiveengineering.common.entities.illager.EngineerRaid;
import blusunrize.immersiveengineering.common.items.ItemRevolver;
import blusunrize.immersiveengineering.common.util.IELogger;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.ModernSound;
import blusunrize.immersiveengineering.common.util.TreeFeller;
import blusunrize.immersiveengineering.common.util.commands.CommandHandler;
import blusunrize.immersiveengineering.common.util.compat.IECompatModule;
import blusunrize.immersiveengineering.common.util.network.MessageBirthdayParty;
import blusunrize.immersiveengineering.common.util.network.MessageFractal;
import blusunrize.immersiveengineering.common.util.network.MessageGhostSlots;
import blusunrize.immersiveengineering.common.util.network.MessageGlide;
import blusunrize.immersiveengineering.common.util.network.MessageGuiState;
import blusunrize.immersiveengineering.common.util.network.MessageIncognitoSync;
import blusunrize.immersiveengineering.common.util.network.MessageItemCooldown;
import blusunrize.immersiveengineering.common.util.network.MessageMagnetEquip;
import blusunrize.immersiveengineering.common.util.network.MessageMaintenanceKit;
import blusunrize.immersiveengineering.common.util.network.MessageMinecartShaderSync;
import blusunrize.immersiveengineering.common.util.network.MessageNoisyToolAttack;
import blusunrize.immersiveengineering.common.util.network.MessageObstructedConnection;
import blusunrize.immersiveengineering.common.util.network.MessagePowerpackAntenna;
import blusunrize.immersiveengineering.common.util.network.MessageRequestBlockUpdate;
import blusunrize.immersiveengineering.common.util.network.MessageRevolverRotate;
import blusunrize.immersiveengineering.common.util.network.MessageScrollwheelItem;
import blusunrize.immersiveengineering.common.util.network.MessageShaderManual;
import blusunrize.immersiveengineering.common.util.network.MessageSkyhookSync;
import blusunrize.immersiveengineering.common.util.network.MessageSpeedloaderSync;
import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import blusunrize.immersiveengineering.common.util.network.MessageTileSync;
import blusunrize.immersiveengineering.common.util.network.MessageTileUpdate;
import blusunrize.immersiveengineering.common.util.network.MessageVoltmeter;
import blusunrize.immersiveengineering.common.util.network.MessageWireSync;
import blusunrize.immersiveengineering.common.wires.IEWireTypes;
import blusunrize.immersiveengineering.common.wires.WireCollisions;
import blusunrize.immersiveengineering.common.wires.WireNetworks;
import blusunrize.immersiveengineering.common.wires.WireSyncManager;
import blusunrize.immersiveengineering.common.world.IEWorldGen;

@Mod(modid=ImmersiveEngineering.MODID,name=ImmersiveEngineering.MODNAME,version = ImmersiveEngineering.VERSION, dependencies="after:Railcraft;before:TConstruct;after:ThermalFoundation;after:Avaritia")
public class ImmersiveEngineering
{
	public static final String MODID = "ImmersiveEngineering";
	public static final String MODNAME = "Immersive Engineering";
	public static final String VERSION = "0.7.9";
	public static final double VERSION_D = .74;

	@Mod.Instance(MODID)
	public static ImmersiveEngineering instance = new ImmersiveEngineering();
	@SidedProxy(clientSide="blusunrize.immersiveengineering.client.ClientProxy", serverSide="blusunrize.immersiveengineering.common.CommonProxy")
	public static CommonProxy proxy;

	public static final SimpleNetworkWrapper packetHandler = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);

	@Mod.EventHandler
	public void construct(FMLConstructionEvent event)
	{
		ModernSound.register();
	}
	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event)
	{
		IELogger.debug = VERSION.startsWith("${");
		Config.init(event);
		IEWireTypes.register();
		GlobalWireNetwork.provider = WireNetworks::create;
		IEContent.preInit();

		IEApi.modPreference = Arrays.asList(Config.getStringArray("preferredOres"));
		IEApi.prefixToIngotMap.put("ingot", new Integer[]{1,1});
		IEApi.prefixToIngotMap.put("nugget", new Integer[]{1,9});
		IEApi.prefixToIngotMap.put("block", new Integer[]{9,1});
		IEApi.prefixToIngotMap.put("plate", new Integer[]{1,1});
		IEApi.prefixToIngotMap.put("gear", new Integer[]{4,1});
		IEApi.prefixToIngotMap.put("rod", new Integer[]{1,2});
		IEApi.prefixToIngotMap.put("stick", new Integer[]{1,2});
		IEApi.prefixToIngotMap.put("wire", new Integer[]{1,2});
		IEApi.prefixToIngotMap.put("fence", new Integer[]{5,3});
		IECompatModule.doModulesPreInit();
	}
	@Mod.EventHandler
	public void init(FMLInitializationEvent event)
	{
		IEContent.init();

		IEWorldGen worldGen = new IEWorldGen();
		GameRegistry.registerWorldGenerator(worldGen, 0);
		ForgeChunkManager.setForcedChunkLoadingCallback(instance, TileEntityChunkLoader::onTicketsLoaded);
		MinecraftForge.EVENT_BUS.register(new EventHandler());
		FMLCommonHandler.instance().bus().register(new EventHandler());
		for(Object handler : new Object[]{worldGen, new WireNetworks(), new WireSyncManager.Events(), new WireCollisions()})
		{
			MinecraftForge.EVENT_BUS.register(handler);
			FMLCommonHandler.instance().bus().register(handler);
		}
		NetworkRegistry.INSTANCE.registerGuiHandler(instance, proxy);
		proxy.init();


		Lib.IC2 = Loader.isModLoaded("IC2") && Config.getBoolean("ic2compat");
		Lib.GREG = Loader.isModLoaded("gregtech") && Config.getBoolean("gregtechcompat");
		Config.setBoolean("ic2Manual", Lib.IC2);
		Config.setBoolean("gregManual", Lib.GREG);
		IECompatModule.doModulesInit();
		int messageId = 0;
		packetHandler.registerMessage(MessageTileSync.Handler.class, MessageTileSync.class, messageId++, Side.SERVER);
		packetHandler.registerMessage(MessageSpeedloaderSync.Handler.class, MessageSpeedloaderSync.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageSkyhookSync.Handler.class, MessageSkyhookSync.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageMinecartShaderSync.HandlerServer.class, MessageMinecartShaderSync.class, messageId++, Side.SERVER);
		packetHandler.registerMessage(MessageMinecartShaderSync.HandlerClient.class, MessageMinecartShaderSync.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageRequestBlockUpdate.Handler.class, MessageRequestBlockUpdate.class, messageId++, Side.SERVER);
		packetHandler.registerMessage(MessageNoisyToolAttack.Handler.class, MessageNoisyToolAttack.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageGuiState.Handler.class, MessageGuiState.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageWireSync.Handler.class, MessageWireSync.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageObstructedConnection.Handler.class, MessageObstructedConnection.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageIncognitoSync.Handler.class, MessageIncognitoSync.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageVoltmeter.HandlerServer.class, MessageVoltmeter.class, messageId++, Side.SERVER);
		packetHandler.registerMessage(MessageVoltmeter.HandlerClient.class, MessageVoltmeter.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageTileUpdate.Handler.class, MessageTileUpdate.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageBirthdayParty.Handler.class, MessageBirthdayParty.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageRevolverRotate.Handler.class, MessageRevolverRotate.class, messageId++, Side.SERVER);
		packetHandler.registerMessage(MessageScrollwheelItem.Handler.class, MessageScrollwheelItem.class, messageId++, Side.SERVER);
		packetHandler.registerMessage(MessageMagnetEquip.Handler.class, MessageMagnetEquip.class, messageId++, Side.SERVER);
		packetHandler.registerMessage(MessageMaintenanceKit.Handler.class, MessageMaintenanceKit.class, messageId++, Side.SERVER);
		packetHandler.registerMessage(MessageGlide.Handler.class, MessageGlide.class, messageId++, Side.SERVER);
		packetHandler.registerMessage(MessageItemCooldown.Handler.class, MessageItemCooldown.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessagePowerpackAntenna.Handler.class, MessagePowerpackAntenna.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageFractal.Handler.class, MessageFractal.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageShaderManual.ServerHandler.class, MessageShaderManual.class, messageId++, Side.SERVER);
		packetHandler.registerMessage(MessageShaderManual.ClientHandler.class, MessageShaderManual.class, messageId++, Side.CLIENT);
		packetHandler.registerMessage(MessageGhostSlots.Handler.class, MessageGhostSlots.class, messageId++, Side.SERVER);
		packetHandler.registerMessage(MessageStatus.Handler.class, MessageStatus.class, messageId++, Side.CLIENT);
	}
	@Mod.EventHandler
	public void postInit(FMLPostInitializationEvent event)
	{
		IEContent.postInit();
		proxy.postInit();
		new ThreadContributorSpecialsDownloader();
		IECompatModule.doModulesPostInit();
	}
	@Mod.EventHandler
	public void loadComplete(FMLLoadCompleteEvent event)
	{
		IECompatModule.doModulesLoadComplete();
		ShaderRegistry.compileWeight();
	}

	@Mod.EventHandler
	public void serverStarting(FMLServerStartingEvent event)
	{
		proxy.serverStarting();
		event.registerServerCommand(new CommandHandler());
	}
	@Mod.EventHandler
	public void serverStarted(FMLServerStartedEvent event)
	{
		if(Config.getBoolean("arcfurnace_recycle"))
			ArcRecycling.updateRecipes();
	}

	@Mod.EventHandler
	public void serverStopped(FMLServerStoppedEvent event)
	{
		WireSyncManager.onServerStopped();
		TreeFeller.clear();
		IEWorldGen.clear();
		EngineerRaid.clear();
	}

	public static CreativeTabs creativeTab = new CreativeTabs(MODID)
	{
		@Override
		public Item getTabIconItem()
		{
			return null;
		}
		@Override
		public ItemStack getIconItemStack()
		{
			return new ItemStack(IEContent.blockCapacitorLV);
		}
	};

	public static class ThreadContributorSpecialsDownloader extends Thread
	{
		public static ThreadContributorSpecialsDownloader activeThread;

		public ThreadContributorSpecialsDownloader()
		{
			setName("Immersive Engineering Contributors Thread");
			setDaemon(true);
			start();
			activeThread = this;
		}

		@Override
		public void run()
		{
			Gson gson = new Gson();
			try {
				IELogger.info("Attempting to download special revolvers from GitHub");
				URL url = new URL("https://raw.githubusercontent.com/chaos234/ImmersiveEngineering/master/contributorRevolvers.json");
				JsonStreamParser parser = new JsonStreamParser(new InputStreamReader(url.openStream()));
				while(parser.hasNext())
				{
					try{
						JsonElement je = parser.next();
						ItemRevolver.SpecialRevolver revolver = gson.fromJson(je, ItemRevolver.SpecialRevolver.class);
						if(revolver!=null)
						{
							if(revolver.uuid!=null)
								for(String uuid : revolver.uuid)
									ItemRevolver.specialRevolvers.put(uuid, revolver);
							ItemRevolver.specialRevolversByTag.put(!revolver.tag.isEmpty()?revolver.tag:revolver.flavour, revolver);
						}
					}catch(Exception excepParse)
					{
						IELogger.warn("Error on parsing a SpecialRevolver");
					}
				}
			} catch(Exception e) {
				IELogger.info("Could not load contributor+special revolver list.");
				e.printStackTrace();
			}
		}
	}
}
