package blusunrize.immersiveengineering.common.blocks.wooden;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.devices.BlockDevice;
import blusunrize.immersiveengineering.common.blocks.devices.Placement;

/** A wheel of 21 blocks around its axle */
public class BlockWatermill extends BlockDevice
{
	/** To the side and up, as seen along the axle; the first is the axle itself */
	private static final List<int[]> PARTS = new ArrayList<int[]>();
	static
	{
		PARTS.add(new int[]{0, 0});
		for(int h=-2; h<=2; h++)
			for(int w=-2; w<=2; w++)
				if((Math.abs(h)<2||Math.abs(w)<2) && (h!=0||w!=0))
					PARTS.add(new int[]{w, h});
	}

	public BlockWatermill()
	{
		super("watermill", "watermill", Material.wood, soundTypeWood, 2, 5, TileEntityWatermill::new, Placement.WALL_OR_TO_PLAYER);
		setFlammable(true);
		setParts(PARTS.size());
	}
	@Override
	public int[] getPartOffset(int facing, int part)
	{
		int[] offset = PARTS.get(part>=0&&part<PARTS.size()?part: 0);
		return new int[]{facing>=4?0: offset[0], offset[1], facing>=4?offset[0]: 0};
	}
	@Override
	public boolean canPlacePart(World world, int x, int y, int z)
	{
		return super.canPlacePart(world, x, y, z) && world.checkNoEntityCollision(AxisAlignedBB.getBoundingBox(x, y, z, x+1, y+1, z+1));
	}
}
