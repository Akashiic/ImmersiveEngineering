package blusunrize.immersiveengineering.common.entities;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.ItemCooldowns;

/** What a player does with a skyhook */
public class SkyhookUser
{
	private static final int COOLDOWN = 10;
	//The player of the client and the one of the server are equal, so they can't share a map
	private static final Map<EntityPlayer, SkyhookUser> CLIENT = new WeakHashMap<EntityPlayer, SkyhookUser>();
	private static final Map<EntityPlayer, SkyhookUser> SERVER = new WeakHashMap<EntityPlayer, SkyhookUser>();

	private EntitySkylineHook hook;
	/** Whether the hook still looks for a wire while the player holds it */
	private boolean connecting = false;
	private Vec3 lastEyes;

	public static SkyhookUser get(EntityPlayer player)
	{
		return (player.worldObj.isRemote?CLIENT: SERVER).computeIfAbsent(player, p -> new SkyhookUser());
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
	void onDismounted(EntitySkylineHook left, EntityPlayer player)
	{
		if(hook==left)
			hook = null;
		connecting = false;
		ItemCooldowns.add(player, IEContent.itemSkyhook, COOLDOWN);
	}
}
