package blusunrize.immersiveengineering.api.wires;

import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;

/** A wire between two points. End A is always the higher one in the order of {@link ConnectionPoint} */
public class Connection
{
	public static final int RENDER_POINTS_PER_WIRE = 16;

	public final WireType type;
	private final ConnectionPoint endA;
	private final ConnectionPoint endB;
	private final boolean internal;
	private double length;
	private Vec3 endAOffset;
	private Vec3 endBOffset;
	private CatenaryData catenary;
	boolean blockDataGenerated = false;
	private LocalWireNetwork cachedLocalNet;
	private int cachedNetVersion = -1;

	private Connection(WireType type, ConnectionPoint endA, ConnectionPoint endB, Vec3 endAOffset, Vec3 endBOffset, boolean internal)
	{
		if(endA.equals(endB))
			throw new IllegalStateException("A wire from "+endA+" to itself");
		boolean swap = endA.compareTo(endB)<0;
		this.type = type;
		this.endA = swap?endB: endA;
		this.endB = swap?endA: endB;
		this.internal = internal;
		resetCatenaryData(swap?endBOffset: endAOffset, swap?endAOffset: endBOffset);
	}
	public Connection(WireType type, ConnectionPoint endA, ConnectionPoint endB, Vec3 endAOffset, Vec3 endBOffset)
	{
		this(type, endA, endB, endAOffset, endBOffset, false);
	}
	public Connection(WireType type, ConnectionPoint endA, ConnectionPoint endB, GlobalWireNetwork netForOffsets)
	{
		this(type, endA, endB, WireUtils.getConnectionOffset(netForOffsets, endA, endB, type),
				WireUtils.getConnectionOffset(netForOffsets, endB, endA, type), false);
	}
	/** An invisible connection between two points of the same block */
	public Connection(ChunkCoordinates pos, int idA, int idB)
	{
		this(WireType.INTERNAL_CONNECTION, new ConnectionPoint(pos, idA), new ConnectionPoint(pos, idB), WireUtils.vec(0, 0, 0), WireUtils.vec(0, 0, 0), true);
	}
	public Connection(NBTTagCompound nbt)
	{
		this(WireType.getValue(nbt.getString("type")), new ConnectionPoint(nbt.getCompoundTag("endA")), new ConnectionPoint(nbt.getCompoundTag("endB")),
				WireUtils.readVec(nbt.getCompoundTag("endAOffset")), WireUtils.readVec(nbt.getCompoundTag("endBOffset")), nbt.getBoolean("internal"));
	}

	public NBTTagCompound toNBT()
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setTag("endA", endA.createTag());
		nbt.setTag("endB", endB.createTag());
		nbt.setString("type", type.getUniqueName());
		nbt.setBoolean("internal", internal);
		nbt.setTag("endAOffset", WireUtils.writeVec(endAOffset));
		nbt.setTag("endBOffset", WireUtils.writeVec(endBOffset));
		return nbt;
	}

	public ConnectionPoint getEndA()
	{
		return endA;
	}
	public ConnectionPoint getEndB()
	{
		return endB;
	}
	public ConnectionPoint[] getEnds()
	{
		return new ConnectionPoint[]{endA, endB};
	}
	public ConnectionPoint getOtherEnd(ConnectionPoint known)
	{
		return known.equals(endA)?endB: endA;
	}
	public ConnectionPoint getEndFor(ChunkCoordinates pos)
	{
		return endA.position.equals(pos)?endA: endB;
	}
	public boolean isEnd(ConnectionPoint point)
	{
		return point.equals(endA) || point.equals(endB);
	}
	public boolean isPositiveEnd(ConnectionPoint point)
	{
		return point.equals(endA);
	}
	public boolean isInternal()
	{
		return internal;
	}
	/** @return the distance between the blocks */
	public double getLength()
	{
		return length;
	}
	public Vec3 getEndAOffset()
	{
		return endAOffset;
	}
	public Vec3 getEndBOffset()
	{
		return endBOffset;
	}

	public LocalWireNetwork getContainingNet(GlobalWireNetwork global)
	{
		if(cachedLocalNet==null || cachedLocalNet.getVersion()!=cachedNetVersion && !cachedLocalNet.isValid(endA))
			cachedLocalNet = global.getLocalNet(endA);
		cachedNetVersion = cachedLocalNet.getVersion();
		return cachedLocalNet;
	}

	/**
	 * @param pos from 0 at the end "from" to 1 at the other end
	 * @return the point, relative to the block of "from"
	 */
	public Vec3 getPoint(double pos, ConnectionPoint from)
	{
		Vec3 point = getCatenaryData().getPoint(transformPosition(pos, from));
		if(endB.equals(from))
			return point.addVector(endA.getX()-endB.getX(), endA.getY()-endB.getY(), endA.getZ()-endB.getZ());
		return point;
	}
	/** @return how steep the wire goes up at that point, on the way from "from" to the other end */
	public double getSlope(double pos, ConnectionPoint from)
	{
		double slope = getCatenaryData().getSlope(transformPosition(pos, from));
		return endB.equals(from)?-slope: slope;
	}
	public double transformPosition(double pos, ConnectionPoint from)
	{
		return endB.equals(from)?1-pos: pos;
	}

	public CatenaryData getCatenaryData()
	{
		if(catenary==null)
			catenary = CatenaryData.create(endAOffset, endBOffset.addVector(endB.getX()-endA.getX(), endB.getY()-endA.getY(), endB.getZ()-endA.getZ()), type.getSlack());
		return catenary;
	}
	void resetCatenaryData(Vec3 newOffsetA, Vec3 newOffsetB)
	{
		catenary = null;
		endAOffset = newOffsetA;
		endBOffset = newOffsetB;
		length = Math.sqrt(endA.position.getDistanceSquaredToChunkCoordinates(endB.position));
	}

	@Override
	public boolean equals(Object o)
	{
		if(this==o)
			return true;
		if(!(o instanceof Connection))
			return false;
		Connection other = (Connection)o;
		return internal==other.internal && type.equals(other.type) && endA.equals(other.endA) && endB.equals(other.endB);
	}
	@Override
	public int hashCode()
	{
		return 31*(31*(31*type.hashCode()+endA.hashCode())+endB.hashCode())+(internal?1: 0);
	}
	@Override
	public String toString()
	{
		return "Connection["+type.getUniqueName()+", "+endA+" to "+endB+(internal?", internal]": "]");
	}
}
