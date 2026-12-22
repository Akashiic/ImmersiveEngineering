package blusunrize.immersiveengineering.common.blocks.wooden;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.BlockFluidBase;
import net.minecraftforge.fluids.IFluidBlock;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.energy.IRotationAcceptor;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.util.Utils;

public class TileEntityWatermill extends TileEntityDevice
{
	/** Where water pushes the paddles, to the side and up. The first eleven are not above the wheel. */
	private static final int[][] PADDLES = {{3, 1}, {3, 0}, {3, -1}, {2, -2}, {1, -3}, {0, -3}, {-1, -3}, {-2, -2}, {-3, -1}, {-3, 0}, {-3, 1},
			{-2, 2}, {-1, 3}, {0, 3}, {1, 3}, {2, 2}};
	private static final int BREASTSHOT_PADDLES = 11;
	private static final int MAX_WHEELS = 3;

	/** In whole turns */
	private double rotation = 0;
	private double speed = 0;
	private double powerOut = 0;
	/** The side with the dynamo, or -1 */
	private int dynamo = -1;
	private boolean updated = false;
	/** When to look at the water again */
	private long nextUpdate = 0;

	@Override
	public void updateEntity()
	{
		if(dummy!=0)
			return;
		rotation = (rotation+speed)%1;
		if(worldObj.isRemote)
		{
			ImmersiveEngineering.proxy.handleTileSound("mill_creaking", this, speed!=0, .5f, 1);
			return;
		}
		IRotationAcceptor acceptor = powerOut>0&&dynamo>=0?getDynamo(dynamo): null;
		if(acceptor!=null)
		{
			acceptor.inputRotation(powerOut, ForgeDirection.getOrientation(dynamo^1));
			if(isTurnOf(1024))
				update(-1);
		}
		if(!updated || worldObj.getTotalWorldTime()>nextUpdate)
			update(-1);
	}
	private IRotationAcceptor getDynamo(int side)
	{
		TileEntity tile = getNeighbour(side);
		return tile instanceof IRotationAcceptor && ((IRotationAcceptor)tile).canAcceptRotation(ForgeDirection.getOrientation(side^1))?(IRotationAcceptor)tile: null;
	}
	private TileEntityWatermill getWheel(int side, int distance)
	{
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		TileEntity tile = Utils.getExistingTileEntity(worldObj, xCoord+distance*dir.offsetX, yCoord, zCoord+distance*dir.offsetZ);
		return tile instanceof TileEntityWatermill && ((TileEntityWatermill)tile).dummy==0?(TileEntityWatermill)tile: null;
	}
	@Override
	public void onNeighbourChange()
	{
		TileEntityWatermill axle = getPart(0);
		if(axle!=null)
			axle.nextUpdate = Math.min(axle.nextUpdate, worldObj.getTotalWorldTime());
	}
	/** @param search the direction in which wheels ask each other for the one with the dynamo, or -1 for both */
	private void update(int search)
	{
		int facing = getFacing();
		dynamo = getDynamo(facing)!=null?facing: getDynamo(facing^1)!=null?facing^1: -1;
		if(dynamo>=0)
			turnWheels(dynamo^1);
		else
			for(int side : search<0?new int[]{facing, facing^1}: new int[]{search})
			{
				TileEntityWatermill wheel = getWheel(side, 1);
				if(wheel!=null)
					wheel.update(side);
			}
		updated = true;
		nextUpdate = Long.MAX_VALUE;
		markDirty();
	}
	/** All wheels in a row turn together with the one at the dynamo */
	private void turnWheels(int step)
	{
		powerOut = 0;
		speed = 0;
		if(!isBlocked())
		{
			int wheels = 1;
			double torque = getTorque();
			for(TileEntityWatermill wheel; wheels<MAX_WHEELS && (wheel = getWheel(step, wheels))!=null && !wheel.isBlocked(); wheels++)
				torque += wheel.getTorque();
			powerOut = Math.abs(torque);
			speed = .00025*torque/wheels;
		}
		sendUpdate();
		boolean blocked = false;
		for(int i=1; i<MAX_WHEELS; i++)
		{
			TileEntityWatermill wheel = getWheel(step, i);
			if(wheel==null)
				continue;
			blocked |= wheel.isBlocked();
			wheel.speed = blocked?0: speed;
			wheel.rotation = blocked?0: rotation;
			wheel.sendUpdate();
		}
	}

	private int getX(int across)
	{
		return getFacing()>=4?xCoord: xCoord+across;
	}
	private int getZ(int across)
	{
		return getFacing()>=4?zCoord+across: zCoord;
	}
	/** @return the side in the plane of the wheel */
	private ForgeDirection getSide(int across, int up)
	{
		return up<0?ForgeDirection.DOWN: up>0?ForgeDirection.UP: getFacing()>=4?(across<0?ForgeDirection.NORTH: ForgeDirection.SOUTH): across<0?ForgeDirection.WEST: ForgeDirection.EAST;
	}
	private boolean isWall(int across, int up, ForgeDirection side)
	{
		int x = getX(across), y = yCoord+up, z = getZ(across);
		Block block = worldObj.getBlock(x, y, z);
		if(block.isAir(worldObj, x, y, z))
			return false;
		return block.isSideSolid(worldObj, x, y, z, side) || block.renderAsNormalBlock() && block.getCollisionBoundingBoxFromPool(worldObj, x, y, z)!=null;
	}
	private boolean isBlocked()
	{
		for(int a=-1; a<=1; a+=2)
		{
			for(int b=-1; b<=1; b+=2)
				if(isWall(2*a, 2*b, getSide(-a, 0)) || isWall(2*a, 2*b, getSide(0, -b)))
					return true;
			for(int b=-1; b<=1; b++)
				if(isWall(3*a, b, getSide(-a, 0)) || isWall(b, 3*a, getSide(0, -a)))
					return true;
		}
		return false;
	}

	/** @return how high the water is in its own block, from 0 to 1 */
	private double getWaterLevel(int across, int up)
	{
		int x = getX(across), y = yCoord+up, z = getZ(across);
		Block block = worldObj.getBlock(x, y, z);
		if(block instanceof BlockLiquid)
		{
			int meta = worldObj.getBlockMetadata(x, y, z);
			return (meta>=8?8: 8-meta)/9d;
		}
		return block instanceof IFluidBlock?Math.abs(((IFluidBlock)block).getFilledPercentage(worldObj, x, y, z)): 0;
	}
	/** @return where the water in a block flows to, or null */
	private Vec3 getFlow(int across, int up)
	{
		int x = getX(across), y = yCoord+up, z = getZ(across);
		Block block = worldObj.getBlock(x, y, z);
		if(block instanceof BlockFluidBase)
			return ((BlockFluidBase)block).getFlowVector(worldObj, x, y, z);
		if(!(block instanceof BlockLiquid))
			return null;
		Vec3 flow = Vec3.createVectorHelper(0, 0, 0);
		block.velocityToAddToEntity(worldObj, x, y, z, null, flow);
		return flow;
	}
	private boolean isSource(int across, int up)
	{
		int x = getX(across), y = yCoord+up, z = getZ(across);
		Block block = worldObj.getBlock(x, y, z);
		return block instanceof BlockLiquid?worldObj.getBlockMetadata(x, y, z)==0: block instanceof IFluidBlock && ((IFluidBlock)block).canDrain(worldObj, x, y, z);
	}
	private boolean isOvershot()
	{
		return getWaterLevel(-1, 3)>0 || getWaterLevel(0, 3)>0 || getWaterLevel(1, 3)>0 || getWaterLevel(-2, 2)>0 || getWaterLevel(2, 2)>0
				|| getWaterLevel(-3, 1)>.8 || getWaterLevel(3, 1)>.8;
	}
	/** @return the torque around the axle, in the direction of the axis */
	private double getTorque()
	{
		boolean overshot = isOvershot(), alongX = getFacing()>=4;
		//Falling water gives the other wheels no torque out of their plane
		double x = 0, y = 0, z = 0;
		for(int i=0; i<(overshot?PADDLES.length: BREASTSHOT_PADDLES); i++)
		{
			int across = PADDLES[i][0], up = PADDLES[i][1];
			Vec3 flow = getFlow(across, up);
			if(flow==null)
				continue;
			double level = getWaterLevel(across, up);
			int px = alongX?0: across, pz = alongX?across: 0;
			x += (up*flow.zCoord-pz*flow.yCoord)*level;
			y += (pz*flow.xCoord-px*flow.zCoord)*level;
			z += (px*flow.yCoord-up*flow.xCoord)*level;
		}
		double torque = alongX?x: z;
		if(!overshot && Math.sqrt(x*x+y*y+z*z)>=3.25)
		{
			torque = (torque+(torque>0?2.9116: -2.9116))*1.35;
			x *= 1.35;
			y *= 1.35;
			z *= 1.35;
			if(alongX)
				x = torque;
			else
				z = torque;
		}
		double length = Math.sqrt(x*x+y*y+z*z);
		return (torque+getResistance(torque, length))*1.25;
	}
	/** Still water slows the wheel down */
	private double getResistance(double torque, double length)
	{
		if(length<.1)
			return 0;
		double resistance = 0;
		for(int[] paddle : PADDLES)
			if(isSource(paddle[0], paddle[1]))
				resistance += 2+.1*length;
		return resistance>length?-.9*torque: torque>0?-resistance: resistance;
	}

	public double getRotation(float partialTicks)
	{
		return rotation+partialTicks*speed;
	}
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return false;
	}
	/** Everything of it turns */
	@Override
	public String getLook(String canonId)
	{
		return null;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox()
	{
		int x = getFacing()>=4?0: 2, z = 2-x;
		return AxisAlignedBB.getBoundingBox(xCoord-x, yCoord-2, zCoord-z, xCoord+1+x, yCoord+3, zCoord+1+z);
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		rotation = nbt.getDouble("rotation");
		speed = nbt.getDouble("speed");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setDouble("rotation", rotation);
		nbt.setDouble("speed", speed);
	}
}
