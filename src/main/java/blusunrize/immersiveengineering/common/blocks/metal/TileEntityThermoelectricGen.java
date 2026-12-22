package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.IEnergyConnection;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.IFluidBlock;
import blusunrize.immersiveengineering.api.energy.ThermoelectricHandler;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;

/** Makes energy from different temperatures on opposite sides */
public class TileEntityThermoelectricGen extends TileEntityDevice implements IEnergyConnection
{
	private int energyOutput = -1;

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
			return;
		if(isTurnOf(1024))
			recalculateEnergyOutput();
		int left = energyOutput;
		for(int side=0; side<6 && left>0; side++)
			left -= sendEnergy(side, left);
	}
	@Override
	public void onNeighbourChange()
	{
		if(!worldObj.isRemote)
			recalculateEnergyOutput();
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		onNeighbourChange();
	}
	private void recalculateEnergyOutput()
	{
		int energy = 0;
		for(int side=0; side<6; side+=2)
		{
			int first = getTemperature(side), second = getTemperature(side+1);
			if(first>-1 && second>-1)
				energy += (int)(Math.sqrt(Math.abs(first-second))/2*Config.getDouble("thermoelectric_output"));
		}
		energyOutput = energy==0?-1: energy;
	}
	private int getTemperature(int side)
	{
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		int x = xCoord+dir.offsetX, y = yCoord+dir.offsetY, z = zCoord+dir.offsetZ;
		if(!worldObj.blockExists(x, y, z) || worldObj.isAirBlock(x, y, z))
			return -1;
		Block block = worldObj.getBlock(x, y, z);
		Fluid fluid = block==Blocks.flowing_water?FluidRegistry.WATER: block==Blocks.flowing_lava?FluidRegistry.LAVA:
				block instanceof IFluidBlock?((IFluidBlock)block).getFluid(): FluidRegistry.lookupFluidForBlock(block);
		return fluid!=null?fluid.getTemperature(worldObj, x, y, z): ThermoelectricHandler.getTemperature(block, worldObj.getBlockMetadata(x, y, z));
	}
	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return true;
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		energyOutput = nbt.getInteger("energyOutput");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setInteger("energyOutput", energyOutput);
	}
}
