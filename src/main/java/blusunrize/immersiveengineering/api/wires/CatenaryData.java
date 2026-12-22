package blusunrize.immersiveengineering.api.wires;

import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/** The shape of a hanging wire, relative to the block that its end A is attached to */
public final class CatenaryData
{
	public final boolean isVertical;
	public final double offsetX;
	public final double offsetY;
	public final double scale;
	/** From end A to end B */
	public final Vec3 delta;
	public final double horLength;
	/** Where end A is */
	public final Vec3 vecA;

	private CatenaryData(boolean isVertical, double offsetX, double offsetY, double scale, Vec3 delta, double horLength, Vec3 vecA)
	{
		this.isVertical = isVertical;
		this.offsetX = offsetX;
		this.offsetY = offsetY;
		this.scale = scale;
		this.delta = delta;
		this.horLength = horLength;
		this.vecA = vecA;
	}

	/** @param slack the length of the wire, as a multiple of the distance */
	public static CatenaryData create(Vec3 vecA, Vec3 vecB, double slack)
	{
		Vec3 delta = Vec3.createVectorHelper(vecB.xCoord-vecA.xCoord, vecB.yCoord-vecA.yCoord, vecB.zCoord-vecA.zCoord);
		double horLength = Math.sqrt(delta.xCoord*delta.xCoord+delta.zCoord*delta.zCoord);
		if(Math.abs(delta.xCoord)<.05 && Math.abs(delta.zCoord)<.05)
			return new CatenaryData(true, 0, 0, 1, delta, 0, vecA);
		double wireLength = Math.sqrt(horLength*horLength+delta.yCoord*delta.yCoord)*slack;
		//Finds l with sinh(l)/l = goal
		double goal = Math.sqrt(wireLength*wireLength-delta.yCoord*delta.yCoord)/horLength;
		double lower = 0;
		double upper = 1;
		while(Math.sinh(upper)/upper<goal)
		{
			lower = upper;
			upper *= 2;
		}
		for(int i=0; i<20; i++)
		{
			double middle = (lower+upper)/2;
			if(Math.sinh(middle)/middle<goal)
				lower = middle;
			else
				upper = middle;
		}
		double l = (lower+upper)/2;
		double scale = horLength/(2*l);
		double offsetX = (horLength-scale*Math.log((wireLength+delta.yCoord)/(wireLength-delta.yCoord)))*.5;
		double offsetY = (delta.yCoord-wireLength*Math.cosh(l)/Math.sinh(l))*.5;
		return new CatenaryData(false, offsetX, offsetY, scale, delta, horLength, vecA);
	}

	/** @param pos from 0 at end A to 1 at end B */
	public double getSlope(double pos)
	{
		if(isVertical)
			return delta.yCoord==0?0: Double.POSITIVE_INFINITY*Math.signum(delta.yCoord);
		return Math.sinh((MathHelper.clamp_double(pos, 0, 1)*horLength-offsetX)/scale);
	}
	/** @param pos from 0 at end A to 1 at end B */
	public Vec3 getPoint(double pos)
	{
		if(pos==1)
			return vecA.addVector(delta.xCoord, delta.yCoord, delta.zCoord);
		double y = isVertical?delta.yCoord*pos: scale*Math.cosh((horLength*pos-offsetX)/scale)+offsetY;
		return vecA.addVector(delta.xCoord*pos, y, delta.zCoord*pos);
	}
	public Vec3 getRenderPoint(int index)
	{
		return getPoint(index/(double)Connection.RENDER_POINTS_PER_WIRE);
	}
}
