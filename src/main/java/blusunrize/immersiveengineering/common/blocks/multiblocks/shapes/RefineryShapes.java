package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the refinery */
public class RefineryShapes implements Shape.Getter
{
	private static final Shape HALF = Shape.box(0, 0, 0, 1, .5, 1);

	@Override
	public Shape get(Cell cell, boolean selection)
	{
		boolean outside = cell.x%4==0;
		if(cell.z%2==0&&cell.y==0&&cell.x!=2)
		{
			double leg = outside?.25: 0;
			Shape shape = Shape.or(HALF, Shape.box(leg, .5, 0, leg+.25, 1.375, .25)).flipped(cell.z==0, cell.x<2);
			if(cell.is(4, 0, 2))
				shape = Shape.or(shape, Shape.box(.125, .5, .625, .25, 1, .875), Shape.box(.75, .5, .625, .875, 1, .875));
			return shape;
		}
		if(cell.z<2&&cell.y>0&&cell.x!=2)
		{
			double minX = outside?.5: -.5;
			double minY = cell.y==1?.5: -.5;
			double minZ = cell.z==0?.75: -.25;
			return Shape.box(minX, minY, minZ, minX+1.5, minY+1.5, minZ+1.5).flipped(false, cell.x>2);
		}
		if(cell.is(4, 1, 2))
			return Shape.box(0, 0, .5, 1, 1, 1);
		return cell.is(2, 1, 2)?Shape.box(.0625, 0, .0625, .9375, 1, .9375): Shape.block();
	}
}
