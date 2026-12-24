package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the assembler */
public class AssemblerShapes implements Shape.Getter
{
	@Override
	public Shape get(Cell cell, boolean selection)
	{
		if(cell.y==0||cell.y==1&&cell.x==1||cell.is(1, 2, 1))
			return Shape.block();
		return Shape.box(cell.x==0?.1875: 0, 0, cell.z==0?.25: 0, cell.x==2?.8125: 1, 1, cell.z==2?.75: 1);
	}
}
