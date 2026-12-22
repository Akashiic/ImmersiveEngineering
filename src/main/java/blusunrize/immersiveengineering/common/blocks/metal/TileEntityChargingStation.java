package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;

import cofh.api.energy.IEnergyContainerItem;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityInventoryDevice;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;

/** Fills the item in it with energy that comes in from below and behind */
public class TileEntityChargingStation extends TileEntityInventoryDevice implements IEnergyReceiver
{
	private final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(32000);
	/** Whether there is enough energy; once it was empty, it has to fill up first */
	private boolean charging = true;
	private int comparatorOutput = 0;

	public TileEntityChargingStation()
	{
		super(1);
		inventory.stackLimit(1).filter(0, 0, stack -> stack.getItem() instanceof IEnergyContainerItem);
	}

	public ItemStack getItem()
	{
		return inventory.stacks[0];
	}
	private float getCharge()
	{
		if(getItem()==null)
			return 0;
		IEnergyContainerItem item = (IEnergyContainerItem)getItem().getItem();
		int max = item.getMaxEnergyStored(getItem());
		return max>0?item.getEnergyStored(getItem())/(float)max: 0;
	}
	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
		{
			if(getItem()!=null && charging)
				showCharge(getCharge());
			return;
		}
		energyStorage.updateAverage();
		if(getItem()!=null)
			charge((IEnergyContainerItem)getItem().getItem());
		if(isTurnOf(32))
		{
			int output = (int)(15*getCharge());
			if(output!=comparatorOutput)
			{
				comparatorOutput = output;
				worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
				worldObj.func_147453_f(xCoord, yCoord, zCoord, getBlockType());
			}
		}
	}
	private void charge(IEnergyContainerItem item)
	{
		if(!charging)
		{
			if(energyStorage.getEnergyStored()>=energyStorage.getMaxEnergyStored()*.95)
			{
				charging = true;
				sendUpdate();
			}
			return;
		}
		if(energyStorage.getEnergyStored()==0)
		{
			charging = false;
			sendUpdate();
			return;
		}
		long stored = item.getEnergyStored(getItem());
		int max = item.getMaxEnergyStored(getItem());
		int space = (int)(max-stored);
		if(space<=0)
			return;
		long before = 10*stored/max;
		int insert = Math.min(space, Math.max(energyStorage.getAverageInsertion(), Config.getInt("charger_consumption")));
		int accepted = Math.min(item.receiveEnergy(getItem(), insert, true), energyStorage.extractEnergy(insert, true));
		accepted = energyStorage.extractEnergy(accepted, false);
		if(accepted>0)
			stored += item.receiveEnergy(getItem(), accepted, false);
		if(before!=10*stored/max)
			sendUpdate();
	}
	/** Three lamps in front, from red to green */
	private void showCharge(float charge)
	{
		int facing = getFacing();
		long time = worldObj.getTotalWorldTime()%12;
		for(int i=0; i<3; i++)
			if(charge>=1 || time>=i*4 && time<=i*4+2)
			{
				double shift = .1875*(i-1);
				double x = xCoord+.5+(facing==4?-.46875: facing==5?.46875: facing==2?-shift: shift);
				double z = zCoord+.5+(facing==2?-.46875: facing==3?.46875: facing==5?-shift: shift);
				ImmersiveEngineering.proxy.spawnRedstoneFX(worldObj, x, yCoord+.25, z, 0, 0, 0, .5f, 1-charge, charge, 0);
			}
	}
	@Override
	public int getComparatorSignal()
	{
		return comparatorOutput;
	}

	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		ItemStack held = player.getCurrentEquippedItem(), stored = getItem();
		boolean canCharge = held!=null && isItemValidForSlot(0, held);
		if(!canCharge && stored==null)
			return false;
		if(worldObj.isRemote)
			return true;
		if(canCharge)
		{
			setInventorySlotContents(0, held.copy());
			player.setCurrentItemOrArmor(0, stored);
		}
		else
		{
			player.entityDropItem(stored.copy(), .5f);
			setInventorySlotContents(0, null);
		}
		return true;
	}
	@Override
	protected void onInventoryChanged()
	{
		sendUpdate();
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(getFacing()>=4?box(0, 0, .125, 1, 1, .875): box(.125, 0, 0, .875, 1, 1));
	}

	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return from==ForgeDirection.DOWN || from.ordinal()==(getFacing()^1);
	}
	@Override
	public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		return worldObj.isRemote || !canConnectEnergy(from)?0: energyStorage.receiveEnergy(amount, simulate);
	}
	@Override
	public int getEnergyStored(ForgeDirection from)
	{
		return energyStorage.getEnergyStored();
	}
	@Override
	public int getMaxEnergyStored(ForgeDirection from)
	{
		return energyStorage.getMaxEnergyStored();
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		energyStorage.readFromNBT(nbt);
		charging = nbt.getBoolean("charging");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		energyStorage.writeToNBT(nbt);
		nbt.setBoolean("charging", charging);
	}
}
