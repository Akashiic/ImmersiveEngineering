package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import blusunrize.immersiveengineering.common.util.Lib;

/** Turns a machine on and off with a redstone signal at some of its blocks. A screwdriver inverts it. */
public class RedstoneControl
{
	private final TileEntityMachine machine;
	private final boolean allowComputers;
	public final Cell[] cells;
	private boolean needsSignal;
	/** Computers in control of the machine, and what they want */
	private int computers;
	private boolean computerEnabled = true;

	public RedstoneControl(TileEntityMachine machine, Cell... cells)
	{
		this(machine, false, true, cells);
	}
	public RedstoneControl(TileEntityMachine machine, boolean needsSignal, boolean allowComputers, Cell... cells)
	{
		this.machine = machine;
		this.needsSignal = needsSignal;
		this.allowComputers = allowComputers;
		this.cells = cells;
	}

	public boolean isEnabled()
	{
		if(computers>0&&!computerEnabled)
			return false;
		return needsSignal==(getSignal()>0);
	}
	public int getSignal()
	{
		int signal = 0;
		for(Cell cell : cells)
			signal = Math.max(signal, machine.getRedstoneInput(cell));
		return signal;
	}

	boolean invert(Cell cell, EntityPlayer player)
	{
		if(!cell.isAnyOf(cells))
			return false;
		if(!player.worldObj.isRemote)
		{
			needsSignal = !needsSignal;
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CHAT_INFO+"rsControl."+(needsSignal?"invertedOn": "invertedOff")));
			machine.markDirty();
		}
		return true;
	}

	public boolean allowsComputers()
	{
		return allowComputers;
	}
	public void attachComputer()
	{
		computers++;
	}
	public void detachComputer()
	{
		if(computers>0&&--computers==0)
			computerEnabled = true;
	}
	public boolean isComputerEnabled()
	{
		return computerEnabled;
	}
	public void setComputerEnabled(boolean enabled)
	{
		computerEnabled = enabled;
	}

	public void save(NBTTagCompound nbt)
	{
		nbt.setBoolean("rsEnablesMachine", needsSignal);
	}
	public void load(NBTTagCompound nbt)
	{
		needsSignal = nbt.getBoolean("rsEnablesMachine");
	}
}
