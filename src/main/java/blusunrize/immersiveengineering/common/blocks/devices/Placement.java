package blusunrize.immersiveengineering.common.blocks.devices;

import static blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped.clockwise;
import static blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped.getLookedAtSide;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityPostTransformer;

/** How a device faces when it is placed, and how a hammer turns it */
public enum Placement
{
	/** Facing the block it was put on */
	ATTACHED,
	/** Facing away from it */
	SIDE,
	/** Facing away from a wall, or facing the player */
	WALL_OR_TO_PLAYER,
	/** Facing the side that the player looks to */
	LOOKED_AT,
	/** Facing the player */
	TO_PLAYER,
	/** Attached to a wall or facing the side that the player looks to */
	WALL_OR_LOOKED_AT,
	/** Attached to a wall or facing the nearest edge of the block below or above */
	QUADRANT,
	/** Any side that the player looks to; the opposite if they sneak */
	LOOKED_AT_3D,
	LOOKED_AT_3D_NOT_DOWN,
	/** The side of the player, but never down; the opposite if they sneak */
	TO_PLAYER_3D_NOT_DOWN,
	/** The side of the player, from any direction */
	TO_PLAYER_3D,
	/** Up or down, by the half of the block that was clicked */
	VERTICAL,
	NORTH,
	DOWN,
	/** Attached to a post beside it */
	POST;

	/** @return the side, or -1 if it can not be placed there */
	public int getFacing(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, EntityLivingBase placer)
	{
		switch(this)
		{
			case ATTACHED:
				return side^1;
			case SIDE:
				return side;
			case WALL_OR_TO_PLAYER:
				return side>=2?side: getLookedAtSide(placer)^1;
			case LOOKED_AT:
				return getLookedAtSide(placer);
			case TO_PLAYER:
				return getLookedAtSide(placer)^1;
			case WALL_OR_LOOKED_AT:
				return side>=2?side^1: getLookedAtSide(placer);
			case QUADRANT:
				return side>=2?side^1: getQuadrant(hitX, hitZ);
			case LOOKED_AT_3D:
				return getLookedAtSide3D(placer)^(placer.isSneaking()?1: 0);
			case LOOKED_AT_3D_NOT_DOWN:
				int looked = getLookedAtSide3D(placer);
				return looked==0?1: looked;
			case TO_PLAYER_3D:
				return getLookedAtSide3D(placer)^1;
			case TO_PLAYER_3D_NOT_DOWN:
				int seen = getLookedAtSide3D(placer);
				return (seen==0?1: seen^1)^(placer.isSneaking()?1: 0);
			case VERTICAL:
				return side!=0&&(side==1||hitY<=.5)?1: 0;
			case POST:
				return TileEntityPostTransformer.findPost(world, x, y, z, side^1);
			case NORTH:
				return 2;
			default:
				return 0;
		}
	}
	/** @return whether it never faces up or down */
	public boolean isHorizontal()
	{
		return this==LOOKED_AT || this==TO_PLAYER || this==WALL_OR_LOOKED_AT || this==WALL_OR_TO_PLAYER || this==QUADRANT;
	}
	private static int getQuadrant(float hitX, float hitZ)
	{
		float x = hitX-.5f, z = hitZ-.5f;
		return Math.abs(x)>=Math.abs(z)?(x<0?4: 5): z<0?2: 3;
	}
	public static int getLookedAtSide3D(EntityLivingBase placer)
	{
		double pitch = Math.toRadians(placer.rotationPitch), yaw = Math.toRadians(placer.rotationYaw);
		double horizontal = Math.cos(pitch)*Math.max(Math.abs(Math.cos(yaw)), Math.abs(Math.sin(yaw)));
		return Math.abs(Math.sin(pitch))<horizontal?getLookedAtSide(placer): pitch>0?0: 1;
	}

	/** @return the facing after a hammer hit a side */
	public int turn(int facing, int side, boolean sneaking)
	{
		switch(this)
		{
			case SIDE:
				return (facing+(sneaking?5: 1))%6;
			case LOOKED_AT_3D:
			case TO_PLAYER_3D_NOT_DOWN:
				int turned = turnAround(facing, side);
				return sneaking!=((side&1)==0)?opposite(turned, side): turned;
			case LOOKED_AT:
			case TO_PLAYER:
			case WALL_OR_LOOKED_AT:
			case QUADRANT:
				return sneaking!=(side==0)?clockwise(facing)^1: clockwise(facing);
			default:
				return facing;
		}
	}
	private static int opposite(int facing, int axis)
	{
		return facing>>1==axis>>1?facing: facing^1;
	}
	/** Turns a side by a quarter around the axis of another, clockwise as seen from its positive end */
	public static int turnAround(int facing, int axis)
	{
		return facing>>1==axis>>1?facing: ForgeDirection.getOrientation(facing).getRotation(ForgeDirection.getOrientation(axis|1)).ordinal();
	}
}
