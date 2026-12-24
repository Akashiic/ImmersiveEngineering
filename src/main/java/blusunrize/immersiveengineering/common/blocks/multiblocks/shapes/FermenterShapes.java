package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the fermenter */
public class FermenterShapes implements Shape.Getter
{
	private static final Shape HALF = Shape.box(0, 0, 0, 1, .5, 1);

	@Override
	public Shape get(Cell cell, boolean selection)
	{
		if(cell.is(2, 0, 2))
			return Shape.or(HALF, Shape.box(.125, .5, .625, .25, 1, .875), Shape.box(.75, .5, .625, .875, 1, .875));
		if(cell.x<2&&cell.z<2)
		{
			if(cell.y>0)
				return Shape.box(.0625, cell.y==1?.1875: -.8125, 0, 1, cell.y==1?2: 1, .9375).flipped(cell.z==0, cell.x==1);
			Shape shape = Shape.or(HALF, Shape.box(.0625, .5, .6875, .3125, 1.1875, .9375)).flipped(cell.z==0, cell.x==1);
			if(cell.is(1, 0, 1))
				shape = Shape.or(shape, Shape.box(0, .5, .375, 1.125, .75, .625), Shape.box(.875, .5, -.125, 1.125, .75, .375), Shape.box(.875, .75, -.125, 1.125, 1, .125));
			return shape;
		}
		if(cell.y==0&&!cell.is(2, 0, 1)&&!cell.is(0, 0, 2))
			return HALF;
		return cell.is(2, 1, 2)?Shape.box(0, 0, .5, 1, 1, 1): Shape.block();
	}
}
