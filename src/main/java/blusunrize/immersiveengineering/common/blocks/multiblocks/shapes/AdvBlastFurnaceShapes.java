package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the improved blast furnace */
public class AdvBlastFurnaceShapes implements Shape.Getter
{
	private static final double[] INDENTS = {.6875, .5, .625, 1};

	@Override
	public Shape get(Cell cell, boolean selection)
	{
		int x = cell.x, y = cell.y, z = cell.z;
		if(x==1&&(z==1||z==0&&y<2))
			return Shape.block();
		if(cell.is(1, 0, 2))
			return Shape.box(.1875, 0, 0, .8125, .8125, 1);
		double indent = y==0&&z==1?.5: INDENTS[y];
		return Shape.box(x==0?indent: 0, 0, z==0?indent: 0, x==2?1-indent: 1, 1, z==2?1-indent: 1);
	}
}
