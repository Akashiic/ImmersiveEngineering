package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the automated workbench */
public class AutoWorkbenchShapes implements Shape.Getter
{
	@Override
	public Shape get(Cell cell, boolean selection)
	{
		if(cell.y==0||cell.is(0, 1, 2)||cell.is(0, 1, 1))
			return Shape.block();
		if(cell.z==2)
			return Shape.box(0, 0, .1875, cell.x==2?.875: 1, .8125, 1);
		if(cell.is(2, 1, 0))
			return Shape.box(0, 0, .25, .875, .3125, 1);
		return Shape.box(0, 0, 0, 1, .125, 1);
	}
}
