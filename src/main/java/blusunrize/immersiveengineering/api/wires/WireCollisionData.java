package blusunrize.immersiveengineering.api.wires;

import blusunrize.immersiveengineering.api.wires.utils.CatenaryTracer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Which wires go through which blocks. Only the server has it */
public class WireCollisionData
{
	private final Map<ChunkCoordinates, List<CollisionInfo>> blockToWires = new HashMap<ChunkCoordinates, List<CollisionInfo>>();
	private final boolean isClient;

	WireCollisionData(boolean isClient)
	{
		this.isClient = isClient;
	}

	public void addConnection(Connection connection)
	{
		if(isClient || connection.isInternal() || connection.blockDataGenerated)
			return;
		CatenaryTracer.trace(connection, (pos, start, end, inBlock) -> {
			List<CollisionInfo> atPos = blockToWires.get(pos);
			if(atPos==null)
				blockToWires.put(pos, atPos = new ArrayList<CollisionInfo>());
			atPos.add(new CollisionInfo(start, end, connection, inBlock));
		});
		connection.blockDataGenerated = true;
	}
	public void removeConnection(Connection connection)
	{
		if(isClient || !connection.blockDataGenerated)
			return;
		CatenaryTracer.trace(connection, (pos, start, end, inBlock) -> {
			List<CollisionInfo> atPos = blockToWires.get(pos);
			if(atPos==null)
				return;
			for(Iterator<CollisionInfo> it = atPos.iterator(); it.hasNext();)
				if(it.next().connection.equals(connection))
					it.remove();
			if(atPos.isEmpty())
				blockToWires.remove(pos);
		});
		connection.blockDataGenerated = false;
	}

	public Collection<CollisionInfo> getCollisionInfo(ChunkCoordinates pos)
	{
		List<CollisionInfo> ret = blockToWires.get(pos);
		return ret==null?Collections.<CollisionInfo>emptyList(): ret;
	}
	public boolean isEmpty()
	{
		return blockToWires.isEmpty();
	}

	public static final class CollisionInfo
	{
		/** Where the piece of wire begins and ends, relative to the block */
		public final Vec3 intersectA;
		public final Vec3 intersectB;
		public final Connection connection;
		/** Whether the wire is in the block, and not only near it */
		public final boolean isInBlock;

		CollisionInfo(Vec3 intersectA, Vec3 intersectB, Connection connection, boolean isInBlock)
		{
			this.intersectA = intersectA;
			this.intersectB = intersectB;
			this.connection = connection;
			this.isInBlock = isInBlock;
		}

		public LocalWireNetwork getLocalNet(GlobalWireNetwork net)
		{
			return connection.getContainingNet(net);
		}
	}
}
