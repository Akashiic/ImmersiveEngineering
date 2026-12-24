package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the crusher */
public class CrusherShapes implements Shape.Getter
{
	private static final Cell[] SLABS = {
			new Cell(3, 0, 2), new Cell(1, 0, 2), new Cell(0, 0, 2), new Cell(3, 0, 1), new Cell(1, 0, 1),
			new Cell(3, 0, 0), new Cell(2, 0, 0), new Cell(1, 0, 0), new Cell(0, 0, 0), new Cell(0, 1, 1)
	};

	@Override
	public Shape get(Cell cell, boolean selection)
	{
		int x = cell.x, y = cell.y, z = cell.z;
		if(z==1&&x==2)
			return getBasicShape(cell);
		if(cell.is(0, 0, 2))
			return Shape.or(
					Shape.box(.125, .5, .625, .25, 1, .875),
					Shape.box(0, 0, 0, 1, .5, 1),
					Shape.box(.75, .5, .625, .875, 1, .875));
		if(cell.isBetween(1, 1, 1, 3, 2, 1))
		{
			Shape bottom = y==1?Shape.box(x==1?.4375: 0, .5, 0, x==3?.5625: 1, .75, 1): Shape.empty();
			return Shape.or(bottom, Shape.box(x==1?.1875: x==3?.5625: 0, y==1?.5: 0, 0, x==3?.8125: x==1?.4375: 1, 1, 1));
		}
		if(z!=1&&y>0&&x>0&&x<4)
		{
			boolean front = z==0;
			boolean right = x==1;
			boolean left = x==3;
			double minY = y==1?.5: 0;
			Shape shape = y==1?Shape.box(right?.4375: 0, .5, front?.4375: 0, left?.5625: 1, .75, front?1: .5625): Shape.empty();
			shape = Shape.or(shape, Shape.box(right?.1875: 0, minY, front?.1875: .5625, left?.8125: 1, 1, front?.4375: .8125));
			if(x!=2)
			{
				shape = Shape.or(shape, Shape.box(right?.1875: .5625, minY, front?.4375: 0, left?.8125: .4375, 1, front?1: .5625));
				if(y==1)
					shape = Shape.or(shape, Shape.box(.25, 0, front?.25: .5, .75, .5, front?.5: .75));
			}
			return shape;
		}
		if(y==0&&z!=1&&(x==1||x==3))
			return Shape.flipped(z==0, x==3, Shape.aabb(.25, .5, .5, .5, 1, .75), Shape.aabb(0, 0, 0, 1, .5, 1));
		return getBasicShape(cell);
	}

	private static Shape getBasicShape(Cell cell)
	{
		if(cell.isAnyOf(SLABS))
			return Shape.box(0, 0, 0, 1, .5, 1);
		if(cell.is(2, 1, 1))
			return Shape.box(0, 0, 0, 1, .75, 1);
		if(cell.is(2, 2, 1))
			return Shape.empty();
		if(cell.y>0&&cell.x>0&&cell.x<4)
			return Shape.box(cell.x==3?.1875: 0, 0, 0, cell.x==1?.8125: 1, 1, cell.z==2?.8125: 1);
		if(cell.is(0, 1, 2))
			return Shape.box(0, 0, .5, 1, 1, 1);
		return Shape.block();
	}
}
