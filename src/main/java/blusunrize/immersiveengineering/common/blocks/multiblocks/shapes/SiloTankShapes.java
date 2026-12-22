package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

/** Round on top, and on legs */
public class SiloTankShapes implements Shape.Getter
{
	private final int height;
	private final boolean legsInCorners;

	/** @param height the layer of the roof */
	public SiloTankShapes(int height, boolean legsInCorners)
	{
		this.height = height;
		this.legsInCorners = legsInCorners;
	}

	@Override
	public Shape get(Cell cell, boolean selection)
	{
		int x = cell.x, z = cell.z;
		if(x==1&&z==1||cell.y>0&&cell.y<height)
			return Shape.block();
		if(cell.y==height)
			return Shape.or(Shape.box(0, 0, 0, 1, .5, 1), Shape.box(x==0?.5: 0, 0, z==0?.5: 0, x==2?.5: 1, 1, z==2?.5: 1));
		if(legsInCorners)
			return Shape.box(x==2?.75: 0, 0, z==2?.75: 0, x==0?.25: 1, 1, z==0?.25: 1);
		return Shape.box(.375, 0, .375, .625, 1, .625);
	}
}
