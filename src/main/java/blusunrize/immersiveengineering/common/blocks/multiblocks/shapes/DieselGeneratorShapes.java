package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the diesel generator */
public class DieselGeneratorShapes implements Shape.Getter
{
	private static final Shape HALF = Shape.box(0, 0, 0, 1, .5, 1);

	@Override
	public Shape get(Cell cell, boolean selection)
	{
		Shape shape = getShape(cell);
		return cell.is(2, 1, 2)?Shape.or(shape, Shape.box(.9375, 0, 0, 1, 1, 1)): shape;
	}
	private static Shape getShape(Cell cell)
	{
		boolean isRight = cell.x==2;
		if(cell.is(1, 1, 4))
			return Shape.or(Shape.box(0, .5, 0, 1, 1, 1), Shape.box(0, -.5, -.625, 1, .5, 1));
		if(cell.y==1&&cell.z==4)
			return Shape.or(Shape.box(0, .5, 0, 1, 1, 1), Shape.box(.125, 0, .125, .375, .5, .375), Shape.box(.125, 0, .625, .375, .5, .875)).flipped(false, isRight);
		if(cell.is(2, 1, 2))
			return Shape.or(getBody(cell), Shape.box(.5, .25, .3125, 1, .75, .6875), Shape.box(.6875, -.5, .4375, .8125, .25, .5625));
		if(cell.x==1||cell.y>0||cell.z==4)
			return getBody(cell);
		Shape shape = getBody(cell);
		if(cell.z==3)
			shape = Shape.or(shape, Shape.box(.125, .5625, .25, 1, .8125, .5), Shape.box(.125, .5625, .5, .375, .8125, 1));
		else if(cell.z>0)
		{
			int offset = cell.z==2?0: 1;
			shape = Shape.or(shape, Shape.box(.4375, .5, -.5625+offset, 1, 1, .75+offset));
		}
		if(cell.z<2)
		{
			int offset = cell.z==1?0: 1;
			shape = Shape.or(shape, Shape.box(.375, .5625, .5625+offset, .4375, .8125, .8125+offset), Shape.box(.375, .5625, -.875+offset, .5, .8125, -.625+offset),
					Shape.box(.125, .5625, -.875+offset, .375, .8125, .8125+offset));
		}
		return shape.flipped(false, isRight);
	}
	private static Shape getBody(Cell cell)
	{
		if(cell.is(1, 0, 4))
			return Shape.box(0, .5, -.625, 1, 1.5, 1);
		double top = cell.y==2?.8125: 1;
		double end = cell.z==0?1.125: 1;
		if(cell.is(0, 0, 4)||cell.is(2, 1, 0)||cell.is(2, 2, 0))
			return Shape.box(0, 0, 0, .5, top, end);
		if(cell.is(2, 0, 4)||cell.is(0, 1, 0)||cell.is(0, 2, 0))
			return Shape.box(.5, 0, 0, 1, top, end);
		if(cell.is(1, 2, 0))
			return Shape.box(0, 0, 0, 1, .8125, .625);
		if(cell.x==1&&cell.y>0&&cell.z==3)
			return Shape.box(.0625, 0, 0, .9375, cell.y==2?.3125: 1, .625);
		if(cell.isBetween(1, 2, 1, 1, 2, 2))
			return Shape.box(.0625, 0, 0, .9375, .3125, 1);
		if(cell.x!=1&&cell.y==0)
			return HALF;
		if(cell.x!=1&&cell.y==1)
			return Shape.box(cell.x==0?.9375: 0, -.5, 0, cell.x==0?1: .0625, .625, cell.z>2?.625: 1);
		if(cell.x!=1&&cell.y==2&&cell.z==2)
			return Shape.box(.5625, 0, -.0625, 1.0625, cell.x==2?1.125: .75, .4375).flipped(false, cell.x==2);
		return Shape.block();
	}
}
