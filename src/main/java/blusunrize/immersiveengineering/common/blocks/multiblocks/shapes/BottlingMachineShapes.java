package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the bottling machine */
public class BottlingMachineShapes implements Shape.Getter
{
	@Override
	public Shape get(Cell cell, boolean selection)
	{
		if(cell.is(1, 0, 0))
			return Shape.box(0, 0, 0, 1, .5, 1);
		if(cell.y==0||cell.is(2, 1, 0))
			return Shape.block();
		if(cell.z==1&&cell.y==1)
			return Shape.box(0, 0, 0, 1, .125, 1);
		if(cell.is(1, 1, 0))
			return Shape.box(.0625, 0, .0625, .9375, 1, .9375);
		if(cell.is(1, 2, 1))
			return Shape.box(.21875, -.4375, 0, .78125, .5625, .78125);
		if(cell.is(1, 2, 0))
			return Shape.box(.125, -1, .8125, .875, .25, 1);
		return Shape.block();
	}
}
