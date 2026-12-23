package blusunrize.immersiveengineering.client.render;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.lwjgl.opengl.GL11;

import blusunrize.immersiveengineering.api.shader.IShaderItem;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.tool.ZoomHandler;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.gui.ContainerRevolver;
import blusunrize.immersiveengineering.common.items.ItemRevolver;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;

/** The revolver, with the parts of its upgrades, and folded open to be loaded */
public class RevolverRenderer extends ToolRenderer
{
	private static final String TEXTURE = "immersiveengineering:item/revolvers/revolver";
	/** How far the revolver is folded open, in degrees */
	private static final float OPEN = 50;
	/** Degrees in a second */
	private static final float OPENING = 151.26f, SPIN = 900;
	/** How many ticks such a revolver takes until its owner can hit with full force again */
	private static final float SWING = 10;

	/** The looks of special revolvers */
	private static final Map<String, String> SPECIAL = new HashMap<String, String>();
	static
	{
		for(String tag : new String[]{"bee", "dev", "earthshaker", "einhorn", "fenrir", "infinity", "nerf", "noname", "oathkeeper", "oblivion",
				"patreonblu", "patreonhazard", "rose", "sns", "superchief", "tesla", "warlord"})
			SPECIAL.put(tag, TEXTURE+"_"+tag);
	}

	/** To find out when the player started to hold what they hold now, or hit with it last */
	private int slot = -1;
	private float swungAt;

	public RevolverRenderer()
	{
		super("revolver");
	}

	public static Collection<String> getTextures()
	{
		return SPECIAL.values();
	}
	private static String getTexture(String tag)
	{
		String texture = SPECIAL.get(tag.toLowerCase(Locale.US));
		return texture==null?TEXTURE: texture;
	}

	/** @return how many seconds ago the player started to load the revolver, or -1 */
	private static float getReload(ItemStack stack, Place place, EntityLivingBase holder)
	{
		if(!place.isHeld()||holder==null)
			return -1;
		float left = ItemRevolver.getReloadTimer(stack, holder.worldObj, ClientUtils.timer().renderPartialTicks);
		return left > 0?3-left/20: -1;
	}
	private static boolean isBeingLoaded(Place place, EntityLivingBase holder)
	{
		return place.isHeld()&&holder instanceof EntityPlayer&&((EntityPlayer)holder).openContainer instanceof ContainerRevolver;
	}

	@Override
	protected void pose(ItemStack stack, Place place, EntityLivingBase holder)
	{
		if(place==Place.FIRST_PERSON && ZoomHandler.isZooming)
		{
			GL11.glScalef(0, 0, 0);
			return;
		}
		if(place.isHeld() && holder instanceof EntityPlayerSP && ((ItemRevolver)stack.getItem()).getUpgrades(stack).getBoolean("fancyAnimation"))
		{
			float swing = getSwing((EntityPlayerSP)holder);
			if(swing < 1)
			{
				GL11.glTranslatef(0, 1.5f-swing, 0);
				GL11.glRotatef(-360*swing, 0, 0, 1);
			}
		}
		float time = getReload(stack, place, holder);
		if(time > .35f && time < 1.95f)
		{
			//The times fit to the sound
			float angle = OPEN;
			if(time < .5f)
			{
				GL11.glTranslatef((.35f-time)*2, 0, 0);
				angle = OPENING*(time-.35f);
			}
			else if(time < .6f)
				GL11.glTranslatef((time-.5f)*6, .5f-time, 0);
			else if(time < 1.7f)
				GL11.glTranslatef(0, -.6f, 0);
			else if(time < 1.8f)
				GL11.glTranslatef((1.8f-time)*6, time-1.8f, 0);
			else
			{
				GL11.glTranslatef((time-1.95f)*2, 0, 0);
				angle = OPENING*(1.95f-time);
			}
			GL11.glRotatef(angle, 0, 0, 1);
		}
		else if(time < 0 && isBeingLoaded(place, holder))
		{
			GL11.glTranslatef(-.4f, .4f, 0);
			GL11.glRotatef(OPEN, 0, 0, 1);
		}
	}
	/** There is no such thing in this version of the game: how far the player has recovered from hitting or taking something else into the hand */
	private float getSwing(EntityPlayerSP player)
	{
		float now = player.ticksExisted+ClientUtils.timer().renderPartialTicks;
		if(slot!=player.inventory.currentItem || player.isSwingInProgress&&player.swingProgressInt<=0 || now < swungAt)
		{
			slot = player.inventory.currentItem;
			swungAt = now;
		}
		return (now-swungAt)/SWING;
	}

	@Override
	protected void render(ItemStack stack, Place place, EntityLivingBase holder)
	{
		NBTTagCompound upgrades = ((ItemRevolver)stack.getItem()).getUpgrades(stack);
		Set<String> parts = new HashSet<String>(Arrays.asList(((ItemRevolver)stack.getItem()).getRenderAdditions(stack)));
		if(upgrades.getInteger("bullets") > 0 && !parts.contains("dev_mag"))
			parts.add("player_mag");
		if(upgrades.getFloat("melee") > 0 && !parts.contains("dev_bayonet"))
		{
			parts.add("bayonet_attachment");
			parts.add("player_bayonet");
		}
		if(upgrades.getBoolean("scope"))
			parts.add("dev_scope");
		boolean snub = upgrades.getBoolean("barrel_snub");
		if(snub)
			parts.add("barrel_snub");
		else
		{
			parts.add("barrel");
			parts.add("cosmetic_compensator");
		}

		float time = getReload(stack, place, holder);
		GL11.glPushMatrix();
		GL11.glTranslatef(-.625f, .25f, 0);
		if(time < 0?isBeingLoaded(place, holder): time >= .35f && time <= 1.95f)
			GL11.glRotatef(-(time < 0||time >= .5f&&time < 1.8f?OPEN: OPENING*(time < .5f?time-.35f: 1.95f-time)), 0, 0, 1);
		draw(stack, place, "frame");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(0, .6875f, 0);
		if(time > 2.5f && time < 2.9f)
			GL11.glRotatef(-SPIN*(time-2.5f), 1, 0, 0);
		draw(stack, place, "cylinder");
		GL11.glPopMatrix();

		if(parts.remove("dev_scope"))
		{
			GL11.glPushMatrix();
			if(snub)
				GL11.glTranslatef(1.375f, 0, 0);
			draw(stack, place, "dev_scope");
			GL11.glPopMatrix();
		}
		if(upgrades.getBoolean("electro"))
		{
			GL11.glPushMatrix();
			if(snub)
				GL11.glTranslatef(1.4375f, -.1875f, .125f);
			draw(stack, place, "player_electro_0", "player_electro_1");
			GL11.glPopMatrix();
		}
		draw(stack, place, parts.toArray(new String[parts.size()]));
	}

	private void draw(ItemStack stack, Place place, String... parts)
	{
		ItemRevolver revolver = (ItemRevolver)stack.getItem();
		ItemStack shader = revolver.getShaderItem(stack);
		ShaderCase shaderCase = shader!=null&&shader.getItem() instanceof IShaderItem?((IShaderItem)shader.getItem()).getShaderCase(shader, stack, "revolver"): null;
		String texture = getTexture(revolver.getRevolverDisplayTag(stack));
		if(shaderCase==null)
		{
			String[] textured = new String[parts.length];
			for(int i=0; i<parts.length; i++)
				textured[i] = parts[i]+"="+texture;
			MachineRenderer.draw(model, textured);
			return;
		}
		for(String part : parts)
			for(int pass=0; pass<shaderCase.getPasses(shader, stack, part); pass++)
			{
				IIcon icon = shaderCase.getReplacementIcon(shader, stack, part, pass);
				int[] colour = shaderCase.getRGBAColourModifier(shader, stack, part, pass);
				if(colour==null||colour.length < 4)
					colour = new int[]{255, 255, 255, 255};
				shaderCase.modifyRender(shader, stack, part, pass, true, place==Place.GUI);
				GL11.glColor4f(colour[0]/255f, colour[1]/255f, colour[2]/255f, colour[3]/255f);
				MachineRenderer.draw(model, part+"="+(icon==null?texture: icon.getIconName()));
				shaderCase.modifyRender(shader, stack, part, pass, false, place==Place.GUI);
			}
	}
}
