package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** The canonical shapes of the Resonanz Observer */
public class ChunkLoaderShapes implements Shape.Getter
{
	@Override
	public Shape get(Cell cell, boolean selection)
	{
		int x = cell.x, y = cell.y, z = cell.z;
		if(y==0)
			return Shape.block();
		Shape base = Shape.box(x==0?.5: 0, 0, z==0?.5: 0, x==2?.5: 1, y==4?.5: 1, z==2?.5: 1);
		boolean isCorner = x!=1&&z!=1;
		if(y==1&&!isCorner)
		{
			//Item hatch and redstone panel, printer, power plug
			if(x==0||z==2)
				return Shape.block();
			if(z==0)
				return Shape.or(base, Shape.box(0, .6875, .25, 1, 1, .5));
			return x==2?Shape.or(base, Shape.box(.5, .25, .25, 1, .75, .75)): base;
		}
		double width = y==1?.25: .375;
		double minX = x==2?1-width: 0, maxX = x==0?width: 1;
		double minZ = z==2?1-width: 0, maxZ = z==0?width: 1;
		double minY = y==4?1-width: 0, maxY = y==2?width: 1;
		boolean hasFrame = y==2||y==4;
		return Shape.or(base,
				isCorner?Shape.box(minX, 0, minZ, maxX, 1, maxZ): Shape.empty(),
				hasFrame&&x!=1?Shape.box(minX, minY, 0, maxX, maxY, 1): Shape.empty(),
				hasFrame&&z!=1?Shape.box(0, minY, minZ, 1, maxY, maxZ): Shape.empty());
	}
}
