package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.common.util.chickenbones.Matrix4;

/** Which parts of the model of a pipe are shown for its connections, and how they are turned */
class PipeShape
{
	private static final int DOWN = 1, UP = 2, NORTH = 4, SOUTH = 8, WEST = 16, EAST = 32;
	private static final int X = 48, Y = 3, Z = 12;
	private static final double QUARTER = Math.PI/2;
	private static final PipeShape[] SHAPES = new PipeShape[64];

	private final int sides;
	private String parts;
	private final Matrix4 matrix = new Matrix4();
	private String turn;

	static PipeShape get(int connections)
	{
		if(SHAPES[connections]==null)
			SHAPES[connections] = new PipeShape(connections);
		return SHAPES[connections];
	}
	/** @param more names of parts, each with a comma before it */
	String getLook(String canonId, String more)
	{
		return canonId+"[]{"+parts+more+"}"+turn;
	}

	private PipeShape(int sides)
	{
		this.sides = sides;
		boolean straightX = has(X), straightY = has(Y), straightZ = has(Z);
		switch(Integer.bitCount(sides))
		{
			case 0:
				parts = "center";
				break;
			case 1:
				parts = "stopper,con_yMin";
				if(has(UP))
					turn(2, 0, 0, 1);
				else if(has(NORTH))
					turn(1, 1, 0, 0);
				else if(has(SOUTH))
					turn(-1, 1, 0, 0);
				else if(has(WEST))
					turn(-1, 0, 0, 1);
				else if(has(EAST))
					turn(1, 0, 0, 1);
				break;
			case 2:
				//The flanges of straight pipes depend on the next ones
				if(straightX || straightY || straightZ)
					parts = straightY?"pipe_y": straightZ?"pipe_z": "pipe_x";
				else
				{
					parts = "curve,con_yMin,con_zMin";
					if(has(UP) || has(DOWN))
					{
						if(has(WEST))
							turn(1, 0, 1, 0);
						else if(has(EAST))
							turn(-1, 0, 1, 0);
						else if(has(SOUTH))
							turn(2, 0, 1, 0);
						if(has(UP))
							turn(2, 0, 0, 1);
					}
					else
					{
						turn(-1, 0, 0, 1);
						if(has(SOUTH|EAST))
							turn(2, 1, 0, 0);
						else if(has(SOUTH|WEST))
							turn(-1, 1, 0, 0);
						else if(has(NORTH|EAST))
							turn(1, 1, 0, 0);
					}
				}
				break;
			case 3:
				if(straightX || straightY || straightZ)
				{
					parts = "tcross,con_yMin,con_zMin,con_zMax";
					if(straightX)
					{
						turn(1, 0, 1, 0);
						turn(has(NORTH)?1: has(SOUTH)?-1: has(UP)?2: 0, 0, 0, 1);
					}
					else if(straightY)
					{
						turn(1, 1, 0, 0);
						turn(has(WEST)?-1: has(EAST)?1: has(SOUTH)?2: 0, 0, 0, 1);
					}
					else
						turn(has(WEST)?-1: has(EAST)?1: has(UP)?2: 0, 0, 0, 1);
				}
				else
				{
					parts = "tcurve,con_yMin,con_zMin,con_xMax";
					if(has(SOUTH))
						turn(has(WEST)?2: -1, 0, 1, 0);
					else if(has(WEST))
						turn(1, 0, 1, 0);
					if(has(UP))
						turn(1, 0, 0, 1);
				}
				break;
			case 4:
				if(straightX && straightZ || straightX && straightY || straightZ && straightY)
				{
					parts = "cross,con_yMin,con_yMax,con_zMin,con_zMax";
					if(!straightY)
						turn(1, 0, 0, 1);
					else if(straightX)
						turn(1, 0, 1, 0);
				}
				else
				{
					parts = "tcross2,con_yMin,con_zMin,con_zMax,con_xMax";
					if(straightZ)
					{
						if(has(WEST))
							turn(2, 0, 1, 0);
						if(has(UP))
							turn(1, 0, 0, 1);
					}
					else if(straightY)
					{
						turn(1, 1, 0, 0);
						if(has(SOUTH))
						{
							turn(1, 0, 0, 1);
							if(has(WEST))
								turn(1, 0, 0, 1);
						}
						else if(has(WEST))
							turn(-1, 0, 0, 1);
					}
					else
					{
						turn(1, 0, 1, 0);
						if(has(SOUTH))
							turn(2, 0, 1, 0);
						if(has(UP))
							turn(1, 0, 0, 1);
					}
				}
				break;
			case 5:
				parts = "tcross3,con_yMin,con_yMax,con_zMin,con_zMax,con_xMax";
				if(straightZ && straightY)
				{
					if(has(WEST))
						turn(2, 0, 1, 0);
				}
				else if(straightZ)
					turn(has(UP)?1: -1, 0, 0, 1);
				else
				{
					turn(1, 0, 1, 0);
					if(has(SOUTH))
						turn(2, 0, 1, 0);
				}
				break;
			default:
				parts = "con_yMin,con_yMax,con_zMin,con_zMax,con_xMin,con_xMax";
		}
		turn = getMovement();
	}
	private boolean has(int sides)
	{
		return (this.sides&sides)==sides;
	}
	private void turn(int quarters, double x, double y, double z)
	{
		if(quarters!=0)
			matrix.rotate(quarters*QUARTER, x, y, z);
	}
	/** @return the same as turns around z, x and y after another, as looks have it */
	private String getMovement()
	{
		for(int y=0; y<4; y++)
			for(int z=0; z<4; z++)
				for(int x=0; x<4; x++)
				{
					Matrix4 other = new Matrix4().rotate(y*QUARTER, 0, 1, 0).rotate(z*QUARTER, 0, 0, 1).rotate(x*QUARTER, 1, 0, 0);
					if(isSame(other, 1, 0, 0) && isSame(other, 0, 1, 0))
						return x+y+z==0?"": "~.5,.5,.5,.5,.5,.5,"+x*90+","+y*90+","+z*90;
				}
		throw new IllegalStateException();
	}
	private boolean isSame(Matrix4 other, double x, double y, double z)
	{
		Vec3 first = Vec3.createVectorHelper(x, y, z), second = Vec3.createVectorHelper(x, y, z);
		matrix.apply(first);
		other.apply(second);
		return first.distanceTo(second)<.1;
	}
}
