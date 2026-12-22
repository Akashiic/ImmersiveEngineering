package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.AxisAlignedBB;

/** A shape made of boxes from 0 to 1 */
public final class Shape
{
	/** Gives the shapes of the blocks of a multiblock */
	public interface Getter
	{
		/** @param selection true for the shape to look at, false for the one to walk against */
		Shape get(Cell cell, boolean selection);
	}
	public static final Getter FULL = (cell, selection) -> block();

	public final List<AxisAlignedBB> boxes;

	private Shape(List<AxisAlignedBB> boxes)
	{
		this.boxes = boxes;
	}

	public static Shape empty()
	{
		return new Shape(new ArrayList<AxisAlignedBB>());
	}
	public static Shape block()
	{
		return box(0, 0, 0, 1, 1, 1);
	}
	public static Shape box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ)
	{
		Shape shape = empty();
		if(maxX>minX&&maxY>minY&&maxZ>minZ)
			shape.boxes.add(aabb(minX, minY, minZ, maxX, maxY, maxZ));
		return shape;
	}
	public static AxisAlignedBB aabb(double minX, double minY, double minZ, double maxX, double maxY, double maxZ)
	{
		return AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
	}
	public static Shape of(AxisAlignedBB... boxes)
	{
		Shape shape = empty();
		for(AxisAlignedBB box : boxes)
			shape.boxes.add(box);
		return shape;
	}
	public static Shape or(Shape... parts)
	{
		Shape shape = empty();
		for(Shape part : parts)
			shape.boxes.addAll(part.boxes);
		return shape;
	}

	/** Mirrors boxes from front to back and from right to left */
	public static Shape flipped(boolean flipFront, boolean flipRight, AxisAlignedBB... boxes)
	{
		return of(boxes).flipped(flipFront, flipRight);
	}
	public Shape flipped(boolean flipFront, boolean flipRight)
	{
		Shape shape = empty();
		for(AxisAlignedBB box : boxes)
		{
			if(flipRight)
				box = aabb(1-box.maxX, box.minY, box.minZ, 1-box.minX, box.maxY, box.maxZ);
			if(flipFront)
				box = aabb(box.minX, box.minY, 1-box.maxZ, box.maxX, box.maxY, 1-box.minZ);
			shape.boxes.add(box);
		}
		return shape;
	}

	public Shape turned(Orientation orientation)
	{
		Shape shape = empty();
		for(AxisAlignedBB box : boxes)
			shape.boxes.add(orientation.toWorld(box));
		return shape;
	}
}
