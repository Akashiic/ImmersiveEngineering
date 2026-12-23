package blusunrize.immersiveengineering.common.util;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.ConveyorUtils;
import blusunrize.immersiveengineering.common.items.ItemGlider;
import blusunrize.immersiveengineering.common.util.network.MessageGlide;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Lets players glide like with the elytra of later versions, which this one doesn't have. As with all movement of players,
 * their client decides where they go, and the server only looks after the rest.
 */
public class GliderFlight
{
	/** A free bit of the shared flags. The next one, which later versions have for this, is what Et Futurum Requiem uses for its elytra. */
	private static final int FLAG = 1<<6;
	private static final int FLAGS = 0;
	private static final DamageSource WALL = new DamageSource("flyIntoWall").setDamageBypassesArmor();

	private static class State
	{
		int ticks = 0;
		int rocket = 0;
		boolean wasJumping = false;
		boolean wasOnGround = true;
		double lastX, lastZ, lastY;
		double lastSpeed = 0;
	}
	//The player of the client and the one of the server are equal, so they can't share a map
	private static final Map<EntityPlayer, State> CLIENT = new WeakHashMap<EntityPlayer, State>();
	private static final Map<EntityPlayer, State> SERVER = new WeakHashMap<EntityPlayer, State>();

	private static State of(EntityPlayer player)
	{
		return (player.worldObj.isRemote?CLIENT: SERVER).computeIfAbsent(player, p -> new State());
	}

	public static boolean isGliding(EntityPlayer player)
	{
		return (player.getDataWatcher().getWatchableObjectByte(FLAGS)&FLAG)!=0;
	}
	private static void setGliding(EntityPlayer player, boolean gliding)
	{
		int flags = player.getDataWatcher().getWatchableObjectByte(FLAGS);
		player.getDataWatcher().updateObject(FLAGS, (byte)(gliding?flags|FLAG: flags&~FLAG));
	}
	/** @return for how many ticks someone has been in the air */
	public static int getTicks(EntityPlayer player)
	{
		return of(player).ticks;
	}
	private static boolean canGlide(EntityPlayer player)
	{
		return !player.onGround&&player.ridingEntity==null&&!player.capabilities.isFlying&&player.isEntityAlive()&&ItemGlider.isUsable(player.getCurrentArmor(2));
	}

	/** Is called when a player jumps in the air */
	public static void start(EntityPlayer player)
	{
		if(!isGliding(player)&&canGlide(player)&&!player.isInWater())
			setGliding(player, true);
	}
	/** Pulls a flying player forward */
	public static void useRocket(EntityPlayer player)
	{
		ItemStack rocket = player.getCurrentEquippedItem();
		if(!isGliding(player)||rocket==null||rocket.getItem()!=Items.fireworks)
			return;
		if(player.worldObj.isRemote)
		{
			int flight = rocket.hasTagCompound()?rocket.getTagCompound().getCompoundTag("Fireworks").getByte("Flight"): 0;
			of(player).rocket = 10*(1+flight)+player.getRNG().nextInt(6)+player.getRNG().nextInt(7);
			ImmersiveEngineering.packetHandler.sendToServer(new MessageGlide(true));
			return;
		}
		player.worldObj.spawnEntityInWorld(new EntityFireworkRocket(player.worldObj, player.posX, player.posY, player.posZ, rocket));
		if(!player.capabilities.isCreativeMode&&--rocket.stackSize <= 0)
			player.destroyCurrentEquippedItem();
	}

	public static void onTickStart(EntityPlayer player)
	{
		of(player).wasOnGround = player.onGround;
	}
	public static void onTickEnd(EntityPlayer player)
	{
		State state = of(player);
		if(!isGliding(player))
			state.ticks = state.rocket = 0;
		else if(player.worldObj.isRemote)
			state.ticks++;
		else
			updateOnServer(player, state);
		state.lastX = player.posX;
		state.lastY = player.posY;
		state.lastZ = player.posZ;
	}
	/** @param jumping whether the own player holds the key to jump */
	public static void onInput(EntityPlayer player, boolean jumping)
	{
		State state = of(player);
		if(jumping&&!state.wasJumping&&!state.wasOnGround&&!isGliding(player)&&canGlide(player)&&!player.isInWater()&&!player.isOnLadder())
		{
			setGliding(player, true);
			ImmersiveEngineering.packetHandler.sendToServer(new MessageGlide(false));
		}
		else if(isGliding(player)&&!canGlide(player))
			setGliding(player, false);
		state.wasJumping = jumping;
	}
	private static void updateOnServer(EntityPlayer player, State state)
	{
		if(!canGlide(player))
		{
			setGliding(player, false);
			state.ticks = 0;
			return;
		}
		ConveyorUtils.resetFloating(player);
		state.ticks++;
		double x = player.posX-state.lastX, y = player.posY-state.lastY, z = player.posZ-state.lastZ;
		double speed = Math.sqrt(x*x+z*z);
		if(y > -.5&&player.fallDistance > 1)
			player.fallDistance = 1;
		float damage = (float)((state.lastSpeed-speed)*10-3);
		if(state.ticks > 1&&damage > 0&&!player.worldObj.getCollidingBoundingBoxes(player, player.boundingBox.expand(.1, 0, .1)).isEmpty())
		{
			player.playSound(damage > 4?"game.player.hurt.fall.big": "game.player.hurt.fall.small", 1, 1);
			player.attackEntityFrom(WALL, damage);
		}
		state.lastSpeed = speed;
		ItemGlider.onFlightTick(player.getCurrentArmor(2), player, state.ticks, Math.sqrt(speed*speed+y*y));
	}

	/** @return whether the player was moved by their glider, and nothing else shall do it */
	public static boolean move(EntityPlayer player)
	{
		if(!isGliding(player)||!player.worldObj.isRemote||player.isInWater()||player.handleLavaMovement()||player.capabilities.isFlying)
			return false;
		State state = of(player);
		Vec3 look = player.getLookVec();
		if(state.rocket > 0)
		{
			state.rocket--;
			player.motionX += look.xCoord*.1+(look.xCoord*1.5-player.motionX)*.5;
			player.motionY += look.yCoord*.1+(look.yCoord*1.5-player.motionY)*.5;
			player.motionZ += look.zCoord*.1+(look.zCoord*1.5-player.motionZ)*.5;
		}
		float pitch = player.rotationPitch*(float)Math.PI/180;
		double horizontalLook = Math.sqrt(look.xCoord*look.xCoord+look.zCoord*look.zCoord);
		double speed = Math.sqrt(player.motionX*player.motionX+player.motionZ*player.motionZ);
		double lift = MathHelper.cos(pitch)*MathHelper.cos(pitch);
		player.motionY += .08*(-1+lift*.75);
		if(horizontalLook > 0)
		{
			double forwardX = look.xCoord/horizontalLook, forwardZ = look.zCoord/horizontalLook;
			if(player.motionY < 0)
			{
				double gain = player.motionY*-.1*lift;
				player.motionX += forwardX*gain;
				player.motionY += gain;
				player.motionZ += forwardZ*gain;
			}
			if(pitch < 0)
			{
				double climb = speed*-MathHelper.sin(pitch)*.04;
				player.motionX -= forwardX*climb;
				player.motionY += climb*3.2;
				player.motionZ -= forwardZ*climb;
			}
			player.motionX += (forwardX*speed-player.motionX)*.1;
			player.motionZ += (forwardZ*speed-player.motionZ)*.1;
		}
		player.motionX *= .99;
		player.motionY *= .98;
		player.motionZ *= .99;
		player.moveEntity(player.motionX, player.motionY, player.motionZ);
		return true;
	}
}
