package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

public class ExcavatorShapes implements Shape.Getter
{
	@Override
	public Shape get(Cell cell, boolean selection)
	{
		int x = cell.x, y = cell.y, z = cell.z;
		if(x==2&&z==4)
			return Shape.or(Shape.box(0, 0, 0, .5, 1, 1), Shape.box(.5, .25, .25, 1, .75, .75));
		if(x==0&&y==0&&z<3)
			return Shape.or(Shape.box(.5, 0, 0, 1, 1, 1), Shape.box(0, .5, z==0?.5: 0, .5, 1, z==2?.5: 1));
		if(x==0&&y==2&&z<3)
			return Shape.box(0, 0, z==0?.5: 0, 1, .5, z==2?.5: 1);
		if(cell.is(2, 2, 2))
			return Shape.or(Shape.box(0, 0, .375, 1, 1, .5), Shape.box(.875, 0, 0, 1, 1, .375));
		if(cell.is(2, 2, 1))
			return Shape.box(.875, 0, 0, 1, 1, 1);
		if(cell.is(2, 2, 0))
			return Shape.or(Shape.box(0, 0, .5, 1, 1, .625), Shape.box(.875, 0, .625, 1, 1, 1));
		if(x==2&&y==0&&z<3)
			return Shape.box(0, 0, 0, .5, 1, 1);
		return Shape.block();
	}
}
