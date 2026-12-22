package blusunrize.immersiveengineering.api.wires.utils;

import blusunrize.immersiveengineering.api.wires.CatenaryData;
import blusunrize.immersiveengineering.api.wires.Connection;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;

/** Finds the blocks that a hanging wire goes through or comes near to */
public class CatenaryTracer
{
	private static final double IN = 1e-5;
	private static final double NEAR = .3;

	public interface SegmentConsumer
	{
		/**
		 * @param start, end the piece of wire, relative to the block
		 * @param inBlock    whether the wire is in the block, and not only near it
		 */
		void accept(ChunkCoordinates pos, Vec3 start, Vec3 end, boolean inBlock);
	}

	public static void trace(Connection connection, SegmentConsumer out)
	{
		CatenaryData data = connection.getCatenaryData();
		ChunkCoordinates offset = connection.getEndA().position;
		Iterator<Double> positions = getIntersections(data).iterator();
		Vec3 last = data.getPoint(positions.next());
		while(positions.hasNext())
		{
			Vec3 next = data.getPoint(positions.next());
			Set<ChunkCoordinates> in = new HashSet<ChunkCoordinates>();
			Set<ChunkCoordinates> near = new HashSet<ChunkCoordinates>();
			for(Vec3 pos : new Vec3[]{last, next})
			{
				addClose(pos, IN, in);
				addClose(pos, NEAR, near);
			}
			near.removeAll(in);
			accept(in, offset, last, next, true, out);
			accept(near, offset, last, next, false, out);
			last = next;
		}
	}
	private static void accept(Set<ChunkCoordinates> positions, ChunkCoordinates offset, Vec3 start, Vec3 end, boolean inBlock, SegmentConsumer out)
	{
		for(ChunkCoordinates pos : positions)
			out.accept(new ChunkCoordinates(pos.posX+offset.posX, pos.posY+offset.posY, pos.posZ+offset.posZ),
					start.addVector(-pos.posX, -pos.posY, -pos.posZ), end.addVector(-pos.posX, -pos.posY, -pos.posZ), inBlock);
	}
	private static void addClose(Vec3 point, double distance, Set<ChunkCoordinates> out)
	{
		for(int x=MathHelper.floor_double(point.xCoord-distance); x<MathHelper.ceiling_double_int(point.xCoord+distance); x++)
			for(int y=MathHelper.floor_double(point.yCoord-distance); y<MathHelper.ceiling_double_int(point.yCoord+distance); y++)
				for(int z=MathHelper.floor_double(point.zCoord-distance); z<MathHelper.ceiling_double_int(point.zCoord+distance); z++)
					out.add(new ChunkCoordinates(x, y, z));
	}

	/** @return all positions from 0 to 1 where the wire goes from one block to another */
	static TreeSet<Double> getIntersections(CatenaryData data)
	{
		TreeSet<Double> found = new TreeSet<Double>();
		found.add(0d);
		found.add(1d);
		Vec3 start = data.vecA;
		Vec3 delta = data.delta;
		addPlanes(start.xCoord, delta.xCoord, found);
		addPlanes(start.zCoord, delta.zCoord, found);
		double endY = start.yCoord+delta.yCoord;
		if(data.isVertical)
			addPlanes(start.yCoord, delta.yCoord, found);
		else
		{
			//A wire has a part that falls, before its lowest point, and one that rises
			boolean falls = data.offsetX>=0, rises = data.offsetX<=data.horLength;
			double min = falls&&rises?data.scale+data.offsetY+start.yCoord: Math.min(start.yCoord, endY);
			for(int branch=-1; branch<=1; branch+=2)
			{
				if(!(branch<0?falls: rises))
					continue;
				double max = branch<0?start.yCoord: endY;
				for(int y=MathHelper.ceiling_double_int(min); y<=MathHelper.floor_double(max); y++)
				{
					double cosh = (y-start.yCoord-data.offsetY)/data.scale;
					double pos = (Math.log(cosh+branch*Math.sqrt(Math.max(0, cosh*cosh-1)))*data.scale+data.offsetX)/data.horLength;
					if(pos>=0 && pos<=1)
						found.add(pos);
				}
			}
		}
		//Edges and corners were found more than once, a tiny bit apart
		double last = 0;
		for(Iterator<Double> it = found.iterator(); it.hasNext();)
		{
			double current = it.next();
			if(current>0 && current-last<1e-5)
				it.remove();
			else
				last = current;
		}
		return found;
	}
	private static void addPlanes(double start, double delta, Set<Double> found)
	{
		if(delta==0)
			return;
		double end = start+delta;
		for(int i=MathHelper.ceiling_double_int(Math.min(start, end)); i<=MathHelper.floor_double(Math.max(start, end)); i++)
			found.add(MathHelper.clamp_double((i-start)/delta, 0, 1));
	}
}
