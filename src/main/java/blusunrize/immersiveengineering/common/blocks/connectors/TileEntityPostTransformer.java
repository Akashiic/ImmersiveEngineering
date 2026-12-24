package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.IPostBlock;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;

/** The transformer that hangs on a post, which it faces */
public class TileEntityPostTransformer extends TileEntityAbstractTransformer
{
	@Override
	public ConnectionPoint getTargetedPoint(TargetingInfo target, ChunkCoordinates offset)
	{
		return getPoint(target.hitY>=.5?RIGHT: LEFT);
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		Vec3 offset = getOffset(here.index==RIGHT?-.4375: .0625);
		offset.yCoord = here.index==RIGHT?1.4375: .25;
		return offset;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(turn(box(.25, 0, -.375, .75, 1, .3125), getFacing()));
	}

	/** @return the side with a post, the current one if possible, or -1 */
	public static int findPost(IBlockAccess world, int x, int y, int z, int preferred)
	{
		int found = -1;
		for(int side : new int[]{3, 4, 2, 5})
		{
			ForgeDirection dir = ForgeDirection.getOrientation(side);
			if(isAttachablePost(world, x+dir.offsetX, y, z+dir.offsetZ))
			{
				found = side;
				if(side==preferred)
					break;
			}
		}
		return found;
	}
	public static boolean isAttachablePost(IBlockAccess world, int x, int y, int z)
	{
		Block block = world.getBlock(x, y, z);
		return block instanceof IPostBlock && ((IPostBlock)block).canConnectTransformer(world, x, y, z);
	}
	@Override
	public void onNeighbourChange()
	{
		if(worldObj.isRemote)
			return;
		int side = findPost(worldObj, xCoord, yCoord, zCoord, getFacing());
		if(side<0)
		{
			getBlockType().dropBlockAsItem(worldObj, xCoord, yCoord, zCoord, getBlockMetadata(), 0);
			worldObj.setBlockToAir(xCoord, yCoord, zCoord);
		}
		else if(side!=getFacing())
		{
			setFacing(side);
			updateWireEnds();
		}
	}
}
