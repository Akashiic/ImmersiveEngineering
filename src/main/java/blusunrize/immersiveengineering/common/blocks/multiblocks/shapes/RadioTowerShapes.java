package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

public class RadioTowerShapes implements Shape.Getter
{
	@Override
	public Shape get(Cell cell, boolean selection)
	{
		int x = cell.x, y = cell.y, z = cell.z;
		if(y<2)
		{
			//The concrete, and the front and the bottom of the control box
			if(z<=3 || z==5 || y==0)
				return Shape.block();
			if(x==2)
				return Shape.box(0, 0, 0, 1, .625, 1);
			if(x==1)
				return Shape.or(Shape.box(0, 0, 0, 1, .5, 1), Shape.box(.375, .5, .3125, 1, .625, 1));
			if(x==3)
				return Shape.or(Shape.box(0, 0, 0, 1, .5, 1), Shape.box(0, .5, .3125, .625, .625, 1));
			return Shape.empty();
		}
		if(y<10)
		{
			double indent = (y-2)*.05;
			return Shape.box(x==1?indent: 0, 0, z==1?indent: 0, x==3?1-indent: 1, 1, z==3?1-indent: 1);
		}
		if(y<15)
		{
			boolean isInside = x>=1&&x<=3&&z>=1&&z<=3;
			if(isInside)
				return Shape.block();
			if(y==14)
				return Shape.or(atSide(x, z, 0, .3125, 0, .5), atSide(x, z, 0, .6875, .5, 1));
			if(y==10)
				return Shape.or(atSide(x, z, .6875, 1, 0, .5), atSide(x, z, .3125, 1, .5, 1));
			if(z>=1&&z<=3 || x>=1&&x<=3)
				return Shape.block();
			return Shape.or(z==0?Shape.box(0, 0, .5, 1, 1, 1): Shape.box(0, 0, 0, 1, 1, .5),
					x==0?Shape.box(.5, 0, 0, 1, 1, 1): Shape.box(0, 0, 0, .5, 1, 1));
		}
		if(x!=2 || z!=2)
			return Shape.empty();
		double indent = (y-15)*.05;
		return Shape.box(indent, 0, indent, 1-indent, 1, 1-indent);
	}
	/** @param from and to: how far inside, seen from the outer side of the antennas */
	private static Shape atSide(int x, int z, double minY, double maxY, double from, double to)
	{
		if(z==0)
			return Shape.box(0, minY, from, 1, maxY, to);
		if(z==4)
			return Shape.box(0, minY, 1-to, 1, maxY, 1-from);
		if(x==0)
			return Shape.box(from, minY, 0, to, maxY, 1);
		return Shape.box(1-to, minY, 0, 1-from, maxY, 1);
	}
}
