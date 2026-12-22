package blusunrize.immersiveengineering.common.blocks.wooden;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.devices.BlockDevice;
import blusunrize.immersiveengineering.common.blocks.devices.Placement;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;

/** A table of two blocks, the second one is on the right of the first for those who stand in front of it */
public class BlockDesk extends BlockDevice
{
	public BlockDesk(String name, String canonId, Supplier<? extends TileEntityDevice> tile)
	{
		super(name, canonId, Material.wood, soundTypeWood, 2, 5, tile, Placement.LOOKED_AT);
		setFlammable(true);
		setParts(2);
	}
	@Override
	public int[] getPartOffset(int facing, int part)
	{
		ForgeDirection dir = ForgeDirection.getOrientation(clockwise(facing));
		return new int[]{part*dir.offsetX, 0, part*dir.offsetZ};
	}
	/** It reaches to the half of the block that was clicked, or to the other if there is no space */
	@Override
	public int[] getOrigin(World world, int x, int y, int z, int facing, float hitX, float hitZ)
	{
		ForgeDirection other = facing>=4?(hitZ<.5?ForgeDirection.NORTH: ForgeDirection.SOUTH): hitX<.5?ForgeDirection.WEST: ForgeDirection.EAST;
		if(!world.getBlock(x+other.offsetX, y, z+other.offsetZ).isReplaceable(world, x+other.offsetX, y, z+other.offsetZ))
			other = other.getOpposite();
		if(other.ordinal()==clockwise(facing))
			return new int[]{x, y, z};
		return new int[]{x+other.offsetX, y, z+other.offsetZ};
	}
	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		double left = tile==null || tile.dummy==0?.0625: 0;
		boxes.add(box(0, .8125, 0, 1, 1, 1));
		boxes.add(turn(box(left, 0, .0625, left+.9375, .8125, .9375), meta&7));
	}
	@Override
	public String getLook(IBlockAccess world, int x, int y, int z)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		return tile==null?null: canonId+"[facing="+SIDES[tile.getFacing()]+"]@"+tile.dummy+",0,0";
	}
}
