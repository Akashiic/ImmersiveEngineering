package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;

/** Is active without a redstone signal */
public class TileEntityRedstoneBreaker extends TileEntityBreakerSwitch
{
	@Override
	public boolean canUpdate()
	{
		return true;
	}
	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
			return;
		boolean powered = getMaxRedstoneInput()>0;
		if(powered==isActive())
		{
			setActive(!powered);
			updateConductivity();
		}
	}
	@Override
	protected boolean canTakeHV()
	{
		return true;
	}
	@Override
	public boolean allowEnergyToPass()
	{
		return isActive()^inverted;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(transform(getTurn(getFacing(), rotation), box(0, .125, 0, 1, .875, 1)));
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		return getConnectionOffset(here.index==0?.125: .875, 1);
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return false;
	}
	@Override
	public int getWeakPower(int side)
	{
		return 0;
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return false;
	}
}
