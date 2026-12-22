package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the mixer */
public class MixerShapes implements Shape.Getter
{
	private static final Shape HALF = Shape.box(0, 0, 0, 1, .5, 1);

	@Override
	public Shape get(Cell cell, boolean selection)
	{
		if(cell.is(2, 0, 2))
			return Shape.or(HALF, Shape.box(.125, .5, .625, .25, 1, .875), Shape.box(.75, .5, .625, .875, 1, .875));
		if(cell.x>0&&cell.y<2&&cell.z<2)
		{
			if(cell.y==1)
				return Shape.or(Shape.box(.1875, -.25, 0, 1, 0, .8125), Shape.box(.0625, 0, 0, .1875, 1, .9375), Shape.box(.1875, 0, .8125, 1, 1, .9375)).flipped(cell.z==0, cell.x==2);
			Shape shape = Shape.or(HALF, Shape.box(.0625, .5, .6875, .3125, 1, .9375)).flipped(cell.z==0, cell.x==2);
			if(cell.is(1, 0, 1))
				shape = Shape.or(shape, Shape.box(0, .5, .375, 1.125, .75, .625), Shape.box(.875, .5, -.125, 1.125, .75, .375), Shape.box(.875, .75, -.125, 1.125, 1, .125));
			return shape;
		}
		if(cell.is(0, 2, 1))
			return Shape.box(.1875, 0, .1875, 1, .625, .6875);
		if(cell.is(1, 2, 1))
			return Shape.or(Shape.box(.5625, .1875, -.4375, 1.4375, 1, .4375), Shape.box(0, 0, 0, .5625, .875, .5));
		if(cell.is(0, 0, 0))
			return HALF;
		return cell.is(2, 1, 2)?Shape.box(0, 0, .5, 1, 1, 1): Shape.block();
	}
}
