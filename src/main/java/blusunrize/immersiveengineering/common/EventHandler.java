package blusunrize.immersiveengineering.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

import WayofTime.alchemicalWizardry.api.event.TeleposeEvent;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.ObfuscationReflectionHelper;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemCraftedEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemPickupEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.client.model.ModelMinecart;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderMinecart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.entity.EntityEvent.EntityConstructing;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.NoteBlockEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.shader.IShaderItem;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseMinecart;
import blusunrize.immersiveengineering.api.tool.IDrillHead;
import blusunrize.immersiveengineering.api.tool.INoisyTool;
import blusunrize.immersiveengineering.api.wires.utils.IElectricDamageSource;
import blusunrize.immersiveengineering.client.models.ModelShaderMinecart;
import blusunrize.immersiveengineering.common.blocks.BlockIEBase;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.ISpawnInterdiction;
import blusunrize.immersiveengineering.common.blocks.TileEntityImmersiveConnectable;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFluidPipe;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMultiblockPart;
import blusunrize.immersiveengineering.common.blocks.stone.MapSamples;
import blusunrize.immersiveengineering.common.blocks.wooden.ItemBlockCrate;
import blusunrize.immersiveengineering.common.crafting.RecipeAttachment;
import blusunrize.immersiveengineering.common.entities.EntityPropertiesShaderCart;
import blusunrize.immersiveengineering.common.entities.illager.EngineerRaid;
import blusunrize.immersiveengineering.common.items.ItemShield;
import blusunrize.immersiveengineering.common.items.ItemSkyhook;
import blusunrize.immersiveengineering.common.util.GliderFlight;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.IELogger;
import blusunrize.immersiveengineering.common.util.IEPotions;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.MineableBlocks;
import blusunrize.immersiveengineering.common.util.TreeFeller;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.compat.computercraft.TileEntityRequest;
import blusunrize.immersiveengineering.common.util.network.MessageMinecartShaderSync;
import blusunrize.immersiveengineering.common.util.network.MessageNoisyToolAttack;
import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import blusunrize.immersiveengineering.common.util.network.ServerNetworkTaskQueue;

public class EventHandler
{
	/** Things to do in the next tick, for tiles that can not look around yet when they are loaded */
	public static final Queue<Runnable> SERVER_TASKS = new ConcurrentLinkedQueue<Runnable>();
	public static ArrayList<ISpawnInterdiction> interdictionTiles = new ArrayList<ISpawnInterdiction>();
	public static Set<TileEntityRequest> ccRequestedTEs = Collections.newSetFromMap(new ConcurrentHashMap<TileEntityRequest, Boolean>());
	public static Set<TileEntityRequest> cachedRequestResults = Collections.newSetFromMap(new ConcurrentHashMap<TileEntityRequest, Boolean>());
	@SubscribeEvent
	public void onLoad(WorldEvent.Load event)
	{
		if(!event.world.isRemote && event.world.provider.dimensionId==0)
			IESaveData.load(event.world);
		if(event.world.isRemote)
		{
			if(!ModelShaderMinecart.rendersReplaced)
			{
				for(Object render : RenderManager.instance.entityRenderMap.values())
					if(RenderMinecart.class.isAssignableFrom(render.getClass()))
					{
						Object o = ObfuscationReflectionHelper.getPrivateValue(RenderMinecart.class, (RenderMinecart) render, "field_77013_a", "modelMinecart");
						if (o instanceof ModelMinecart)
						{
							ModelMinecart wrapped = (ModelMinecart) o;
							ObfuscationReflectionHelper.setPrivateValue(RenderMinecart.class, (RenderMinecart) render, (ModelMinecart) new ModelShaderMinecart(wrapped), "field_77013_a", "modelMinecart");
						}
					}
				ModelShaderMinecart.rendersReplaced = true;
			}
		}
	}
	//transferPerTick
	@SubscribeEvent
	public void onSave(WorldEvent.Save event)
	{
		IESaveData.setDirty(0);
	}
	@SubscribeEvent
	public void onUnload(WorldEvent.Unload event)
	{
		TileEntityFluidPipe.forgetOutputs(event.world);
		IESaveData.setDirty(0);
	}

	@SubscribeEvent
	public void onEntityConstructing(EntityConstructing event)
	{
		if(event.entity instanceof EntityMinecart)
		{
			for(Class<? extends EntityMinecart> invalid : ShaderCaseMinecart.invalidMinecartClasses)
				if(invalid.isAssignableFrom(event.entity.getClass())) return;
			event.entity.registerExtendedProperties(EntityPropertiesShaderCart.PROPERTY_NAME, new EntityPropertiesShaderCart());
		}
	}
	@SubscribeEvent
	public void onEntityJoiningWorld(EntityJoinWorldEvent event)
	{
		if(!event.entity.worldObj.isRemote && event.entity instanceof EntityItemFrame)
			MapSamples.refresh(((EntityItemFrame)event.entity).getDisplayedItem(), event.entity.worldObj);
		if(event.entity.worldObj.isRemote && event.entity instanceof EntityMinecart && event.entity.getExtendedProperties(EntityPropertiesShaderCart.PROPERTY_NAME)!=null)
			ImmersiveEngineering.packetHandler.sendToServer(new MessageMinecartShaderSync(event.entity));
	}
	@SubscribeEvent
	public void onLivingUpdate(LivingEvent.LivingUpdateEvent event)
	{
		if(!event.entityLiving.worldObj.isRemote && event.entityLiving instanceof EntityPlayer)
			ItemBlockCrate.updateHiding((EntityPlayer)event.entityLiving);
	}
	@SubscribeEvent
	public void onSetAttackTarget(LivingSetAttackTargetEvent event)
	{
		if(event.target instanceof EntityPlayer && event.entityLiving instanceof EntityLiving && !ItemBlockCrate.canNotice(event.entityLiving, (EntityPlayer)event.target))
			((EntityLiving)event.entityLiving).setAttackTarget(null);
	}
	/** Finds a player under a crate and takes it from them */
	private static void uncover(EntityPlayer finder, EntityPlayer hidden)
	{
		finder.setCurrentItemOrArmor(0, hidden.getCurrentArmor(2));
		hidden.setCurrentItemOrArmor(3, null);
		for(EntityPlayer player : new EntityPlayer[]{finder, hidden})
			MessageStatus.show(player, new ChatComponentText("!").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED).setBold(true)));
		finder.worldObj.playSoundAtEntity(finder, "immersiveengineering:alert", 1, 1);
	}
	@SubscribeEvent
	public void onEntityInteract(EntityInteractEvent event)
	{
		if(!event.entityPlayer.worldObj.isRemote && event.target instanceof EntityPlayer && event.entityPlayer.getCurrentEquippedItem()==null && ItemBlockCrate.isHidden((EntityPlayer)event.target))
		{
			uncover(event.entityPlayer, (EntityPlayer)event.target);
			event.setCanceled(true);
			return;
		}
		if(event.target instanceof EntityLivingBase && OreDictionary.itemMatches(new ItemStack(IEContent.itemRevolver,1,OreDictionary.WILDCARD_VALUE), event.entityPlayer.getCurrentEquippedItem(), false))
			event.setCanceled(true);
		if(!event.entityPlayer.worldObj.isRemote && event.target instanceof EntityMinecart && event.entityPlayer.getCurrentEquippedItem()!=null && event.entityPlayer.getCurrentEquippedItem().getItem() instanceof IShaderItem)
		{
			EntityPropertiesShaderCart properties = EntityPropertiesShaderCart.get(event.target);
			if(properties!=null)
			{
				ItemStack held = event.entityPlayer.getCurrentEquippedItem();
				properties.setShader(((IShaderItem)held.getItem()).getShaderName(held));
				ImmersiveEngineering.packetHandler.sendToDimension(new MessageMinecartShaderSync(event.target), event.target.dimension);
				event.setCanceled(true);
			}
		}
	}



	@SubscribeEvent
	public void onServerTick(ServerTickEvent event)
	{
		if(event.phase==TickEvent.Phase.START)
		{
			ServerNetworkTaskQueue.drain();
			//Only those that are there now; they may add more
			for(int i=SERVER_TASKS.size(); i>0; i--)
			{
				Runnable task = SERVER_TASKS.poll();
				if(task!=null)
					task.run();
			}
		}
	}

	@SubscribeEvent
	public void onWorldTick(WorldTickEvent event)
	{
		if(event.phase==TickEvent.Phase.END && FMLCommonHandler.instance().getEffectiveSide()==Side.SERVER)
		{
			EngineerRaid.tick(event.world);
			// CC tile entity requests
			Iterator<TileEntityRequest> it;
			it = cachedRequestResults.iterator();
			while (it.hasNext())
			{
				TileEntityRequest req = it.next();
				if (!ccRequestedTEs.contains(req))
				{
					it.remove();
					continue;
				}
				req.te = req.w.getTileEntity(req.x, req.y, req.z);
			}
			it = ccRequestedTEs.iterator();
			int timeout = 100;
			while (it.hasNext() && timeout > 0)
			{
				TileEntityRequest req = it.next();
				synchronized (req)
				{
					req.te = req.w.getTileEntity(req.x, req.y, req.z);
					req.checked = true;
					req.notifyAll();
				}
				it.remove();
				timeout--;
				cachedRequestResults.add(req);
			}
			TreeFeller.tick(event.world);
		}
	}

	/** Bags prefer shaders that a player never had */
	@SubscribeEvent
	public void onItemPickup(ItemPickupEvent event)
	{
		ItemStack stack = event.pickedUp.getEntityItem();
		if(!event.player.worldObj.isRemote&&stack!=null&&stack.getItem() instanceof IShaderItem&&((IShaderItem)stack.getItem()).getShaderName(stack)!=null)
		{
			ShaderRegistry.markShaderReceived(event.player.getUniqueID(), ((IShaderItem)stack.getItem()).getShaderName(stack));
			IESaveData.setDirty(0);
		}
	}
	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event)
	{
		if(event.phase==TickEvent.Phase.START)
		{
			ItemShield.keepRaised(event.player);
			GliderFlight.onTickStart(event.player);
		}
		else
		{
			IEContent.itemPowerpack.tickAttached(event.player);
			GliderFlight.onTickEnd(event.player);
		}
		if(event.phase==TickEvent.Phase.END && !event.player.worldObj.isRemote && event.player.ticksExisted%20==0)
			for(ItemStack stack : event.player.inventory.mainInventory)
				MapSamples.refresh(stack, event.player.worldObj);
	}

	@SubscribeEvent
	public void harvestCheck(PlayerEvent.HarvestCheck event)
	{
		if(event.block instanceof BlockIEBase && event.entityPlayer.getCurrentEquippedItem()!=null && event.entityPlayer.getCurrentEquippedItem().getItem().getToolClasses(event.entityPlayer.getCurrentEquippedItem()).contains(Lib.TOOL_HAMMER))
		{
			MovingObjectPosition mop = Utils.getMovingObjectPositionFromPlayer(event.entityPlayer.worldObj, event.entityPlayer, true);
			if(mop!=null && mop.typeOfHit==MovingObjectPosition.MovingObjectType.BLOCK)
				if(((BlockIEBase)event.block).allowHammerHarvest(event.entityPlayer.worldObj.getBlockMetadata(mop.blockX, mop.blockY, mop.blockZ)))
					event.success=true;
		}

	}
	@SubscribeEvent
	public void onFlowerPotUsed(PlayerInteractEvent event)
	{
		if(event.action!=PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || event.world.isRemote)
			return;
		ItemStack stack = event.entityPlayer.getCurrentEquippedItem();
		if(stack==null || stack.getItem()!=IEContent.itemSeeds || event.world.getBlock(event.x, event.y, event.z)!=Blocks.flower_pot)
			return;
		TileEntity pot = event.world.getTileEntity(event.x, event.y, event.z);
		if(event.world.getBlockMetadata(event.x, event.y, event.z)!=0 || pot instanceof TileEntityFlowerPot&&((TileEntityFlowerPot)pot).getFlowerPotItem()!=null)
			return;
		event.world.setBlock(event.x, event.y, event.z, IEContent.blockPottedHemp, 0, 3);
		if(!event.entityPlayer.capabilities.isCreativeMode && --stack.stackSize<=0)
			event.entityPlayer.setCurrentItemOrArmor(0, null);
		event.useBlock = Event.Result.DENY;
		event.useItem = Event.Result.DENY;
	}
	@SubscribeEvent
	public void bloodMagicTeleposer(TeleposeEvent event)
	{
		TileEntity tI = event.initialWorld.getTileEntity(event.initialX, event.initialY, event.initialZ);
		TileEntity tF = event.finalWorld.getTileEntity(event.finalX, event.finalY, event.finalZ);
		if(tI instanceof TileEntityImmersiveConnectable || tF instanceof TileEntityImmersiveConnectable)
			event.setCanceled(true);
		if(tI instanceof TileEntityMultiblockPart || tF instanceof TileEntityMultiblockPart)
			event.setCanceled(true);
	}

	/** Where the things go that mobs drop when a machine kills them */
	public static HashMap<UUID, Consumer<ItemStack>> crusherMap = new HashMap<UUID, Consumer<ItemStack>>();
	@SubscribeEvent(priority=EventPriority.LOWEST)
	public void onLivingDropsLowest(LivingDropsEvent event)
	{
		if(!event.isCanceled() && Lib.DMG_Crusher.equals(event.source.getDamageType()))
		{
			Consumer<ItemStack> crusher = crusherMap.get(event.entityLiving.getUniqueID());
			if(crusher!=null)
			{
				for(EntityItem item: event.drops)
					if(item!=null && item.getEntityItem()!=null)
						crusher.accept(item.getEntityItem());
				crusherMap.remove(event.entityLiving.getUniqueID());
				event.setCanceled(true);
			}
		}
	}
	@SubscribeEvent
	public void onLivingDrops(LivingDropsEvent event)
	{
		if(!event.isCanceled() && event.entityLiving instanceof IBossDisplayData)
		{
			String entityName = event.entityLiving.getClass().getSimpleName().toLowerCase();
			for(String name : Config.getStringArray("blacklistBosses"))
				if(name.toLowerCase(Locale.US).equals(entityName))
					return;

			event.drops.add(new EntityItem(event.entityLiving.worldObj, event.entityLiving.posX,event.entityLiving.posY,event.entityLiving.posZ, ShaderRegistry.makeShaderBag(EnumRarity.epic)));
		}
	}

	@SubscribeEvent(priority=EventPriority.LOWEST)
	public void onLivingHurt(LivingHurtEvent event)
	{
		if(event.source.isFireDamage() && event.entityLiving.getActivePotionEffect(IEPotions.flammable)!=null)
		{
			int amp = event.entityLiving.getActivePotionEffect(IEPotions.flammable).getAmplifier();
			float mod = 1.5f + ((amp*amp)*.5f);
			event.ammount *= mod;
		}
		EntityLivingBase attacker = event.source.getSourceOfDamage() instanceof EntityLivingBase?(EntityLivingBase)event.source.getSourceOfDamage(): null;
		if(attacker!=null)
			event.ammount += ItemSkyhook.getFallDamage(attacker);
		if(event.entityLiving instanceof EntityPlayer && !event.entityLiving.worldObj.isRemote)
			IEContent.itemPowerpack.onAttacked((EntityPlayer)event.entityLiving, event.source.getEntity());
		if((event.source.getDamageType().equals("flux") || event.source.getDamageType().equals(Lib.DMG_RazorShock) || event.source instanceof IElectricDamageSource) && event.entityLiving.getActivePotionEffect(IEPotions.conductive)!=null)
		{
			int amp = event.entityLiving.getActivePotionEffect(IEPotions.conductive).getAmplifier();
			float mod = 1.5f + ((amp*amp)*.5f); 
			event.ammount *= mod;
		}
	}
	@SubscribeEvent
	public void onLivingJump(LivingJumpEvent event)
	{
		if(event.entityLiving.getActivePotionEffect(IEPotions.sticky)!=null)
			event.entityLiving.motionY -= (event.entityLiving.getActivePotionEffect(IEPotions.sticky).getAmplifier()+1)*0.2F;
		else if(event.entityLiving.isPotionActive(IEPotions.concreteFeet))
			event.entityLiving.motionX = event.entityLiving.motionY = event.entityLiving.motionZ = 0;
	}

	@SubscribeEvent
	public void freeFromConcrete(LivingEvent.LivingUpdateEvent event)
	{
		EntityLivingBase living = event.entityLiving;
		if(living.worldObj.isRemote || !living.isPotionActive(IEPotions.concreteFeet))
			return;
		int x = MathHelper.floor_double(living.posX), y = MathHelper.floor_double(living.boundingBox.minY), z = MathHelper.floor_double(living.posZ);
		if(!MineableBlocks.isConcrete(living.worldObj.getBlock(x, y, z), living.worldObj.getBlockMetadata(x, y, z)))
			living.removePotionEffect(IEPotions.concreteFeet.id);
	}

	@SubscribeEvent
	public void onEnderTeleport(EnderTeleportEvent event)
	{
		if(event.entityLiving.isPotionActive(IEPotions.stunned))
			event.setCanceled(true);
		if(event.entityLiving.isCreatureType(EnumCreatureType.monster, false))
		{
			synchronized (interdictionTiles) {
				Iterator<ISpawnInterdiction> it = interdictionTiles.iterator();
				while(it.hasNext())
				{
					ISpawnInterdiction interdictor = it.next();
					if(interdictor instanceof TileEntity)
					{
						if(((TileEntity)interdictor).isInvalid() || ((TileEntity)interdictor).getWorldObj()==null)
							it.remove();
						else if( ((TileEntity)interdictor).getWorldObj().provider.dimensionId==event.entity.worldObj.provider.dimensionId && ((TileEntity)interdictor).getDistanceFrom(event.entity.posX, event.entity.posY, event.entity.posZ)<=interdictor.getInterdictionRangeSquared())
							event.setCanceled(true);
					}
					else if(interdictor instanceof Entity)
					{
						if(((Entity)interdictor).isDead || ((Entity)interdictor).worldObj==null)
							it.remove();
						else if(((Entity)interdictor).worldObj.provider.dimensionId==event.entity.worldObj.provider.dimensionId && ((Entity)interdictor).getDistanceSqToEntity(event.entity)<=interdictor.getInterdictionRangeSquared())
							event.setCanceled(true);
					}
				}
			}
		}
	}
	@SubscribeEvent
	public void onEntitySpawnCheck(LivingSpawnEvent.CheckSpawn event)
	{
		if(event.getResult() == Event.Result.ALLOW||event.getResult() == Event.Result.DENY)
			return;
		if(event.entityLiving.isCreatureType(EnumCreatureType.monster, false))
		{
			synchronized (interdictionTiles) {
				Iterator<ISpawnInterdiction> it = interdictionTiles.iterator();
				while(it.hasNext())
				{
					ISpawnInterdiction interdictor = it.next();
					if(interdictor instanceof TileEntity)
					{
						if(((TileEntity)interdictor).isInvalid() || ((TileEntity)interdictor).getWorldObj()==null)
							it.remove();
						else if( ((TileEntity)interdictor).getWorldObj().provider.dimensionId==event.entity.worldObj.provider.dimensionId && ((TileEntity)interdictor).getDistanceFrom(event.entity.posX, event.entity.posY, event.entity.posZ)<=interdictor.getInterdictionRangeSquared())
							event.setResult(Event.Result.DENY);
					}
					else if(interdictor instanceof Entity)
					{
						if(((Entity)interdictor).isDead || ((Entity)interdictor).worldObj==null)
							it.remove();
						else if(((Entity)interdictor).worldObj.provider.dimensionId==event.entity.worldObj.provider.dimensionId && ((Entity)interdictor).getDistanceSqToEntity(event.entity)<=interdictor.getInterdictionRangeSquared())
							event.setResult(Event.Result.DENY);
					}
				}
			}
		}
	}

	@SubscribeEvent
	public void onItemCrafted(ItemCraftedEvent event)
	{
		if(event.crafting!=null)
			RecipeAttachment.leaveAttached(event.crafting, event.craftMatrix);
		if(event.player!=null)
			for(IEAchievements.AchievementIE achievement : IEAchievements.normalCraftingAchievements)
			{
				if(achievement.triggerItems!=null && achievement.triggerItems.length>0)
				{
					for(ItemStack trigger : achievement.triggerItems)
						if(OreDictionary.itemMatches(trigger, event.crafting, true))
						{
							event.player.triggerAchievement(achievement);
							break;
						}
				}
				else if(OreDictionary.itemMatches(achievement.theItemStack, event.crafting, true))
					event.player.triggerAchievement(achievement);
			}

		if(event.crafting!=null && ItemNBTHelper.hasKey(event.crafting, "jerrycanFilling"))
		{
			int drain = ItemNBTHelper.getInt(event.crafting, "jerrycanFilling");
			for(int i=0;i<event.craftMatrix.getSizeInventory();i++)
			{
				ItemStack stackInSlot = event.craftMatrix.getStackInSlot(i);
				if(stackInSlot!=null)
					if(IEContent.itemJerrycan.equals(stackInSlot.getItem()) && ItemNBTHelper.hasKey(stackInSlot, "fluid"))
					{
						ItemNBTHelper.setInt(stackInSlot, "jerrycanDrain", drain);
						break;
					}
			}
			ItemNBTHelper.remove(event.crafting, "jerrycanFilling");	
		}
	}

	@SubscribeEvent(priority=EventPriority.LOWEST)
	public void onBlockPlaced(BlockEvent.PlaceEvent event)
	{
		if(event.player!=null && !event.isCanceled())
			for(IEAchievements.AchievementIE achievement : IEAchievements.placementAchievements)
			{
				if(achievement.triggerItems!=null && achievement.triggerItems.length>0)
				{
					for(ItemStack trigger : achievement.triggerItems)
						if(OreDictionary.itemMatches(trigger, event.itemInHand, true))
						{
							event.player.triggerAchievement(achievement);
							break;
						}
				}
				else if(OreDictionary.itemMatches(achievement.theItemStack, event.itemInHand, true))
					event.player.triggerAchievement(achievement);
			}
	}

	@SubscribeEvent(priority=EventPriority.HIGHEST)
	public void onToolAttack(LivingAttackEvent event)
	{
		Entity attacker = event.source.getEntity();
		if(attacker instanceof EntityLivingBase && !attacker.worldObj.isRemote && attacker.worldObj instanceof WorldServer && INoisyTool.isAbleNoisyTool(((EntityLivingBase)attacker).getHeldItem()))
			for(EntityPlayer player : ((WorldServer)attacker.worldObj).getEntityTracker().getTrackingPlayers(attacker))
				ImmersiveEngineering.packetHandler.sendTo(new MessageNoisyToolAttack((EntityLivingBase)attacker), (EntityPlayerMP)player);
	}
	@SubscribeEvent
	public void onShieldHit(LivingAttackEvent event)
	{
		ItemShield.onAttack(event);
	}
	@SubscribeEvent
	public void onAnvilChange(AnvilUpdateEvent event)
	{
		if(event.left!=null && event.left.getItem() instanceof IDrillHead && ((IDrillHead)event.left.getItem()).getHeadDamage(event.left)>0)
		{
			if(event.right!=null && event.left.getItem().getIsRepairable(event.left, event.right))
			{
				event.output = event.left.copy();
				int repair = Math.min(
						((IDrillHead)event.output.getItem()).getHeadDamage(event.output),
						((IDrillHead)event.output.getItem()).getMaximumHeadDamage(event.output)/4);
				int cost = 0;
				for(;repair>0&&cost<event.right.stackSize; ++cost)
				{
					((IDrillHead)event.output.getItem()).damageHead(event.output, -repair);
					event.cost += Math.max(1, repair/200);
					repair = Math.min(
							((IDrillHead)event.output.getItem()).getHeadDamage(event.output),
							((IDrillHead)event.output.getItem()).getMaximumHeadDamage(event.output)/4);
				}
				event.materialCost = cost;

				if(event.name==null || event.name.isEmpty())
				{
					if(event.left.hasDisplayName())
					{
						event.cost += 5;
						event.output.func_135074_t();
					}
				}
				else if (!event.name.equals(event.left.getDisplayName()))
				{
					event.cost += 5;
					if(event.left.hasDisplayName())
						event.cost += 2;
					event.output.setStackDisplayName(event.name);
				}
			}
		}
	}
	public static TileEntity requestTE(World w, int x, int y, int z)
	{
		TileEntityRequest req = new TileEntityRequest(w, x, y, z);
		TileEntity te = null;
		Iterator<TileEntityRequest> it = cachedRequestResults.iterator();
		while (it.hasNext())
		{
			TileEntityRequest curr = it.next();
			if (req.equals(curr))
				te = curr.te;
		}
		if (te!=null)
			return te;
		synchronized (req)
		{
			ccRequestedTEs.add(req);
			int timeout = 100;
			while (!req.checked&&timeout>0)
			{
				// i don't really know why this is necessary, but the requests sometimes time out without this
				if (!ccRequestedTEs.contains(req))
					ccRequestedTEs.add(req);
				try
				{
					req.wait(50);
				}
				catch (InterruptedException e)
				{}
				timeout--;
			}
			if (!req.checked)
			{
				IELogger.info("Timeout while requesting a TileEntity");
				return w.getTileEntity(x, y, z);
			}
		}
		return req.te;
	}

	/** A resonant note block has its own sound, which carries further */
	@SubscribeEvent
	public void onNoteBlock(NoteBlockEvent.Play event)
	{
		if(event.world.isRemote||event.world.getBlock(event.x, event.y-1, event.z)!=IEContent.blockMetalEngineering||event.world.getBlockMetadata(event.x, event.y-1, event.z)!=0)
			return;
		event.setCanceled(true);
		int note = event.getVanillaNoteId();
		((WorldServer)event.world).func_147487_a("note", event.x+.5, event.y+1.2, event.z+.5, 0, note/24d, 0, 0, 1);
		event.world.playSoundEffect(event.x+.5, event.y+.5, event.z+.5, "immersiveengineering:note_block_resonanz", 3, (float)Math.pow(2, (note-12)/12d));
	}
}
