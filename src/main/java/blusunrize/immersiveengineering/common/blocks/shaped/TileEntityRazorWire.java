package blusunrize.immersiveengineering.common.blocks.shaped;

import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.EnergyConnector;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import net.minecraft.util.ResourceLocation;
import java.util.Collections;
import java.util.Collection;
import blusunrize.immersiveengineering.common.blocks.TileEntityImmersiveConnectable;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityRazorWire extends TileEntityImmersiveConnectable implements EnergyConnector
{
	@Override
	public int getFacing()
	{
		return getBlockMetadata()+2;
	}
	private boolean isGround(int y)
	{
		return worldObj.getBlock(xCoord, y-1, zCoord).isSideSolid(worldObj, xCoord, y-1, zCoord, ForgeDirection.UP);
	}
	public boolean isOnGround()
	{
		return isGround(yCoord);
	}
	public boolean isStacked()
	{
		return worldObj.getTileEntity(xCoord, yCoord-1, zCoord) instanceof TileEntityRazorWire && isGround(yCoord-1);
	}
	/** Whether a wooden support ends the wire on that side */
	public boolean hasSupport(boolean left)
	{
		int side = BlockIEShaped.clockwise(getFacing());
		if(!left)
			side = BlockIEShaped.opposite(side);
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		int x = xCoord-dir.offsetX, z = zCoord-dir.offsetZ;
		if(!worldObj.blockExists(x, yCoord, z))
			return true;
		return !(worldObj.getTileEntity(x, yCoord, z) instanceof TileEntityRazorWire) && !worldObj.getBlock(x, yCoord, z).isSideSolid(worldObj, x, yCoord, z, dir);
	}

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z)
	{
		return oldBlock!=newBlock;
	}

	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return WireType.LV_CATEGORY.equals(cableType.getCategory()) && isFree(0);
	}
	@Override
	public Collection<ResourceLocation> getRequestedHandlers()
	{
		return Collections.singleton(EnergyTransferHandler.ID);
	}
	@Override
	public boolean isSource(ConnectionPoint point)
	{
		return false;
	}
	@Override
	public boolean isSink(ConnectionPoint point)
	{
		return true;
	}
	@Override
	public int getRequestedEnergy()
	{
		return 64;
	}
	/** Shocks everything that is in this wire and in as many beside it as the energy reaches */
	@Override
	public void insertEnergy(int amount)
	{
		if(amount<=0)
			return;
		int reach = amount/8;
		boolean alongX = getFacing()<4;
		int before = 0, after = 0;
		while(before<reach && isWire(alongX, -before-1))
			before++;
		while(after<reach && isWire(alongX, after+1))
			after++;
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(xCoord-(alongX?before: 0), yCoord, zCoord-(alongX?0: before), xCoord+1+(alongX?after: 0), yCoord+1, zCoord+1+(alongX?0: after));
		for(Object entity : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box))
			((EntityLivingBase)entity).attackEntityFrom(IEDamageSources.causeRazorShockDamage(), 2);
	}
	private boolean isWire(boolean alongX, int offset)
	{
		int x = xCoord+(alongX?offset: 0), z = zCoord+(alongX?0: offset);
		return worldObj.blockExists(x, yCoord, z) && worldObj.getTileEntity(x, yCoord, z) instanceof TileEntityRazorWire;
	}

	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		int dx = other.getX()-xCoord, dy = other.getY()-yCoord, dz = other.getZ()-zCoord;
		int facing = getFacing();
		boolean facesX = facing>=4;
		boolean supportLeft = hasSupport(true), supportRight = hasSupport(false);
		if(!isOnGround() || !(supportLeft||supportRight))
		{
			if(dy>0)
				return Vec3.createVectorHelper(facesX?.5: dx<0?.40625: .59375, .9375, !facesX?.5: dz<0?.40625: .59375);
			int right = BlockIEShaped.clockwise(facing);
			boolean toRight = ((right&1)==1)==((facesX?dz: dx)>=0);
			int step = (facing&1)==1?1: -1;
			double depth = .5+(toRight?0: step*.1875);
			return Vec3.createVectorHelper(facesX?depth: dx<0?0: 1, .046875, !facesX?depth: dz<0?0: 1);
		}
		boolean supportNegative = facing==2||facing==5?supportLeft: supportRight;
		return Vec3.createVectorHelper(facesX?.5: dx<0&&supportNegative?.125: .875, .9375, !facesX?.5: dz<0&&supportNegative?.125: .875);
	}
}
