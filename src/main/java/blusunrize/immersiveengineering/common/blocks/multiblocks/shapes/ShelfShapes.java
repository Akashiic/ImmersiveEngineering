package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the shelf */
public class ShelfShapes implements Shape.Getter
{
	private static final double[] CRATE_X = {.3125, .1875, .0625, -.0625};

	@Override
	public Shape get(Cell cell, boolean selection)
	{
		boolean front = cell.z==0;
		double low = cell.y==0?0: -.0625;
		double legX = cell.x==0?0: .75;
		double legZ = front?0: .75;
		Shape leg = cell.y==3||cell.x!=0&&cell.x!=3?Shape.empty(): Shape.box(legX, low, legZ, legX+.25, low+1, legZ+.25);
		if(cell.y==0)
			return leg;
		Shape floor = Shape.box(cell.x==0?.0625: 0, -.1875, front?.0625: 0, cell.x==3?.9375: 1, -.0625, front?1: .9375);
		Shape crate = Shape.box(CRATE_X[cell.x], -.0625, front?.25: 0, CRATE_X[cell.x]+.75, .6875, front?1: .75);
		return Shape.or(floor, leg, crate);
	}
}
