package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;

/** How comparators read a tank or a silo: the block in the middle shows how full all of it is, the outer blocks only their own layer */
class LayeredComparator
{
	static final Cell MIDDLE = new Cell(1, 0, 1);

	static Cell[] getCells(int layers)
	{
		List<Cell> cells = new ArrayList<Cell>();
		cells.add(MIDDLE);
		for(int layer=0; layer<layers; layer++)
			for(int i=0; i<9; i++)
				if(i!=4)
					cells.add(new Cell(i%3, layer, i/3));
		return cells.toArray(new Cell[cells.size()]);
	}
	static int getValue(Cell cell, int layers, double fill)
	{
		if(cell.equals(MIDDLE))
			return (int)(15*fill);
		return (int)Math.max(0, Math.min(15, 15*(fill*layers-cell.y)));
	}
	/** Where things go when there is a signal: to all sides of the block in the middle but the upper one */
	static final Face[] OUTPUTS = {Face.FRONT, Face.LEFT, Face.BACK, Face.RIGHT, Face.DOWN};
}
