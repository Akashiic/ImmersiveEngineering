package blusunrize.immersiveengineering.client;

import net.minecraft.client.resources.I18n;
import blusunrize.immersiveengineering.common.villagers.VillagerCareer;
import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.client.gui.GuiMerchant;
import net.minecraftforge.client.event.GuiOpenEvent;
import blusunrize.immersiveengineering.common.items.BannerPattern;
import blusunrize.immersiveengineering.common.items.ItemShader;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry.ShaderRegistryEntry;
import java.util.ArrayList;
import java.util.Map;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.block.Block;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.obj.Face;
import net.minecraftforge.client.model.obj.GroupObject;
import net.minecraftforge.client.model.obj.TextureCoordinate;
import net.minecraftforge.client.model.obj.WavefrontObject;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.oredict.OreDictionary;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.AdvancedAABB;
import blusunrize.immersiveengineering.api.crafting.BlastFurnaceRecipe;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.tool.IBulletContainer;
import blusunrize.immersiveengineering.api.tool.IScrollwheel;
import blusunrize.immersiveengineering.api.tool.ZoomHandler;
import blusunrize.immersiveengineering.api.tool.ZoomHandler.IZoomTool;
import blusunrize.immersiveengineering.api.wires.IWireCoil;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.client.canon.CanonModels;
import blusunrize.immersiveengineering.client.fx.ParticleRenderer;
import blusunrize.immersiveengineering.client.gui.GuiArcFurnace;
import blusunrize.immersiveengineering.client.gui.GuiBlastFurnace;
import blusunrize.immersiveengineering.client.models.ModelIEObj;
import blusunrize.immersiveengineering.client.render.TileRenderArcFurnace;
import blusunrize.immersiveengineering.client.render.WireRenderer;
import blusunrize.immersiveengineering.client.render.WornItemRenderer;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces;
import blusunrize.immersiveengineering.common.blocks.wooden.ItemBlockCrate;
import blusunrize.immersiveengineering.common.crafting.ArcRecycling;
import blusunrize.immersiveengineering.common.items.ItemChemthrower;
import blusunrize.immersiveengineering.common.items.ItemDieselTool;
import blusunrize.immersiveengineering.common.items.ItemRailgun;
import blusunrize.immersiveengineering.common.items.ItemRevolver;
import blusunrize.immersiveengineering.common.items.ItemShield;
import blusunrize.immersiveengineering.common.util.AttachedItems;
import blusunrize.immersiveengineering.common.util.GliderFlight;
import blusunrize.immersiveengineering.common.util.IEPotions;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.network.MessageRevolverRotate;
import blusunrize.immersiveengineering.common.util.network.MessageScrollwheelItem;
import blusunrize.immersiveengineering.common.wires.WireLink;

public class ClientEventHandler
{
	/** Names the profession and the level of an engineer in the trading window */
	@SubscribeEvent
	public void onGuiOpen(GuiOpenEvent event)
	{
		if(!(event.gui instanceof GuiMerchant))
			return;
		String title = ReflectionHelper.getPrivateValue(GuiMerchant.class, (GuiMerchant)event.gui, "field_147040_A");
		if(title==null||!title.startsWith(VillagerCareer.TITLE))
			return;
		String[] parts = title.substring(VillagerCareer.TITLE.length()).split("/");
		ReflectionHelper.setPrivateValue(GuiMerchant.class, (GuiMerchant)event.gui, I18n.format("entity.minecraft.villager.immersiveengineering."+parts[0])
				+" - "+I18n.format(Lib.GUI+"merchantLevel."+parts[1]), "field_147040_A");
	}
	@SubscribeEvent()
	public void textureStich(TextureStitchEvent.Pre event)
	{
		if(event.map.getTextureType()==0)
		{
			for(Map.Entry<Fluid, String> own : IEContent.ownFluids.entrySet())
				own.getKey().setIcons(event.map.registerIcon("immersiveengineering:fluid/"+own.getValue()+"_still"), event.map.registerIcon("immersiveengineering:fluid/"+own.getValue()+"_flow"));
			CanonModels.load(event.map);
			WireRenderer.icon = event.map.registerIcon("immersiveengineering:wire");
			WireRenderer.onTexturesLoaded();
			TileRenderArcFurnace.hotMetal_flow = event.map.registerIcon("immersiveengineering:fluid/hot_metal_flow");
			TileRenderArcFurnace.hotMetal_still = event.map.registerIcon("immersiveengineering:fluid/hot_metal_still");
		}
	}
	@SubscribeEvent()
	public void textureStich(TextureStitchEvent.Post event)
	{
		if(event.map.getTextureType()==0)
			for(ModelIEObj modelIE : ModelIEObj.existingStaticRenders)
			{
				WavefrontObject model = modelIE.rebindModel();
				rebindUVsToIcon(model, modelIE);
			}
	}

	void rebindUVsToIcon(WavefrontObject model, ModelIEObj modelIE)
	{
		for(GroupObject groupObject : model.groupObjects)
		{
			IIcon icon = modelIE.getBlockIcon(groupObject.name);
			if(icon==null)
				continue;
			float minU = icon.getInterpolatedU(0);
			float sizeU = icon.getInterpolatedU(16) - minU;
			float minV = icon.getInterpolatedV(0);
			float sizeV = icon.getInterpolatedV(16) - minV;
			float baseOffsetU = (16f/icon.getIconWidth())*.0005F;
			float baseOffsetV = (16f/icon.getIconHeight())*.0005F;
			for(Face face : groupObject.faces)
			{
				float averageU = 0F;
				float averageV = 0F;
				if(face.textureCoordinates!=null && face.textureCoordinates.length>0)
				{
					for(int i=0; i<face.textureCoordinates.length; ++i)
					{
						averageU += face.textureCoordinates[i].u;
						averageV += face.textureCoordinates[i].v;
					}
					averageU = averageU / face.textureCoordinates.length;
					averageV = averageV / face.textureCoordinates.length;
				}

				for (int i=0; i<face.vertices.length; ++i)
				{
					float offsetU, offsetV;
					TextureCoordinate textureCoordinate = face.textureCoordinates[i];
					offsetU = baseOffsetU;
					offsetV = baseOffsetV;
					if (face.textureCoordinates[i].u > averageU)
						offsetU = -offsetU;
					if (face.textureCoordinates[i].v > averageV)
						offsetV = -offsetV;

					face.textureCoordinates[i] = new TextureCoordinate(
							minU + sizeU * (textureCoordinate.u+offsetU),
							minV + sizeV * (textureCoordinate.v+offsetV)
							);
				}
			}
		}
	}

	/** The server doesn't send recipes: what can be recycled is found out here as well */
	@SubscribeEvent
	public void onServerJoined(FMLNetworkEvent.ClientConnectedToServerEvent event)
	{
		if(!event.isLocal&&Config.getBoolean("arcfurnace_recycle"))
			ClientUtils.mc().func_152344_a(ArcRecycling::updateRecipes);
	}

	@SubscribeEvent
	public void onItemTooltip(ItemTooltipEvent event)
	{
		if(ClientUtils.mc().currentScreen instanceof GuiArcFurnace)
			((GuiArcFurnace)ClientUtils.mc().currentScreen).addProgress(event.itemStack, event.toolTip);
		if(FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT
				&& ClientUtils.mc().currentScreen != null
				&& ClientUtils.mc().currentScreen instanceof GuiBlastFurnace
				&& BlastFurnaceRecipe.isValidBlastFuel(event.itemStack))
			event.toolTip.add(EnumChatFormatting.GRAY+StatCollector.translateToLocalFormatted("desc.ImmersiveEngineering.info.blastFuelTime", BlastFurnaceRecipe.getBlastFuelTime(event.itemStack)));
		ItemStack powerpack = AttachedItems.POWERPACK.get(event.itemStack);
		if(powerpack!=null)
		{
			event.toolTip.add("");
			event.toolTip.add(EnumChatFormatting.GRAY+powerpack.getDisplayName());
			event.toolTip.add(EnumChatFormatting.GRAY.toString()+IEContent.itemPowerpack.getEnergyStored(powerpack)+"/"+IEContent.itemPowerpack.getMaxEnergyStored(powerpack)+" RF");
		}
		ShaderRegistryEntry shader = ShaderRegistry.getStoredShader(event.itemStack);
		if(shader!=null)
			event.toolTip.add(EnumChatFormatting.DARK_GRAY+ItemShader.getTranslatedName(shader.getName()));
		if(BannerPattern.isAvailable())
			BannerPattern.translateTooltip(event.toolTip);
		ItemStack earmuffs = AttachedItems.EARMUFFS.get(event.itemStack);
		if(earmuffs!=null)
			event.toolTip.add(EnumChatFormatting.GRAY+earmuffs.getDisplayName());
		if(event.showAdvancedItemTooltips && Config.getBoolean("tagTooltips"))
			for(int id : OreDictionary.getOreIDs(event.itemStack))
				event.toolTip.add(EnumChatFormatting.GRAY+OreDictionary.getOreName(id));
	}

	@SubscribeEvent()
	public void lastWorldRender(RenderWorldLastEvent event)
	{
		ParticleRenderer.dispatch();
	}

	@SubscribeEvent()
	public void onRenderOverlayPre(RenderGameOverlayEvent.Pre event)
	{
		if(ZoomHandler.isZooming && event.type==RenderGameOverlayEvent.ElementType.CROSSHAIRS)
		{
			event.setCanceled(true);
			if(ZoomHandler.isZooming)
			{
				ClientUtils.bindTexture("immersiveengineering:textures/gui/scope.png");
				int width = event.resolution.getScaledWidth();
				int height = event.resolution.getScaledHeight();
				int resMin = Math.min(width,height);
				float offsetX = (width-resMin)/2f;
				float offsetY = (height-resMin)/2f;

				if(resMin==width)
				{
					ClientUtils.drawColouredRect(0,0, width,(int)offsetY+1, 0xff000000);
					ClientUtils.drawColouredRect(0,(int)offsetY+resMin, width,(int)offsetY+1, 0xff000000);
				}
				else
				{
					ClientUtils.drawColouredRect(0,0, (int)offsetX+1,height, 0xff000000);
					ClientUtils.drawColouredRect((int)offsetX+resMin,0, (int)offsetX+1,height, 0xff000000);
				}
				GL11.glEnable(GL11.GL_BLEND);
				OpenGlHelper.glBlendFunc(770, 771, 1, 0);

				GL11.glTranslatef(offsetX,offsetY,0);
				ClientUtils.drawTexturedRect(0,0,resMin,resMin, 0f,1f,0f,1f);

				ClientUtils.bindTexture("immersiveengineering:textures/gui/hudElements.png");
				ClientUtils.drawTexturedRect(218/256f*resMin,64/256f*resMin, 24/256f*resMin,128/256f*resMin, 64/256f,88/256f,96/256f,224/256f);
				ItemStack equipped = ClientUtils.mc().thePlayer.getCurrentEquippedItem();
				if(equipped!=null && equipped.getItem() instanceof IZoomTool)
				{
					IZoomTool tool = (IZoomTool)equipped.getItem();
					float[] steps = tool.getZoomSteps(equipped, ClientUtils.mc().thePlayer);
					if(steps!=null && steps.length>1)
					{
						int curStep = -1;
						float dist=0;

						float totalOffset = 0;
						float stepLength = 118/(float)steps.length;
						float stepOffset = (stepLength-7)/2f;
						GL11.glTranslatef(223/256f*resMin,64/256f*resMin, 0);
						GL11.glTranslatef(0,(5+stepOffset)/256*resMin,0);
						for(int i=0; i<steps.length; i++)
						{
							ClientUtils.drawTexturedRect(0,0, 8/256f*resMin,7/256f*resMin, 88/256f,96/256f,96/256f,103/256f);
							GL11.glTranslatef(0,stepLength/256*resMin,0);
							totalOffset += stepLength;

							if(curStep==-1 || Math.abs(steps[i]-ZoomHandler.fovZoom)<dist)
							{
								curStep = i;
								dist = Math.abs(steps[i]-ZoomHandler.fovZoom);
							}
						}
						GL11.glTranslatef(0,-totalOffset/256*resMin,0);

						if(curStep>=0 && curStep<steps.length)
						{
							GL11.glTranslatef(6/256f*resMin,curStep*stepLength/256*resMin,0);
							ClientUtils.drawTexturedRect(0,0, 8/256f*resMin,7/256f*resMin, 88/256f,98/256f,103/256f,110/256f);
							ClientUtils.font().drawString((1/steps[curStep])+"x", (int)(16/256f*resMin),0, 0xffffff);
							GL11.glTranslatef(-6/256f*resMin,-curStep*stepLength/256*resMin,0);
						}
						GL11.glTranslatef(0,-((5+stepOffset)/256*resMin),0);
						GL11.glTranslatef(-223/256f*resMin,-64/256f*resMin, 0);
					}
				}	

				GL11.glTranslatef(-offsetX,-offsetY,0);
			}
		}
	}

	@SubscribeEvent()
	public void onRenderOverlayPost(RenderGameOverlayEvent.Post event)
	{
		if(ClientUtils.mc().thePlayer!=null && event.type == RenderGameOverlayEvent.ElementType.TEXT)
		{
			MapOverlay.draw(ClientUtils.mc().objectMouseOver, event.resolution);
			EntityPlayer player = ClientUtils.mc().thePlayer;
			if(player.getCurrentEquippedItem()!=null)
			{
				ItemStack equipped = player.getCurrentEquippedItem();
				if(OreDictionary.itemMatches(new ItemStack(IEContent.itemTool,1,2), equipped, false) || OreDictionary.itemMatches(new ItemStack(IEContent.itemWireCoil,1,OreDictionary.WILDCARD_VALUE), equipped, false) )
				{
					WireLink link = WireLink.get(equipped);
					if(link!=null)
					{
						String s = StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.attachedTo", link.point.getX(), link.point.getY(), link.point.getZ());
						int colour = WireType.ELECTRUM.getColour(null);
						if(equipped.getItem() instanceof IWireCoil)
						{
							MovingObjectPosition target = ClientUtils.mc().objectMouseOver;
							double dx = player.posX-link.point.getX(), dy = player.posY-link.point.getY(), dz = player.posZ-link.point.getZ();
							if(target!=null && target.typeOfHit==MovingObjectType.BLOCK)
							{
								dx = target.blockX-link.point.getX();
								dy = target.blockY-link.point.getY();
								dz = target.blockZ-link.point.getZ();
							}
							int max = ((IWireCoil)equipped.getItem()).getWireType(equipped).getMaxLength();
							if(dx*dx+dy*dy+dz*dz>max*max)
								colour = 0xdd3333;
						}
						ClientUtils.font().drawString(s, event.resolution.getScaledWidth()/2 - ClientUtils.font().getStringWidth(s)/2, event.resolution.getScaledHeight()-GuiIngameForge.left_height-10, colour, true);
					}
				}
				else if(equipped.getItem() instanceof IBulletContainer)
					ItemOverlays.drawBullets(equipped, event.resolution);
				else if(equipped.getItem() instanceof ItemDieselTool)
					ItemOverlays.drawDieselTool(equipped, event.resolution);
				else if(equipped.getItem() instanceof ItemChemthrower)
					ItemOverlays.drawChemthrower(equipped, player, event.resolution);
				else if(equipped.getItem() instanceof ItemRailgun)
					ItemOverlays.drawRailgun(equipped, player, event.resolution);
				else if(equipped.getItem() instanceof ItemShield)
					ItemOverlays.drawShield(equipped, event.resolution);

				if(equipped.getItem()==IEContent.itemTool && equipped.getItemDamage()==2)
					VoltmeterOverlay.draw(player, ClientUtils.mc().objectMouseOver, event.resolution);
			}
			if(ClientUtils.mc().objectMouseOver!=null)
				BlockOverlays.drawText(player, ClientUtils.mc().objectMouseOver, event.resolution);
		}
	}

	@SubscribeEvent()
	public void onFOVUpdate(FOVUpdateEvent event)
	{
		//Concrete makes slow, but that shall not change the view
		if(event.entity.isPotionActive(IEPotions.concreteFeet))
			event.newfov = 1;
		if(!ZoomHandler.isZooming)
			return;
		if(IEKeybinds.getZoomSteps(ClientUtils.mc().thePlayer)!=null)
			event.newfov = ZoomHandler.fovZoom;
		else
			ZoomHandler.isZooming = false;
	}
	private float unzoomedSensitivity = -1;
	@SubscribeEvent
	public void onRenderTick(TickEvent.RenderTickEvent event)
	{
		GameSettings settings = ClientUtils.mc().gameSettings;
		if(event.phase==TickEvent.Phase.START)
		{
			ItemOverlays.setPartialTicks(event.renderTickTime);
			if(ZoomHandler.isZooming && IEKeybinds.getZoomSteps(ClientUtils.mc().thePlayer)!=null)
			{
				//The view turns with the third power of this, and has to be slower the closer everything looks
				unzoomedSensitivity = settings.mouseSensitivity;
				settings.mouseSensitivity = (float)((unzoomedSensitivity*.6+.2)*Math.cbrt(ZoomHandler.fovZoom)-.2)/.6f;
			}
		}
		else if(unzoomedSensitivity>=0)
		{
			settings.mouseSensitivity = unzoomedSensitivity;
			unzoomedSensitivity = -1;
		}
	}
	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event)
	{
		if(event.phase==TickEvent.Phase.END)
		{
			EntityPlayerSP player = ClientUtils.mc().thePlayer;
			IEKeybinds.update(ClientUtils.mc());
			if(player!=null)
				GliderFlight.onInput(player, player.movementInput.jump);
			NoisyToolSounds.tick(ClientUtils.mc());
			BlockOverlays.clearDrilledBlocks();
		}
		else
			EarmuffHandler.update(ClientUtils.mc());
	}
	@SubscribeEvent
	public void onRocketUsed(PlayerInteractEvent event)
	{
		if(event.world.isRemote && event.action==PlayerInteractEvent.Action.RIGHT_CLICK_AIR && event.entityPlayer==ClientUtils.mc().thePlayer)
			GliderFlight.useRocket(event.entityPlayer);
	}
	/** Those who are flashed see nothing but white, which goes away slowly */
	@SubscribeEvent
	public void onFogRender(EntityViewRenderEvent.RenderFogEvent event)
	{
		PotionEffect effect = event.entity.getActivePotionEffect(IEPotions.flashed);
		if(effect==null)
			return;
		int timeLeft = effect.getDuration();
		float saturation = Math.max(.25f, 1-timeLeft/(float)(80+40*effect.getAmplifier()));
		float end = -2.5f+15*saturation;
		if(timeLeft<20)
			end += event.farPlaneDistance/4*(1-timeLeft/20f);
		GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
		GL11.glFogf(GL11.GL_FOG_START, .25f*end);
		GL11.glFogf(GL11.GL_FOG_END, end);
	}
	@SubscribeEvent
	public void onFogColour(EntityViewRenderEvent.FogColors event)
	{
		if(event.entity.isPotionActive(IEPotions.flashed))
			event.red = event.green = event.blue = 1;
	}

	@SubscribeEvent(priority=EventPriority.LOWEST)
	public void onAttack(AttackEntityEvent event)
	{
		if(event.entityPlayer.worldObj.isRemote && event.target instanceof EntityLivingBase)
			NoisyToolSounds.attack(event.entityPlayer);
	}
	@SubscribeEvent
	public void onMouseEvent(MouseEvent event)
	{
		EntityPlayer player = ClientUtils.mc().thePlayer;
		if(event.dwheel==0 || player==null)
			return;
		if(ZoomHandler.isZooming)
		{
			float[] steps = IEKeybinds.getZoomSteps(player);
			if(steps!=null && steps.length>0)
			{
				int step = ZoomHandler.getCurrentZoomStep(steps)+(event.dwheel>0?-1: 1);
				if(step>=0 && step<steps.length)
					ZoomHandler.fovZoom = steps[step];
				event.setCanceled(true);
			}
		}
		else if(Config.getBoolean("chemthrower_scroll") && player.isSneaking() && player.getCurrentEquippedItem()!=null && player.getCurrentEquippedItem().getItem() instanceof IScrollwheel)
		{
			ImmersiveEngineering.packetHandler.sendToServer(new MessageScrollwheelItem(event.dwheel<0));
			event.setCanceled(true);
		}
		else if(player.isSneaking() && player.getCurrentEquippedItem()!=null && player.getCurrentEquippedItem().getItem() instanceof ItemRevolver)
		{
			ImmersiveEngineering.packetHandler.sendToServer(new MessageRevolverRotate(event.dwheel<0));
			event.setCanceled(true);
		}
	}

	@SubscribeEvent()
	public void renderAdditionalBlockBounds(DrawBlockHighlightEvent event)
	{
		if(event.subID==0 && event.target.typeOfHit==MovingObjectPosition.MovingObjectType.BLOCK)
		{	
			float f1 = 0.002F;
			double d0 = event.player.lastTickPosX + (event.player.posX - event.player.lastTickPosX) * (double)event.partialTicks;
			double d1 = event.player.lastTickPosY + (event.player.posY - event.player.lastTickPosY) * (double)event.partialTicks;
			double d2 = event.player.lastTickPosZ + (event.player.posZ - event.player.lastTickPosZ) * (double)event.partialTicks;
			if(event.player.worldObj.getBlock(event.target.blockX,event.target.blockY,event.target.blockZ) instanceof IEBlockInterfaces.ICustomBoundingboxes)
			{
				ChunkCoordinates cc = new ChunkCoordinates(event.target.blockX,event.target.blockY,event.target.blockZ);
				IEBlockInterfaces.ICustomBoundingboxes block = (IEBlockInterfaces.ICustomBoundingboxes) event.player.worldObj.getBlock(event.target.blockX,event.target.blockY,event.target.blockZ);
				ArrayList<AxisAlignedBB> set = block.addCustomSelectionBoxesToList(event.player.worldObj, cc.posX,cc.posY,cc.posZ);
				if(!set.isEmpty())
				{
					GL11.glEnable(GL11.GL_BLEND);
					OpenGlHelper.glBlendFunc(770, 771, 1, 0);
					GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.4F);
					GL11.glLineWidth(2.0F);
					GL11.glDisable(GL11.GL_TEXTURE_2D);
					GL11.glDepthMask(false);
					ArrayList<AxisAlignedBB> specialBoxes = new ArrayList<AxisAlignedBB>();
					AxisAlignedBB overrideBox = null; 
					for(AxisAlignedBB aabb : set)
						if(aabb!=null)
						{
							boolean b = block.addSpecifiedSubBox(event.player.worldObj, cc.posX,cc.posY,cc.posZ, event.player, aabb, event.target.hitVec, specialBoxes);
							if(b)
								overrideBox = specialBoxes.get(specialBoxes.size()-1);
						}

					if(overrideBox!=null)
						renderBoundingBox(overrideBox, cc.posX-d0,cc.posY-d1,cc.posZ-d2, f1);
					else
						for(AxisAlignedBB aabb : specialBoxes.isEmpty()?set:specialBoxes)
							if(aabb!=null)
								renderBoundingBox(aabb, cc.posX-d0,cc.posY-d1,cc.posZ-d2, f1);

					GL11.glDepthMask(true);
					GL11.glEnable(GL11.GL_TEXTURE_2D);
					GL11.glDisable(GL11.GL_BLEND);
					event.setCanceled(true);
				}
			}

			BlockOverlays.drawHints(event.player, event.target, event.target.blockX-d0, event.target.blockY-d1, event.target.blockZ-d2);

			BlockOverlays.drawDrilledBlocks(event.player, event.target, event.partialTicks);
		}
	}

	static void renderBoundingBox(AxisAlignedBB aabb, double offsetX, double offsetY, double offsetZ, float expand)
	{
		if(aabb instanceof AdvancedAABB && ((AdvancedAABB)aabb).drawOverride!=null && ((AdvancedAABB)aabb).drawOverride.length>0)
		{
			double midX = aabb.minX+(aabb.maxX-aabb.minX)/2;
			double midY = aabb.minY+(aabb.maxY-aabb.minY)/2;
			double midZ = aabb.minZ+(aabb.maxZ-aabb.minZ)/2;
			ClientUtils.tes().addTranslation((float)offsetX, (float)offsetY, (float)offsetZ);
			for(Vec3[] face : ((AdvancedAABB)aabb).drawOverride)
			{
				ClientUtils.tes().startDrawing(GL11.GL_LINE_LOOP);
				for(Vec3 v : face)
					ClientUtils.tes().addVertex(v.xCoord+(v.xCoord<midX?-expand:expand),v.yCoord+(v.yCoord<midY?-expand:expand),v.zCoord+(v.zCoord<midZ?-expand:expand));
				ClientUtils.tes().draw();
			}
			ClientUtils.tes().addTranslation((float)-offsetX, (float)-offsetY, (float)-offsetZ);
		}
		else
			RenderGlobal.drawOutlinedBoundingBox(aabb.getOffsetBoundingBox(offsetX, offsetY, offsetZ).expand((double)expand, (double)expand, (double)expand), -1);
	}

	@SubscribeEvent()
	public void onClientDeath(LivingDeathEvent event)
	{
	}
	@SubscribeEvent()
	public void onRenderLivingPre(RenderLivingEvent.Pre event)
	{
		ItemStack crate = getCrateOver(event.entity);
		if(crate!=null)
		{
			if(!ItemBlockCrate.HIDDEN_PLAYERS.contains(event.entity.getEntityId()))
				showUpperBody(event.renderer, false);
			else
			{
				event.setCanceled(true);
				renderHidingCrate(crate, event);
				return;
			}
		}
		if(event.entity.getEntityData().hasKey("headshot"))
		{
			ModelBase model = event.renderer.mainModel;
			if(model instanceof ModelBiped)
				((ModelBiped)model).bipedHead.showModel=false;
			else if(model instanceof ModelVillager)
				((ModelVillager)model).villagerHead.showModel=false;
		}
		//		if(OreDictionary.itemMatches(new ItemStack(IEContent.itemRailgun),event.entity.getEquipmentInSlot(0),true))
		//		{
		//			ModelBase model = event.renderer.mainModel;
		//			if(model instanceof ModelBiped)
		//				((ModelBiped)model).bipedLeftArm.rotateAngleX=.9f;
		//		}
	}
	@SubscribeEvent()
	public void onRenderLivingPost(RenderLivingEvent.Post event)
	{
		if(getCrateOver(event.entity)!=null)
			showUpperBody(event.renderer, true);
		if(event.entity.getEntityData().hasKey("headshot"))
		{
			ModelBase model = event.renderer.mainModel;
			if(model instanceof ModelBiped)
				((ModelBiped)model).bipedHead.showModel=true;
			else if(model instanceof ModelVillager)
				((ModelVillager)model).villagerHead.showModel=true;
		}
	}
	/** @return the crate that someone crouches under */
	private static ItemStack getCrateOver(EntityLivingBase entity)
	{
		ItemStack chest = entity instanceof EntityPlayer && entity.isSneaking()?((EntityPlayer)entity).getCurrentArmor(2): null;
		return chest!=null && chest.getItem() instanceof ItemBlockCrate?chest: null;
	}
	private static void showUpperBody(RendererLivingEntity renderer, boolean show)
	{
		if(!(renderer.mainModel instanceof ModelBiped))
			return;
		ModelBiped model = (ModelBiped)renderer.mainModel;
		model.bipedHead.showModel = show;
		model.bipedHeadwear.showModel = show;
		model.bipedLeftArm.showModel = show;
		model.bipedRightArm.showModel = show;
	}
	/** Shows a crate that stands on the ground, as if it had been placed there */
	private static void renderHidingCrate(ItemStack crate, RenderLivingEvent.Pre event)
	{
		double x = event.entity.posX, z = event.entity.posZ;
		GL11.glPushMatrix();
		GL11.glTranslated(event.x+Math.floor(x)-x+.5, event.y-event.entity.yOffset+.5, event.z+Math.floor(z)-z+.5);
		renderCrate(crate);
		GL11.glPopMatrix();
	}
	private static void renderCrate(ItemStack crate)
	{
		GL11.glColor4f(1, 1, 1, 1);
		ClientUtils.bindTexture(TextureMap.locationBlocksTexture.toString());
		RenderBlocks.getInstance().renderBlockAsItem(Block.getBlockFromItem(crate.getItem()), crate.getItemDamage(), 1);
	}
	/** The crate over someone who isn't hidden yet */
	@SubscribeEvent
	public void onRenderPlayerSpecials(RenderPlayerEvent.Specials.Pre event)
	{
		if(!event.entityPlayer.isInvisible())
			WornItemRenderer.render(event.entityPlayer, event.renderer.modelBipedMain, event.partialRenderTick);
		ItemStack crate = getCrateOver(event.entityPlayer);
		if(crate==null)
			return;
		GL11.glPushMatrix();
		GL11.glRotatef(180, 1, 0, 0);
		GL11.glTranslatef(0, -.2f, -.125f);
		renderCrate(crate);
		GL11.glPopMatrix();
	}
}
