package blusunrize.immersiveengineering.common.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.wires.CatenaryData;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.entities.EntitySkylineHook;
import blusunrize.immersiveengineering.common.entities.SkyhookUser;

public class SkylineHelper
{
	private static final double LN_0_98 = Math.log(.98);
	/** How much of a fall onto a wire hurts */
	private static final float FALL_DAMAGE = .4f;

	public static void spawnHook(EntityPlayer player, Connection connection, boolean limitSpeed, float slopeModifier)
	{
		World world = player.worldObj;
		ConnectionPoint start = connection.getEndA();
		CatenaryData catenary = connection.getCatenaryData();
		Vec3 line = connection.getPoint(0, start).addVector(start.getX(), start.getY(), start.getZ());
		Vec3 across = WireUtils.vec(catenary.delta.xCoord, catenary.delta.yCoord, catenary.delta.zCoord);
		double linePos = MathHelper.clamp_double(WireUtils.getCoeffForMinDistance(WireUtils.getEyes(player), line, across), 0, 1);
		double slope = connection.getSlope(linePos, start);
		Vec3 along = (catenary.isVertical?WireUtils.vec(0, Math.signum(catenary.delta.yCoord), 0):
				WireUtils.vec(catenary.delta.xCoord, slope*catenary.horLength, catenary.delta.zCoord)).normalize();
		double speed = player.motionX*along.xCoord+player.motionY*along.yCoord+player.motionZ*along.zCoord;
		double horizontal = catenary.isVertical?speed: speed/(Math.sqrt(1+slope*slope)*slopeModifier);
		EntitySkylineHook hook = new EntitySkylineHook(world, connection, start, linePos, horizontal, limitSpeed, slopeModifier);
		if(!hook.isValidPosition(hook.posX, hook.posY, hook.posZ, player))
			return;
		double lostSpeed = player.motionY-Math.sqrt(Math.max(0, speed*speed-horizontal*horizontal));
		if(lostSpeed<0)
		{
			float damage = MathHelper.ceiling_float_int((getFallDistance(lostSpeed)-3)*FALL_DAMAGE);
			if(damage>0)
				player.attackEntityFrom(DamageSource.fall, damage);
		}
		player.fallDistance = 0;
		world.spawnEntityInWorld(hook);
		player.mountEntity(hook);
		SkyhookUser.get(player).startRiding(hook);
	}
	/** @return how deep something fell that has this speed, which is negative */
	public static float getFallDistance(double speed)
	{
		double ticks = Math.log(Math.max(speed, -3.9)/3.92+1)/LN_0_98;
		return -(float)(196-3.92*ticks-194.04*Math.pow(.98, ticks-.5));
	}
}
