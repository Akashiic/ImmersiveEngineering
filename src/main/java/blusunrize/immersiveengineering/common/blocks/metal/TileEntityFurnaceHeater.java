package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.tool.ExternalHeaterHandler;
import blusunrize.immersiveengineering.api.tool.ExternalHeaterHandler.HeatableAdapter;
import blusunrize.immersiveengineering.api.tool.ExternalHeaterHandler.IExternalHeatable;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;

/** Heats furnaces on all sides; the energy comes in from the side it faces */
public class TileEntityFurnaceHeater extends TileEntityDevice implements IEnergyReceiver
{
	public final EnergyStorage energyStorage = new EnergyStorage(32000,
			Math.max(256, Math.max(Config.getInt("heater_consumption"), Config.getInt("heater_speedupConsumption"))));

	@Override
	@SuppressWarnings("unchecked")
	public void updateEntity()
	{
		if(worldObj.isRemote)
			return;
		boolean before = isActive();
		boolean redstone = isPowered();
		boolean active = before && redstone;
		if(energyStorage.getEnergyStored()>3200 || before)
			for(int side=0; side<6; side++)
			{
				TileEntity tile = getNeighbour(side);
				int consumed = 0;
				if(tile instanceof IExternalHeatable)
					consumed = ((IExternalHeatable)tile).doHeatTick(energyStorage.getEnergyStored(), redstone);
				else if(tile!=null)
				{
					HeatableAdapter<TileEntity> adapter = ExternalHeaterHandler.getHeatableAdapter(tile.getClass());
					if(adapter!=null)
						consumed = adapter.doHeatTick(tile, energyStorage.getEnergyStored(), redstone);
				}
				if(consumed>0)
				{
					energyStorage.extractEnergy(consumed, false);
					active = true;
				}
			}
		if(active!=before)
		{
			setActive(active);
			markDirty();
		}
	}
	@Override
	public boolean useHammer(EntityPlayer player, int side)
	{
		if(!worldObj.isRemote)
			setFacing(side);
		return true;
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return true;
	}

	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return from.ordinal()==getFacing();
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
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		energyStorage.writeToNBT(nbt);
	}
}
