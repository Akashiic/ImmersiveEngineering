package blusunrize.immersiveengineering.client;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import blusunrize.immersiveengineering.api.tool.INoisyTool;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.renderer.DestroyBlockProgress;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** The motor of a tool that somebody holds, and the noise of what it works on */
public class NoisyToolSounds
{
	/** In ticks */
	private static final int ATTACK_DURATION = 5, FADE_DURATION = 19;

	private enum State
	{
		OFF, IDLE, BUSY, FADING, ATTACK, TRANSITION
	}

	private static final Map<EntityLivingBase, NoisyToolSounds> all = new HashMap<EntityLivingBase, NoisyToolSounds>();

	private final EntityLivingBase holder;
	private final INoisyTool tool;
	private final int slot;
	private ItemStack stack;
	private State state = State.OFF;
	private ChunkCoordinates target = null;
	/** When a sound of a certain length ends */
	private long end = 0;

	private NoisyToolSounds(EntityLivingBase holder, ItemStack stack)
	{
		this.holder = holder;
		this.stack = stack;
		this.tool = (INoisyTool)stack.getItem();
		this.slot = getSlot(holder);
	}
	private static int getSlot(EntityLivingBase holder)
	{
		return holder instanceof EntityPlayer?((EntityPlayer)holder).inventory.currentItem: -1;
	}

	/** Has to be called every tick */
	static void tick(Minecraft mc)
	{
		if(mc.theWorld==null)
		{
			all.clear();
			return;
		}
		if(mc.isGamePaused())
			return;
		Set<EntityLivingBase> present = new HashSet<EntityLivingBase>();
		for(Object entity : mc.theWorld.loadedEntityList)
			if(entity instanceof EntityLivingBase)
			{
				NoisyToolSounds sounds = get((EntityLivingBase)entity);
				if(sounds==null)
					continue;
				present.add(sounds.holder);
				sounds.setTarget(getTarget(mc, sounds.holder));
				sounds.switchMotor(true, false, true);
			}
		for(Iterator<NoisyToolSounds> iterator = all.values().iterator(); iterator.hasNext(); )
		{
			NoisyToolSounds sounds = iterator.next();
			if(!present.contains(sounds.holder))
			{
				sounds.switchMotor(false, false, true);
				iterator.remove();
			}
		}
	}
	/** @return what is there for the held tool, or null if it makes no noise */
	private static NoisyToolSounds get(EntityLivingBase holder)
	{
		ItemStack held = holder.isEntityAlive()?holder.getHeldItem(): null;
		NoisyToolSounds sounds = all.get(holder);
		if(sounds!=null&&!sounds.accept(held))
		{
			sounds.switchMotor(false, false, true);
			all.remove(holder);
			sounds = null;
		}
		if(sounds==null&&INoisyTool.isAbleNoisyTool(held))
			all.put(holder, sounds = new NoisyToolSounds(holder, held));
		return sounds;
	}
	private boolean accept(ItemStack held)
	{
		if(held==null||slot!=getSlot(holder)||held!=stack&&(!INoisyTool.isAbleNoisyTool(stack)||!tool.noisySameStack(stack, held))||!INoisyTool.isAbleNoisyTool(held))
			return false;
		stack = held;
		return true;
	}
	/** @return the block that somebody digs */
	private static ChunkCoordinates getTarget(Minecraft mc, EntityLivingBase holder)
	{
		if(holder!=mc.thePlayer)
		{
			DestroyBlockProgress progress = (DestroyBlockProgress)mc.renderGlobal.damagedBlocks.get(holder.getEntityId());
			return progress==null?null: new ChunkCoordinates(progress.getPartialBlockX(), progress.getPartialBlockY(), progress.getPartialBlockZ());
		}
		MovingObjectPosition target = mc.objectMouseOver;
		if(!mc.playerController.isHittingBlock||target==null||target.typeOfHit!=MovingObjectPosition.MovingObjectType.BLOCK)
			return null;
		return new ChunkCoordinates(target.blockX, target.blockY, target.blockZ);
	}

	/** To be called when somebody hits something */
	public static void attack(EntityLivingBase holder)
	{
		NoisyToolSounds sounds = get(holder);
		if(sounds!=null)
			sounds.switchMotor(true, true, true);
	}

	private void setTarget(ChunkCoordinates newTarget)
	{
		if(newTarget!=null&&holder.worldObj.isAirBlock(newTarget.posX, newTarget.posY, newTarget.posZ))
			newTarget = null;
		if(Objects.equals(target, newTarget))
			return;
		target = newTarget;
		if(target!=null)
		{
			switchMotor(true, false, false);
			play(new HarvestSound(tool.getHarvestSound(stack), target));
		}
	}
	/** @param waits for the sound of an attack to end */
	private void switchMotor(boolean on, boolean attack, boolean waits)
	{
		State next = !on?State.OFF: attack?State.ATTACK: target!=null?State.BUSY: state==State.BUSY||state==State.FADING?State.FADING: State.IDLE;
		if((state==next||waits&&state==State.ATTACK&&next!=State.OFF)&&next!=State.ATTACK)
			return;
		state = next;
		switch(next)
		{
			case IDLE:
				play(new MotorSound(tool.getIdleSound(stack), next, 0));
				break;
			case BUSY:
				play(new MotorSound(tool.getBusySound(stack), next, 0));
				break;
			case FADING:
				play(new MotorSound(tool.getFadingSound(stack), next, FADE_DURATION));
				break;
			case ATTACK:
				target = null;
				play(new MotorSound(tool.getAttackSound(stack), next, ATTACK_DURATION));
				break;
			default:
				target = null;
				break;
		}
	}
	private static void play(MovingSound sound)
	{
		Minecraft.getMinecraft().getSoundHandler().playSound(sound);
	}

	private class MotorSound extends MovingSound
	{
		private final World world = holder.worldObj;
		private final State soundOf;
		private final long lastTick;

		/** @param duration 0 to go on until the motor does something else */
		MotorSound(String name, State soundOf, int duration)
		{
			super(new ResourceLocation(name));
			this.soundOf = soundOf;
			this.repeat = duration==0;
			this.lastTick = duration==0?0: world.getTotalWorldTime()+duration;
			if(duration > 0)
				end = lastTick;
			move();
		}
		private void move()
		{
			xPosF = (float)holder.posX;
			//The feet of the own player are not at its position
			yPosF = (float)holder.boundingBox.minY+.5f;
			zPosF = (float)holder.posZ;
		}
		@Override
		public void update()
		{
			if(state!=soundOf||world!=Minecraft.getMinecraft().theWorld||!repeat&&lastTick!=end)
				donePlaying = true;
			else
			{
				move();
				if(!repeat&&world.getTotalWorldTime() > lastTick)
					state = State.TRANSITION;
			}
		}
	}

	private class HarvestSound extends MovingSound
	{
		private final World world = holder.worldObj;
		private final ChunkCoordinates soundOf;

		HarvestSound(String name, ChunkCoordinates soundOf)
		{
			super(new ResourceLocation(name));
			this.soundOf = soundOf;
			this.repeat = true;
			this.xPosF = soundOf.posX+.5f;
			this.yPosF = soundOf.posY+.5f;
			this.zPosF = soundOf.posZ+.5f;
		}
		@Override
		public void update()
		{
			if(!soundOf.equals(target)||world!=Minecraft.getMinecraft().theWorld)
				donePlaying = true;
		}
	}
}
