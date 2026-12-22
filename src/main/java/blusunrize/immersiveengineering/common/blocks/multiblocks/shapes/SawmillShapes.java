package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the sawmill */
public class SawmillShapes implements Shape.Getter
{
	private static final Shape HALF = Shape.box(0, 0, 0, 1, .5, 1);

	@Override
	public Shape get(Cell cell, boolean selection)
	{
		if(cell.is(0, 0, 0)||cell.is(4, 0, 0)||cell.is(4, 0, 2))
			return HALF;
		if(cell.is(0, 0, 2))
			return Shape.or(HALF, Shape.box(.125, .5, .625, .25, 1, .875), Shape.box(.75, .5, .625, .875, 1, .875));
		if(cell.is(0, 1, 2))
			return Shape.box(0, 0, .5, 1, 1, 1);
		//What takes the bark off, and what sucks it away
		if(cell.is(1, 1, 1))
			return Shape.box(.25, 0, 0, .875, 1, 1);
		if(cell.is(1, 1, 2))
			return Shape.or(Shape.box(.25, 0, 0, .875, 1, .125), Shape.box(.25, 0, .125, .875, .875, .75), Shape.box(.1875, 0, 0, .9375, .125, .8125));
		if(cell.is(1, 0, 2))
			return Shape.or(HALF, Shape.box(.1875, .5, 0, .9375, 1, .8125), Shape.box(.9375, .5, .25, 1, .875, .625));
		if(cell.is(2, 0, 2))
			return Shape.or(HALF, Shape.box(0, .5, .25, 1, .875, .625));
		return cell.y==1&&cell.z==1?Shape.box(0, 0, 0, 1, .125, 1): Shape.block();
	}
}
