package blusunrize.immersiveengineering.common.blocks.multiblocks.shapes;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Shape;

public class ArcFurnaceShapes implements Shape.Getter
{
	@Override
	public Shape get(Cell cell, boolean selection)
	{
		int x = cell.x, y = cell.y, z = cell.z;
		if(cell.is(0, 0, 4))
			return Shape.or(Shape.box(0, 0, 0, 1, .5, 1), Shape.box(.125, .5, .625, .25, 1, .875), Shape.box(.75, .5, .625, .875, 1, .875));
		if(y==1&&z==0&&x>0&&x<4)
			return Shape.or(Shape.box(0, 0, .25, 1, 1, 1), Shape.box(.25, .25, 0, .75, .75, .25));
		if(x%4==0&&z<3)
			return getSide(cell);
		if(cell.isAnyOf(new Cell(3, 0, 4), new Cell(1, 0, 4)))
			return Shape.box(0, 0, 0, 1, .5, .5625);
		if(y==0&&z>0&&!cell.is(2, 0, 4))
			return Shape.box(0, 0, 0, 1, .5, 1);
		if(cell.is(0, 1, 4))
			return Shape.box(0, 0, .5, 1, 1, 1);
		if(y==1&&x>0&&x<4&&z>0&&z<3)
		{
			double back = z==2?.875: 0;
			return x==2?Shape.box(0, .5, back, 1, 1, back+1): Shape.box(.125, .5, back+.125, 1, 1, back+.875).flipped(false, x==3);
		}
		if(cell.is(2, 3, 0))
			return Shape.box(0, 0, .375, 1, 1, .625);
		if(cell.is(2, 4, 0))
			return Shape.box(0, 0, .3125, 1, .9375, 1);
		if(cell.is(2, 4, 1))
			return Shape.box(0, .625, 0, 1, .9375, 1);
		if(cell.is(2, 4, 2))
			return Shape.box(0, 0, 0, 1, .9375, .875);
		if((x==1||x==3)&&(y==2&&z==4||y>2&&z==0))
			return Shape.box(.5, 0, 0, 1, 1, 1).flipped(false, x==3);
		return Shape.block();
	}
	/** The wall with the pipes on it */
	private static Shape getSide(Cell cell)
	{
		int y = cell.y;
		int move = 2-cell.z;
		Shape wall = Shape.box(.5, y==0?.5: 0, 0, 1, 1, 1);
		if(y==0)
			wall = Shape.or(Shape.box(0, 0, 0, 1, .5, 1), wall,
					Shape.box(.125, .6875, move-1.625, .375, .9375, move+.625),
					Shape.box(.375, .6875, move+.375, .5, .9375, move+.625),
					Shape.box(.375, .6875, move-1.625, .5, .9375, move-1.375));
		else if(y==1)
		{
			double up = cell.x==0?.6875: 0;
			wall = Shape.or(wall,
					Shape.box(.125, .125, move-1.625, .375, .375, move+.625),
					Shape.box(.375, .125+up, move+.375, .5, .375+up, move+.625),
					Shape.box(.375, .125, move-1.625, .5, .375, move-1.375));
			if(cell.x==0)
				wall = Shape.or(wall, Shape.box(.125, .375, move+.375, .375, 1.0625, move+.625));
		}
		else if(y==2&&cell.z==2)
			wall = Shape.or(wall, Shape.box(.375, .25, .25, .5, .75, .75));
		return wall.flipped(false, cell.x==4);
	}
}
