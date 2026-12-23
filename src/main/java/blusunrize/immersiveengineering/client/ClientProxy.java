package blusunrize.immersiveengineering.client;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.jadarstudios.developercapes.DevCapes;
import com.mojang.authlib.GameProfile;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCauldron;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntityReddustFX;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.api.ManualHelper;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.tool.IBulletContainer;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.client.fx.EntityFXBubble;
import blusunrize.immersiveengineering.client.fx.EntityFXChimneySmoke;
import blusunrize.immersiveengineering.client.fx.EntityFXFluidSplash;
import blusunrize.immersiveengineering.client.fx.EntityFXFractal;
import blusunrize.immersiveengineering.client.fx.EntityFXSparks;
import blusunrize.immersiveengineering.client.fx.EntityFXVibration;
import blusunrize.immersiveengineering.client.gui.DeviceGuis;
import blusunrize.immersiveengineering.client.gui.GuiCrate;
import blusunrize.immersiveengineering.client.gui.GuiMaintenanceKit;
import blusunrize.immersiveengineering.client.gui.GuiRevolver;
import blusunrize.immersiveengineering.client.gui.GuiStonecutter;
import blusunrize.immersiveengineering.client.gui.GuiToolbox;
import blusunrize.immersiveengineering.client.gui.MachineGuis;
import blusunrize.immersiveengineering.client.gui.TileScreens;
import blusunrize.immersiveengineering.client.models.ModelIllager;
import blusunrize.immersiveengineering.client.nei.NEITabs;
import blusunrize.immersiveengineering.client.render.BlockRenderCanon;
import blusunrize.immersiveengineering.client.render.BlockRenderFeedthrough;
import blusunrize.immersiveengineering.client.render.BlockRenderMetalDecoration;
import blusunrize.immersiveengineering.client.render.BlockRenderWoodenDecoration;
import blusunrize.immersiveengineering.client.render.BuzzsawRenderer;
import blusunrize.immersiveengineering.client.render.ChemthrowerRenderer;
import blusunrize.immersiveengineering.client.render.CoresampleRenderer;
import blusunrize.immersiveengineering.client.render.DrillRenderer;
import blusunrize.immersiveengineering.client.render.EntityRenderChemthrowerShot;
import blusunrize.immersiveengineering.client.render.EntityRenderFluorescentTube;
import blusunrize.immersiveengineering.client.render.EntityRenderGunpowderBarrel;
import blusunrize.immersiveengineering.client.render.EntityRenderIllager;
import blusunrize.immersiveengineering.client.render.EntityRenderNone;
import blusunrize.immersiveengineering.client.render.EntityRenderRailgunShot;
import blusunrize.immersiveengineering.client.render.EntityRenderRevolvershot;
import blusunrize.immersiveengineering.client.render.EntityRenderRobotWolf;
import blusunrize.immersiveengineering.client.render.EntityRenderSawblade;
import blusunrize.immersiveengineering.client.render.FluorescentTubeRenderer;
import blusunrize.immersiveengineering.client.render.ItemRenderCanon;
import blusunrize.immersiveengineering.client.render.PowerpackRenderer;
import blusunrize.immersiveengineering.client.render.RailgunRenderer;
import blusunrize.immersiveengineering.client.render.RevolverRenderer;
import blusunrize.immersiveengineering.client.render.ShieldRenderer;
import blusunrize.immersiveengineering.client.render.TileRenderArcFurnace;
import blusunrize.immersiveengineering.client.render.TileRenderAutoWorkbench;
import blusunrize.immersiveengineering.client.render.TileRenderBlastFurnacePreheater;
import blusunrize.immersiveengineering.client.render.TileRenderBottlingMachine;
import blusunrize.immersiveengineering.client.render.TileRenderBucketWheel;
import blusunrize.immersiveengineering.client.render.TileRenderChargingStation;
import blusunrize.immersiveengineering.client.render.TileRenderCloche;
import blusunrize.immersiveengineering.client.render.TileRenderCrusher;
import blusunrize.immersiveengineering.client.render.TileRenderDieselGenerator;
import blusunrize.immersiveengineering.client.render.TileRenderMetalPress;
import blusunrize.immersiveengineering.client.render.TileRenderMill;
import blusunrize.immersiveengineering.client.render.TileRenderMixer;
import blusunrize.immersiveengineering.client.render.TileRenderSampleDrill;
import blusunrize.immersiveengineering.client.render.TileRenderSawmill;
import blusunrize.immersiveengineering.client.render.TileRenderShaderBanner;
import blusunrize.immersiveengineering.client.render.TileRenderSheetmetalTank;
import blusunrize.immersiveengineering.client.render.TileRenderSign;
import blusunrize.immersiveengineering.client.render.TileRenderSilo;
import blusunrize.immersiveengineering.client.render.TileRenderSqueezer;
import blusunrize.immersiveengineering.client.render.TileRenderTeslaCoil;
import blusunrize.immersiveengineering.client.render.TileRenderTurret;
import blusunrize.immersiveengineering.client.render.TileRenderWorkbench;
import blusunrize.immersiveengineering.client.render.ToolRenderer;
import blusunrize.immersiveengineering.client.render.WireRenderer;
import blusunrize.immersiveengineering.common.CommonProxy;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.ICanonBlock;
import blusunrize.immersiveengineering.common.blocks.TileEntityImmersiveConnectable;
import blusunrize.immersiveengineering.common.blocks.cloth.TileEntityShaderBanner;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityArcFurnace;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBlastFurnacePreheater;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBottlingMachine;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBucketWheel;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityChargingStation;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCloche;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCrusher;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityDieselGenerator;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMetalPress;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySampleDrill;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySawmill;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySheetmetalTank;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySilo;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySqueezer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurretChem;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurretGun;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.shaped.TileEntityIESign;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityCoresample;
import blusunrize.immersiveengineering.common.blocks.wooden.ItemBlockCrate;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWatermill;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWindmill;
import blusunrize.immersiveengineering.common.entities.EntityChemthrowerShot;
import blusunrize.immersiveengineering.common.entities.EntityFireworkShot;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import blusunrize.immersiveengineering.common.entities.EntityGunpowderBarrel;
import blusunrize.immersiveengineering.common.entities.EntityMinecartCrate;
import blusunrize.immersiveengineering.common.entities.EntityRailgunShot;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershot;
import blusunrize.immersiveengineering.common.entities.EntityRobotWolf;
import blusunrize.immersiveengineering.common.entities.EntitySawblade;
import blusunrize.immersiveengineering.common.entities.EntitySkylineHook;
import blusunrize.immersiveengineering.common.entities.illager.EntityBulwark;
import blusunrize.immersiveengineering.common.entities.illager.EntityCommando;
import blusunrize.immersiveengineering.common.entities.illager.EntityFusilier;
import blusunrize.immersiveengineering.common.gui.ContainerMachine;
import blusunrize.immersiveengineering.common.gui.ContainerStonecutter;
import blusunrize.immersiveengineering.common.gui.ContainerToolbox;
import blusunrize.immersiveengineering.common.items.ItemMaintenanceKit;
import blusunrize.immersiveengineering.common.items.ItemToolbox;
import blusunrize.immersiveengineering.common.util.IESound;
import blusunrize.immersiveengineering.common.util.ItemCooldowns;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.network.MessagePowerpackAntenna;
import blusunrize.immersiveengineering.common.util.network.MessageSkyhookSync;
import blusunrize.immersiveengineering.common.util.network.MessageWireSync;

public class ClientProxy extends CommonProxy
{
	public static FontRenderer nixieFontOptional;
	public static IENixieFontRender nixieFont;
	public static boolean isThorfusionLoaded;

	public void preInit()
	{
		isThorfusionLoaded = Loader.isModLoaded("thorfusion");
	}

	@Override
	public void init()
	{
		nixieFontOptional = Config.getBoolean("nixietubeFont")?new IENixieFontRender():ClientUtils.font();
		nixieFont = new IENixieFontRender();
		//METAL
		NEITabs.send();
		RenderingRegistry.registerBlockHandler(new BlockRenderCanon());
		RenderingRegistry.registerBlockHandler(new BlockRenderFeedthrough());
		WireRenderer wires = new WireRenderer();
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityImmersiveConnectable.class, wires);
		MinecraftForge.EVENT_BUS.register(wires);
		FMLCommonHandler.instance().bus().register(wires);
		FMLCommonHandler.instance().bus().register(new ClientWires());
		RenderingRegistry.registerBlockHandler(new BlockRenderMetalDecoration());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityChargingStation.class, new TileRenderChargingStation());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityShaderBanner.class, new TileRenderShaderBanner());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySampleDrill.class, new TileRenderSampleDrill());
		CoresampleRenderer coresample = new CoresampleRenderer();
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCoresample.class, coresample);
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCloche.class, new TileRenderCloche());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityWatermill.class, new TileRenderMill());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityWindmill.class, new TileRenderMill());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretChem.class, new TileRenderTurret());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretGun.class, new TileRenderTurret());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTeslaCoil.class, new TileRenderTeslaCoil());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityModWorkbench.class, new TileRenderWorkbench());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBlastFurnacePreheater.class, new TileRenderBlastFurnacePreheater());
		// MULTIBLOCKS
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDieselGenerator.class, new TileRenderDieselGenerator());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMixer.class, new TileRenderMixer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySawmill.class, new TileRenderSawmill());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySqueezer.class, new TileRenderSqueezer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCrusher.class, new TileRenderCrusher());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBucketWheel.class, new TileRenderBucketWheel());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityArcFurnace.class, new TileRenderArcFurnace());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySheetmetalTank.class, new TileRenderSheetmetalTank());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySilo.class, new TileRenderSilo());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBottlingMachine.class, new TileRenderBottlingMachine());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMetalPress.class, new TileRenderMetalPress());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityAutoWorkbench.class, new TileRenderAutoWorkbench());
		//WOOD

		RenderingRegistry.registerBlockHandler(new BlockRenderWoodenDecoration());
		//STONE
		//CLOTH

		//REVOLVER
		MinecraftForgeClient.registerItemRenderer(IEContent.itemRevolver, new RevolverRenderer());
		for(Object block : Block.blockRegistry)
			if(block instanceof ICanonBlock&&Item.getItemFromBlock((Block)block)!=null)
				MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock((Block)block), new ItemRenderCanon(block==IEContent.blockStripCurtain));
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(IEContent.blockCoresample), coresample);
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityIESign.class, new TileRenderSign());
		RenderingRegistry.registerEntityRenderingHandler(EntityBulwark.class, new EntityRenderIllager("bulwark", new ModelIllager.Bulwark()));
		RenderingRegistry.registerEntityRenderingHandler(EntityCommando.class, new EntityRenderIllager("commando", new ModelIllager.Commando()));
		RenderingRegistry.registerEntityRenderingHandler(EntityFusilier.class, new EntityRenderIllager("fusilier", new ModelIllager.Fusilier()));
		RenderingRegistry.registerEntityRenderingHandler(EntityGunpowderBarrel.class, new EntityRenderGunpowderBarrel());
		RenderingRegistry.registerEntityRenderingHandler(EntityRevolvershot.class, new EntityRenderRevolvershot());
		RenderingRegistry.registerEntityRenderingHandler(EntityFireworkShot.class, new RenderSnowball(Items.fireworks));
		IEKeybinds.register();
		//DRILL
		MinecraftForgeClient.registerItemRenderer(IEContent.itemDrill, new DrillRenderer());
		MinecraftForgeClient.registerItemRenderer(IEContent.itemBuzzsaw, new BuzzsawRenderer());
		//ZIPLINE
		RenderingRegistry.registerEntityRenderingHandler(EntitySkylineHook.class, new EntityRenderNone());
		//CHEMTHROWER
		MinecraftForgeClient.registerItemRenderer(IEContent.itemChemthrower, new ChemthrowerRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityChemthrowerShot.class, new EntityRenderChemthrowerShot());
		//VOLTMETER
		MinecraftForgeClient.registerItemRenderer(IEContent.itemTool, new ToolRenderer("voltmeter")
		{
			@Override
			public boolean handleRenderType(ItemStack stack, ItemRenderType type)
			{
				return stack.getItemDamage()==2&&super.handleRenderType(stack, type);
			}
		});
		//WORN AND HELD THINGS
		MinecraftForgeClient.registerItemRenderer(IEContent.itemPowerpack, new PowerpackRenderer());
		MinecraftForgeClient.registerItemRenderer(IEContent.itemShield, new ShieldRenderer());
		MinecraftForgeClient.registerItemRenderer(IEContent.itemFluorescentTube, new FluorescentTubeRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityFluorescentTube.class, new EntityRenderFluorescentTube());
		RenderingRegistry.registerEntityRenderingHandler(EntityRobotWolf.class, new EntityRenderRobotWolf());
		//TOOLBOX
		MinecraftForgeClient.registerItemRenderer(IEContent.itemToolbox, new ItemRenderCanon(IEContent.blockToolbox));
		//RAILGUN
		MinecraftForgeClient.registerItemRenderer(IEContent.itemRailgun, new RailgunRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityRailgunShot.class, new EntityRenderRailgunShot());
		RenderingRegistry.registerEntityRenderingHandler(EntitySawblade.class, new EntityRenderSawblade());
		/** TODO when there is an actual model for it =P
		MinecraftForgeClient.registerItemRenderer(IEContent.itemSkyhook, new ItemRenderSkyhook());
		 */

		ClientEventHandler handler = new ClientEventHandler();
		MinecraftForge.EVENT_BUS.register(handler);
		FMLCommonHandler.instance().bus().register(handler);

		if(!isThorfusionLoaded)
		{
			try
			{
				DevCapes.getInstance().registerConfig("https://raw.githubusercontent.com/maggi373/files/main/capes/cape.json");
			}
			catch(Exception e)
			{
				System.out.print("Cant load capes\n"+e);
			}
		}
	}

	@Override
	public void receiveWire(MessageWireSync message)
	{
		ClientWires.receive(message);
	}
	@Override
	public void showObstructedWire(Connection connection, Collection<ChunkCoordinates> blocking)
	{
		ClientUtils.mc().func_152344_a(() -> ClientWires.showFailed(connection, blocking));
	}
	@Override
	public void receiveSkyhook(MessageSkyhookSync message)
	{
		ClientUtils.mc().func_152344_a(() -> message.applyTo(ClientUtils.mc().theWorld));
	}
	@Override
	public void startSkyhookSound(EntitySkylineHook hook)
	{
		ClientUtils.mc().getSoundHandler().playSound(new SkyhookSound(hook));
	}
	@Override
	public void openTileScreen(TileEntity tile)
	{
		TileScreens.open(tile);
	}

	@Override
	public void receiveShaders(Collection<ResourceLocation> shaders)
	{
		ClientUtils.mc().func_152344_a(() -> {
			if(ClientUtils.mc().thePlayer!=null)
				ShaderRegistry.receivedShaders.replaceValues(ClientUtils.mc().thePlayer.getUniqueID(), shaders);
		});
	}

	@Override
	public void postInit()
	{
		IEManual.init();
	}
	@Override
	public void serverStarting()
	{
	}

	@Override
	public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z)
	{
		TileEntity te = world.getTileEntity(x, y, z);
		if(te instanceof TileEntityMachine&&((TileEntityMachine)te).master()!=null)
		{
			GuiContainer gui = MachineGuis.create(player.inventory, ((TileEntityMachine)te).master(), ((TileEntityMachine)te).getCell());
			if(gui!=null)
				return gui;
		}
		if(ID==Lib.GUIID_Revolver && player.getCurrentEquippedItem()!=null && player.getCurrentEquippedItem().getItem() instanceof IBulletContainer)
			return new GuiRevolver(player.inventory, world);
		if(ID==Lib.GUIID_Manual && ManualHelper.getManual()!=null && player.getCurrentEquippedItem()!=null && OreDictionary.itemMatches(new ItemStack(IEContent.itemTool,1,3), player.getCurrentEquippedItem(), false))
			return ManualHelper.getManual().getGui();
		if(ID==Lib.GUIID_Device && te instanceof TileEntityDevice)
			return DeviceGuis.create(player.inventory, (TileEntityDevice)te);
		if(ID==Lib.GUIID_CartCrate && world.getEntityByID(x) instanceof EntityMinecartCrate)
			return new GuiCrate(player.inventory, (EntityMinecartCrate)world.getEntityByID(x));
		//		if(ID==Lib.GUIID_Workbench && player.getCurrentEquippedItem()!=null && player.getCurrentEquippedItem().getItem() instanceof ItemDrill)
		//			return new GuiDrill(player.inventory, world);
		if(ID==Lib.GUIID_MaintenanceKit && player.getCurrentEquippedItem()!=null && player.getCurrentEquippedItem().getItem() instanceof ItemMaintenanceKit)
			return new GuiMaintenanceKit(player.inventory);
		if(ID==Lib.GUIID_Stonecutter)
			return new GuiStonecutter(new ContainerStonecutter(player.inventory, world, x, y, z));
		if(ID==Lib.GUIID_Toolbox && player.getCurrentEquippedItem()!=null && player.getCurrentEquippedItem().getItem() instanceof ItemToolbox)
			return new GuiToolbox(ContainerToolbox.ofHeld(player.inventory));
		return null;
	}

	@Override
	public void startItemCooldown(Item item, int ticks)
	{
		ClientUtils.mc().func_152344_a(() -> {
			if(item!=null&&ClientUtils.mc().thePlayer!=null)
			{
				ItemCooldowns.add(ClientUtils.mc().thePlayer, item, ticks);
				ClientUtils.mc().thePlayer.clearItemInUse();
			}
		});
	}
	@Override
	public void receiveAntenna(MessagePowerpackAntenna message)
	{
		ClientUtils.mc().func_152344_a(() -> PowerpackRenderer.setAttached(message));
	}
	@Override
	public void setPlayerHidden(int entity, boolean hidden)
	{
		ClientUtils.mc().func_152344_a(() -> {
			if(hidden)
				ItemBlockCrate.HIDDEN_PLAYERS.add(entity);
			else
				ItemBlockCrate.HIDDEN_PLAYERS.remove(entity);
		});
	}

	/** Playing machine loops, one per tile and sound name. */
	HashMap<String, IESound> soundMap = new HashMap<String, IESound>();
	private static String tileSoundKey(String soundName, TileEntity tile)
	{
		return soundName+"@"+tile.xCoord+","+tile.yCoord+","+tile.zCoord;
	}
	@Override
	public void handleTileSound(String soundName, TileEntity tile, boolean tileActive, float volume, float pitch)
	{
		handleSound(soundName, tile, tileActive, volume, pitch, tile.xCoord, tile.yCoord, tile.zCoord);
	}
	private void handleSound(String soundName, TileEntity tile, boolean tileActive, float volume, float pitch, double x, double y, double z)
	{
		EntityLivingBase viewer = ClientUtils.mc().renderViewEntity;
		//Vanilla attenuates positioned sounds to silence at this distance; past it the loop would only hold a sound channel
		double range = 16*Math.max(volume, 1);
		if(!tileActive || viewer==null || viewer.getDistanceSq(x, y, z)>range*range)
		{
			stopTileSound(soundName, tile);
			return;
		}
		String key = tileSoundKey(soundName, tile);
		IESound sound = soundMap.get(key);
		if(sound!=null)
		{
			//The engine drops loops on world change, resource reload or when out of channels; retry those once per second
			boolean recheck = tile.getWorldObj().getTotalWorldTime()%20==0;
			if(!sound.isDonePlaying() && (!recheck || ClientUtils.mc().getSoundHandler().isSoundPlaying(sound)))
				return;
		}
		Iterator<IESound> it = soundMap.values().iterator();
		while(it.hasNext())
			if(it.next().isDonePlaying())
				it.remove();
		soundMap.put(key, ClientUtils.generatePositionedIESound("immersiveengineering:"+soundName, volume, pitch, true, 0, x, y, z));
	}
	@Override
	public void stopTileSound(String soundName, TileEntity tile)
	{
		IESound sound = soundMap.remove(tileSoundKey(soundName, tile));
		if(sound!=null)
		{
			sound.donePlaying = true;
			ClientUtils.mc().getSoundHandler().stopSound(sound);
		}
	}
	@Override
	public void handleMachineSound(String soundName, TileEntityMachine machine, boolean active, float volume, double x, double y, double z)
	{
		Vec3 place = machine.toWorld(x, y, z);
		handleSound(soundName, machine, active, volume, 1, place.xCoord, place.yCoord, place.zCoord);
	}
	@Override
	public void stopMachineSounds(TileEntityMachine machine)
	{
		String place = tileSoundKey("", machine);
		Iterator<Map.Entry<String, IESound>> it = soundMap.entrySet().iterator();
		while(it.hasNext())
		{
			Map.Entry<String, IESound> entry = it.next();
			if(entry.getKey().endsWith(place))
			{
				entry.getValue().donePlaying = true;
				ClientUtils.mc().getSoundHandler().stopSound(entry.getValue());
				it.remove();
			}
		}
	}
	@Override
	public void receiveGuiState(final int windowId, final NBTTagCompound state)
	{
		//Handlers run in the network thread
		ClientUtils.mc().func_152344_a(() -> {
			EntityPlayer player = ClientUtils.mc().thePlayer;
			if(player!=null&&player.openContainer instanceof ContainerMachine&&player.openContainer.windowId==windowId)
				((ContainerMachine<?>)player.openContainer).machine.readGui(state);
		});
	}
	@Override
	public void spawnChimneySmoke(World world, double x, double y, double z, double mx, double my, double mz)
	{
		ClientUtils.mc().effectRenderer.addEffect(new EntityFXChimneySmoke(world, x, y, z, mx, my, mz));
	}
	@Override
	public void spawnVibrationFX(World world, double x, double y, double z, double targetX, double targetY, double targetZ, int time)
	{
		ClientUtils.mc().effectRenderer.addEffect(new EntityFXVibration(world, x, y, z, targetX, targetY, targetZ, time));
	}
	@Override
	public void showStatus(IChatComponent text)
	{
		ClientUtils.mc().ingameGUI.func_110326_a(text.getFormattedText(), false);
	}
	@Override
	public void spawnFractalFX(double x, double y, double z, Vec3 dir, double scale, int colourOut, int colourIn)
	{
		if(ClientUtils.mc().theWorld!=null)
			ClientUtils.mc().effectRenderer.addEffect(new EntityFXFractal(ClientUtils.mc().theWorld, x, y, z, dir, scale, colourOut, colourIn));
	}
	@Override
	public void spawnBubbleFX(World world, double x, double y, double z)
	{
		ClientUtils.mc().effectRenderer.addEffect(new EntityFXBubble(world, x, y, z));
	}
	@Override
	public void spawnFluidSplashFX(World world, FluidStack fluid, double x, double y, double z)
	{
		ClientUtils.mc().effectRenderer.addEffect(new EntityFXFluidSplash(world, fluid, x, y, z));
	}
	@Override
	public void spawnSparkFX(World world, double x, double y, double z, double mx, double my, double mz)
	{
		EntityFX particle = new EntityFXSparks(world, x,y,z, mx,my,mz);
		Minecraft.getMinecraft().effectRenderer.addEffect(particle);
	}
	@Override
	public void spawnRedstoneFX(World world, double x, double y, double z, double mx, double my, double mz, float size, float r, float g, float b)
	{
		EntityReddustFX particle = new EntityReddustFX(world, x,y,z, size, 0,0,0);
		particle.motionX*=mx;
		particle.motionY*=my;
		particle.motionZ*=mz;
		particle.setRBGColorF(r,g,b);
		ClientUtils.mc().effectRenderer.addEffect(particle);
		Minecraft.getMinecraft().effectRenderer.addEffect(particle);
	}

	@Override
	public void draw3DBlockCauldron()
	{
		RenderBlocks blockRender = RenderBlocks.getInstance();
		blockRender.setRenderBounds(0, 0, 0, 1, 1, 1);
		Tessellator.instance.startDrawingQuads();
		Tessellator.instance.addTranslation(-.5f, -.5f, -.5f);
		blockRender.renderFaceYPos(Blocks.cauldron, 0,0,0, Blocks.cauldron.getBlockTextureFromSide(1));
		IIcon icon = Blocks.cauldron.getBlockTextureFromSide(2);
		blockRender.renderFaceXNeg(Blocks.cauldron, 0,0,0, icon);
		blockRender.renderFaceXPos(Blocks.cauldron, 0,0,0, icon);
		blockRender.renderFaceZNeg(Blocks.cauldron, 0,0,0, icon);
		blockRender.renderFaceZPos(Blocks.cauldron, 0,0,0, icon);
		float f4 = 0.125F;
		blockRender.renderFaceXPos(Blocks.cauldron, ((float)0 - 1.0F + f4), (double)0, (double)0, icon);
		blockRender.renderFaceXNeg(Blocks.cauldron, (double)((float)0 + 1.0F - f4), (double)0, (double)0, icon);
		blockRender.renderFaceZPos(Blocks.cauldron, (double)0, (double)0, (double)((float)0 - 1.0F + f4), icon);
		blockRender.renderFaceZNeg(Blocks.cauldron, (double)0, (double)0, (double)((float)0 + 1.0F - f4), icon);
		IIcon iicon1 = BlockCauldron.getCauldronIcon("inner");
		blockRender.renderFaceYPos(Blocks.cauldron, (double)0, (double)((float)0 - 1.0F + 0.25F), (double)0, iicon1);
		blockRender.renderFaceYNeg(Blocks.cauldron, (double)0, (double)((float)0 + 1.0F - 0.75F), (double)0, iicon1);
		Tessellator.instance.addTranslation(.5f, .5f, .5f);
		Tessellator.instance.draw();
	}

	@Override
	public String[] splitStringOnWidth(String s, int w)
	{
		return ((List<String>)ClientUtils.font().listFormattedStringToWidth(s, w)).toArray(new String[0]);
	}

	@Override
	public EntityPlayer getClientPlayer()
	{
		return ClientUtils.mc().thePlayer;
	}
	@Override
	public World getClientWorld()
	{
		return ClientUtils.mc().theWorld;
	}

	@Override
	public String getNameFromUUID(String uuid)
	{
		return Minecraft.getMinecraft().func_152347_ac().fillProfileProperties(new GameProfile(UUID.fromString(uuid.replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5")), null), false).getName();
	}
}
