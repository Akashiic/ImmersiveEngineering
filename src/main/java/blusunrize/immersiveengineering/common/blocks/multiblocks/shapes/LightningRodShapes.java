package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

public class LightningRodShapes implements Shape.Getter
{
	@Override
	public Shape get(Cell cell, boolean selection)
	{
		int x = cell.x, y = cell.y, z = cell.z;
		if(cell.is(1, 2, 1))
			return Shape.box(-.125, 0, -.125, 1.125, 1, 1.125);
		if(x==1&&z==1||y<2&&(x+z)%2==1)
			return Shape.block();
		if(y==0)
			return Shape.box(0, 0, 0, 1, .5, 1);
		if(y==1)
			return Shape.box(x==0?.5625: .1875, -.5, z==0?.5625: .1875, x==2?.4375: .8125, 1.25, z==2?.4375: .8125);
		return Shape.box(x==0?.375: 0, .25, z==0?.375: 0, x==2?.625: 1, .75, z==2?.625: 1);
	}
}
