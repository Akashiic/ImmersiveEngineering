package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

public class BucketWheelShapes implements Shape.Getter
{
	@Override
	public Shape get(Cell cell, boolean selection)
	{
		int x = cell.x, y = cell.y;
		if(cell.is(3, 0, 0)||y==1&&(x==2||x==4))
			return Shape.box(0, .25, 0, 1, 1, 1);
		if(cell.is(3, 6, 0)||y==5&&(x==2||x==4))
			return Shape.box(0, 0, 0, 1, .75, 1);
		if(cell.is(0, 3, 0)||x==1&&(y==2||y==4))
			return Shape.box(.25, 0, 0, 1, 1, 1);
		if(cell.is(6, 3, 0)||x==5&&(y==2||y==4))
			return Shape.box(0, 0, 0, .75, 1, 1);
		return Shape.block();
	}
}
