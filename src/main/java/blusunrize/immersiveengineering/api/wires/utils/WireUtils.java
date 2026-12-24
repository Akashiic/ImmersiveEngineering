package blusunrize.immersiveengineering.api.wires.utils;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.WireCollisionData;
import blusunrize.immersiveengineering.api.wires.WireCollisionData.CollisionInfo;
import blusunrize.immersiveengineering.api.wires.WireType;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WireUtils
{
	public static Vec3 vec(double x, double y, double z)
	{
		return Vec3.createVectorHelper(x, y, z);
	}
	public static NBTTagCompound writeVec(Vec3 vec)
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setDouble("x", vec.xCoord);
		nbt.setDouble("y", vec.yCoord);
		nbt.setDouble("z", vec.zCoord);
		return nbt;
	}
	public static Vec3 readVec(NBTTagCompound nbt)
	{
		return vec(nbt.getDouble("x"), nbt.getDouble("y"), nbt.getDouble("z"));
	}

	public static Vec3 getConnectionOffset(GlobalWireNetwork net, ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		return net.getLocalNet(here).getConnector(here).getConnectionOffset(here, other, type);
	}
	public static boolean hasAnyConnections(GlobalWireNetwork global, IImmersiveConnectable connector)
	{
		for(ConnectionPoint point : connector.getConnectionPoints())
			if(hasAnyConnections(global, point))
				return true;
		return false;
	}
	public static boolean hasAnyConnections(GlobalWireNetwork global, ConnectionPoint point)
	{
		LocalWireNetwork local = global.getNullableLocalNet(point);
		if(local!=null)
			for(Connection connection : local.getConnections(point))
				if(!connection.isInternal())
					return true;
		return false;
	}
	/** Attaches one end of a wire somewhere else */
	public static void moveConnectionEnd(Connection connection, ConnectionPoint current, ConnectionPoint replacement, World world)
	{
		ConnectionPoint fixed = connection.getOtherEnd(current);
		GlobalWireNetwork global = GlobalWireNetwork.getNetwork(world);
		global.removeConnection(connection);
		global.addConnection(new Connection(connection.type, fixed, replacement, global));
	}

	/** @return whether a block stops a wire that goes from a to b, both relative to the block */
	public static boolean preventsConnection(World world, ChunkCoordinates pos, Block block, Vec3 a, Vec3 b)
	{
		if(block.isAir(world, pos.posX, pos.posY, pos.posZ))
			return false;
		AxisAlignedBB space = AxisAlignedBB.getBoundingBox(pos.posX, pos.posY, pos.posZ, pos.posX+1, pos.posY+1, pos.posZ+1);
		List<AxisAlignedBB> boxes = new ArrayList<AxisAlignedBB>();
		block.addCollisionBoxesToList(world, pos.posX, pos.posY, pos.posZ, space, boxes, null);
		for(AxisAlignedBB box : boxes)
		{
			//Some are higher than their block
			AxisAlignedBB cut = AxisAlignedBB.getBoundingBox(Math.max(box.minX-pos.posX, 0), Math.max(box.minY-pos.posY, 0), Math.max(box.minZ-pos.posZ, 0),
					Math.min(box.maxX-pos.posX, 1), Math.min(box.maxY-pos.posY, 1), Math.min(box.maxZ-pos.posZ, 1));
			if(cut.minX<cut.maxX && cut.minY<cut.maxY && cut.minZ<cut.maxZ && intersects(cut.expand(1e-5, 1e-5, 1e-5), a, b))
				return true;
		}
		return false;
	}
	/** @return whether any part of the line is in the box */
	public static boolean intersects(AxisAlignedBB box, Vec3 a, Vec3 b)
	{
		return box.isVecInside(a) || box.isVecInside(b) || box.calculateIntercept(vec(a.xCoord, a.yCoord, a.zCoord), vec(b.xCoord, b.yCoord, b.zCoord))!=null;
	}
	public static Set<ChunkCoordinates> findObstructingBlocks(World world, Connection connection, Collection<ChunkCoordinates> ignore)
	{
		Set<ChunkCoordinates> found = new HashSet<ChunkCoordinates>();
		CatenaryTracer.trace(connection, (pos, start, end, inBlock) -> {
			if(inBlock && !ignore.contains(pos) && preventsConnection(world, pos, world.getBlock(pos.posX, pos.posY, pos.posZ), start, end))
				found.add(pos);
		});
		return found;
	}

	public static Connection getConnectionMovedThrough(World world, EntityLivingBase entity)
	{
		double eyes = getEyes(entity).yCoord, eyesBefore = eyes-entity.posY+entity.prevPosY;
		return raytraceWires(world, vec(entity.prevPosX, eyesBefore, entity.prevPosZ), vec(entity.posX, eyes, entity.posZ), null);
	}
	/** The players on their own client have another position than everyone else */
	public static Vec3 getEyes(EntityLivingBase entity)
	{
		return vec(entity.posX, entity.boundingBox.minY+(entity instanceof EntityPlayer?1.62: entity.getEyeHeight()), entity.posZ);
	}
	/** @return the wire that a player looks at, or almost, or null */
	public static Connection getTargetConnection(World world, EntityPlayer player, Connection ignored, double maxDistance)
	{
		Vec3 look = player.getLookVec();
		Vec3 start = getEyes(player);
		return raytraceWires(world, start, start.addVector(look.xCoord*maxDistance, look.yCoord*maxDistance, look.zCoord*maxDistance), ignored);
	}
	/** @return the wire that comes closest to the start, of those in the blocks on the way */
	public static Connection raytraceWires(World world, Vec3 start, Vec3 end, Connection ignored)
	{
		WireCollisionData data = GlobalWireNetwork.getNetwork(world).getCollisionData();
		Connection found = null;
		double minDistance = Double.POSITIVE_INFINITY;
		if(data.isEmpty())
			return null;
		for(ChunkCoordinates pos : getBlocksOnLine(start, end))
			for(CollisionInfo info : data.getCollisionInfo(pos))
				if(!info.connection.equals(ignored))
				{
					Vec3 relative = start.addVector(-pos.posX, -pos.posY, -pos.posZ);
					Vec3 a = info.intersectA, b = info.intersectB;
					Vec3 across = vec(b.xCoord-a.xCoord, b.yCoord-a.yCoord, b.zCoord-a.zCoord);
					double t = MathHelper.clamp_double(getCoeffForMinDistance(relative, a, across), 0, 1);
					double distance = relative.squareDistanceTo(a.xCoord+t*across.xCoord, a.yCoord+t*across.yCoord, a.zCoord+t*across.zCoord);
					if(distance<minDistance)
					{
						found = info.connection;
						minDistance = distance;
					}
				}
		return found;
	}
	/** @return where on a line the nearest place to a point is, as a multiple of "across" */
	public static double getCoeffForMinDistance(Vec3 point, Vec3 line, Vec3 across)
	{
		double length = across.xCoord*across.xCoord+across.yCoord*across.yCoord+across.zCoord*across.zCoord;
		if(length==0)
			return 0;
		return ((point.xCoord-line.xCoord)*across.xCoord+(point.yCoord-line.yCoord)*across.yCoord+(point.zCoord-line.zCoord)*across.zCoord)/length;
	}

	/** @return all blocks that a straight line goes through, in order */
	public static List<ChunkCoordinates> getBlocksOnLine(Vec3 start, Vec3 end)
	{
		List<ChunkCoordinates> ret = new ArrayList<ChunkCoordinates>();
		int[] pos = {MathHelper.floor_double(start.xCoord), MathHelper.floor_double(start.yCoord), MathHelper.floor_double(start.zCoord)};
		double[] from = {start.xCoord, start.yCoord, start.zCoord};
		double[] delta = {end.xCoord-start.xCoord, end.yCoord-start.yCoord, end.zCoord-start.zCoord};
		ret.add(new ChunkCoordinates(pos[0], pos[1], pos[2]));
		while(ret.size()<1000)
		{
			int axis = -1;
			double next = 1;
			for(int i=0; i<3; i++)
				if(delta[i]!=0)
				{
					double t = (pos[i]+(delta[i]>0?1: 0)-from[i])/delta[i];
					if(t<next)
					{
						next = t;
						axis = i;
					}
				}
			if(axis<0)
				break;
			pos[axis] += delta[axis]>0?1: -1;
			ret.add(new ChunkCoordinates(pos[0], pos[1], pos[2]));
		}
		return ret;
	}
}
