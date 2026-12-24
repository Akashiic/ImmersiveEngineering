package blusunrize.immersiveengineering.common.blocks.shaped;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.util.Lib;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityStripCurtain extends TileEntityIEBase
{
	public int colour = 0xffffff;
	private int signal = 0;
	private boolean strongSignal = false;

	private boolean isOnCeiling()
	{
		return getBlockMetadata()>=4;
	}
	private AxisAlignedBB getEntityBox()
	{
		AxisAlignedBB box = BlockStripCurtain.getBounds(getBlockMetadata());
		return AxisAlignedBB.getBoundingBox(box.minX, box.minY-.8125, box.minZ, box.maxX, box.maxY, box.maxZ).offset(xCoord, yCoord, zCoord);
	}

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote || worldObj.getTotalWorldTime()%4!=((xCoord^zCoord)&3))
			return;
		boolean touched = !worldObj.getEntitiesWithinAABB(Entity.class, getEntityBox()).isEmpty();
		if(touched && signal==0 && !isOnCeiling())
			setSignal(15);
		else if(!touched && signal!=0)
			setSignal(0);
	}
	public void onTouched(Entity entity)
	{
		if(!worldObj.isRemote && isOnCeiling() && signal==0 && entity.isEntityAlive() && entity.boundingBox.intersectsWith(getEntityBox()))
			setSignal(15);
	}
	private void setSignal(int signal)
	{
		this.signal = signal;
		notifyNeighbors();
	}
	private void notifyNeighbors()
	{
		markDirty();
		worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
		ForgeDirection strong = ForgeDirection.getOrientation(getStrongSide());
		worldObj.notifyBlocksOfNeighborChange(xCoord+strong.offsetX, yCoord+strong.offsetY, zCoord+strong.offsetZ, getBlockType());
	}

	/** The side with the block that the curtain hangs from */
	private int getStrongSide()
	{
		return isOnCeiling()?1: (getBlockMetadata()&3)+2;
	}
	/** @param side the side of the neighbour that gets the signal */
	int getWeakSignal(int side)
	{
		return side==1?0: signal;
	}
	int getStrongSignal(int side)
	{
		return strongSignal && side==BlockIEShaped.opposite(getStrongSide())?signal: 0;
	}
	void toggleStrongSignal(EntityPlayer player)
	{
		strongSignal = !strongSignal;
		MessageStatus.show(player, new ChatComponentTranslation(Lib.CHAT_INFO+"rsControl.strongSignal."+strongSignal));
		notifyNeighbors();
	}

	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z)
	{
		return oldBlock!=newBlock;
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		colour = nbt.getInteger("colour");
		strongSignal = nbt.getBoolean("strongSignal");
		if(descPacket && worldObj!=null)
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		nbt.setInteger("colour", colour);
		nbt.setBoolean("strongSignal", strongSignal);
	}
}
