package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.IEnergyConnection;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.energy.IRotationAcceptor;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;

/** Makes energy from the wheel in front of it */
public class TileEntityDynamo extends TileEntityDevice implements IRotationAcceptor, IEnergyConnection
{
	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public boolean canAcceptRotation(ForgeDirection side)
	{
		return side.ordinal()==getFacing();
	}
	@Override
	public void inputRotation(double rotation, ForgeDirection side)
	{
		if(!canAcceptRotation(side))
			return;
		int output = (int)(Config.getDouble("dynamo_output")/3*rotation);
		for(int i=0; i<6 && output>0; i++)
			output -= sendEnergy(i, output);
	}
	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return true;
	}
}
