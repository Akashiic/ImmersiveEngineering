package blusunrize.immersiveengineering.common.blocks.shaped;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

/** Keeps the canonical block properties that do not fit in the metadata */
public class TileEntityShaped extends TileEntityIEBase implements IBlockOverlayText
{
	/** A colour, an icon or a light level */
	public int value;
	/** Whether a lamp is inverted, or a sign glows */
	public boolean flag;

	public static TileEntityShaped get(net.minecraft.world.IBlockAccess world, int x, int y, int z)
	{
		net.minecraft.tileentity.TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TileEntityShaped?(TileEntityShaped)tile: null;
	}

	/** Changes the values, lights the surroundings anew and tells everyone who sees it */
	public void set(int value, boolean flag)
	{
		this.value = value;
		this.flag = flag;
		this.markDirty();
		worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		worldObj.func_147451_t(xCoord, yCoord, zCoord);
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
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		boolean changed = value!=nbt.getByte("value")||flag!=nbt.getBoolean("flag");
		value = nbt.getByte("value");
		flag = nbt.getBoolean("flag");
		if(descPacket && changed && worldObj!=null)
		{
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
			worldObj.func_147451_t(xCoord, yCoord, zCoord);
		}
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		nbt.setByte("value", (byte)value);
		nbt.setBoolean("flag", flag);
	}

	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		if(getBlockType() instanceof BlockLantern && Utils.isScrewdriver(player.getCurrentEquippedItem()))
			return new String[]{StatCollector.translateToLocalFormatted(Lib.CHAT_INFO+"light_level", value)};
		return null;
	}
	@Override
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}
}
