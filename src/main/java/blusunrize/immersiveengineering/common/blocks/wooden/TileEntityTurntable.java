package blusunrize.immersiveengineering.common.blocks.wooden;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;

/** Turns the block in front of it when a side gets a redstone signal */
public class TileEntityTurntable extends TileEntityDevice
{
	private static final int[] INDICES = {0, 2, 1, 3, 1};
	/** How many quarters each side turns the block by, clockwise */
	private int[] quarters = {1, 1, 1, 1};
	private boolean[] redstone = new boolean[4];

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public void onNeighbourChange()
	{
		if(worldObj.isRemote)
			return;
		for(int side=0; side<6; side++)
			if(side>>1!=getFacing()>>1)
			{
				boolean powered = getRedstoneInput(side)>0;
				int index = getIndex(side);
				if(powered==redstone[index])
					continue;
				redstone[index] = powered;
				markDirty();
				if(powered)
				{
					ForgeDirection dir = getDirection();
					turnBlock(worldObj, xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ, quarters[index]);
				}
			}
	}
	/** Turns it around its vertical axis */
	private static void turnBlock(World world, int x, int y, int z, int quarters)
	{
		Block block = world.getBlock(x, y, z);
		//Half of a double chest can not turn alone
		if(block.isAir(world, x, y, z) || block instanceof BlockChest && isDoubleChest(world, x, y, z, block))
			return;
		for(int i=0; i<quarters; i++)
			block.rotateBlock(world, x, y, z, ForgeDirection.UP);
	}
	private static boolean isDoubleChest(World world, int x, int y, int z, Block chest)
	{
		return world.getBlock(x-1, y, z)==chest || world.getBlock(x+1, y, z)==chest || world.getBlock(x, y, z-1)==chest || world.getBlock(x, y, z+1)==chest;
	}
	/** Numbers the four sides around the front */
	private int getIndex(int side)
	{
		int facing = getFacing(), index = side;
		if(facing<index)
			index -= 2;
		if(index>=2 && (facing&1)==1!=(facing>>1==1))
			index++;
		return INDICES[index];
	}
	/** @return how many quarters a signal at a side turns the block by, or 0 for the front and the back */
	public int getQuarters(int side)
	{
		return side>>1==getFacing()>>1?0: quarters[getIndex(side)];
	}

	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return !player.isSneaking();
	}
	@Override
	public boolean useHammer(EntityPlayer player, int side)
	{
		if(!player.isSneaking() || side>>1==getFacing()>>1)
			return false;
		if(!worldObj.isRemote)
		{
			int index = getIndex(side);
			quarters[index] = quarters[index]%3+1;
			markDirty();
			sendUpdate();
		}
		return true;
	}
	/** Keeps the settings at their places when it is tipped over */
	@Override
	public void afterRotation(int old, int facing)
	{
		boolean toVertical = facing<2;
		if(old<2==toVertical)
			return;
		int horizontal = toVertical?old: facing;
		int offset = horizontal<4?((facing&1)==(old&1)?2: 0): ((horizontal&1)==1)==toVertical?3: 1;
		int[] oldQuarters = quarters.clone();
		boolean[] oldRedstone = redstone.clone();
		for(int i=0; i<4; i++)
		{
			quarters[i] = oldQuarters[(i+offset)%4];
			redstone[i] = oldRedstone[(i+offset)%4];
		}
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return side>>1!=getFacing()>>1;
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		for(int i=0; i<4; i++)
		{
			quarters[i] = Math.max(1, nbt.getByte("quarters")>>2*i&3);
			redstone[i] = (nbt.getByte("redstone")&1<<i)!=0;
		}
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		int turns = 0, signals = 0;
		for(int i=0; i<4; i++)
		{
			turns |= quarters[i]<<2*i;
			if(redstone[i])
				signals |= 1<<i;
		}
		nbt.setByte("quarters", (byte)turns);
		nbt.setByte("redstone", (byte)signals);
	}
}
