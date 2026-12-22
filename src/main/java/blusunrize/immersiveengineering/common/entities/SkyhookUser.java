package blusunrize.immersiveengineering.common.entities;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;

/** What a player does with a skyhook */
public class SkyhookUser
{
	private static final int COOLDOWN = 10;
	private static final Map<EntityPlayer, SkyhookUser> USERS = new WeakHashMap<EntityPlayer, SkyhookUser>();

	private EntitySkylineHook hook;
	/** Whether the hook still looks for a wire while the player holds it */
	private boolean connecting = false;
	private Vec3 lastEyes;
	private long usableAgain = Long.MIN_VALUE;

	public static SkyhookUser get(EntityPlayer player)
	{
		synchronized(USERS)
		{
			SkyhookUser user = USERS.get(player);
			if(user==null)
				USERS.put(player, user = new SkyhookUser());
			return user;
		}
	}

	public boolean isOnCooldown(long time)
	{
		return time<usableAgain && usableAgain-time<=COOLDOWN;
	}
	/** @return whether the player was riding */
	public boolean dismount()
	{
		if(hook==null)
			return false;
		hook.setDead();
		hook = null;
		return true;
	}
	public void startHolding(EntityPlayer player)
	{
		connecting = true;
		lastEyes = WireUtils.getEyes(player);
	}
	public void release()
	{
		connecting = false;
	}
	/** @return a wire that the player moved through since the last time, or null */
	public Connection findWire(EntityPlayer player)
	{
		if(!connecting || hook!=null)
			return null;
		Vec3 eyes = WireUtils.getEyes(player), before = lastEyes;
		lastEyes = eyes;
		return before==null || before.squareDistanceTo(eyes)>100?null: WireUtils.raytraceWires(player.worldObj, before, eyes, null);
	}
	public void startRiding(EntitySkylineHook hook)
	{
		this.hook = hook;
		connecting = false;
	}
	void onDismounted(EntitySkylineHook left, long time)
	{
		if(hook==left)
			hook = null;
		connecting = false;
		usableAgain = time+COOLDOWN;
	}
}
