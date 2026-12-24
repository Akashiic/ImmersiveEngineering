package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the metal press */
public class MetalPressShapes implements Shape.Getter
{
	@Override
	public Shape get(Cell cell, boolean selection)
	{
		return cell.y==1&&cell.x%2==0?Shape.box(0, 0, 0, 1, .125, 1): Shape.block();
	}
}
