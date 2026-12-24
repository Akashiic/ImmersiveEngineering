package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;

/** Stands beside an improved blast furnace, which tells it when to work. The energy comes in from above. */
public class TileEntityBlastFurnacePreheater extends TileEntityDevice implements IEnergyReceiver
{
	public static final int ANGLE_PER_TICK = 20;
	public boolean active;
	/** The turn of its fan in degrees */
	public float angle = 0;
	private final EnergyStorage energyStorage = new EnergyStorage(8000);

	/** @return how many ticks the furnace gains */
	public int doSpeedup()
	{
		TileEntityBlastFurnacePreheater master = getPart(0);
		if(master==null)
			return 0;
		int consumed = Config.getInt("preheater_consumption");
		if(master.energyStorage.extractEnergy(consumed, true)!=consumed)
		{
			turnOff();
			return 0;
		}
		master.setWorking(true);
		master.energyStorage.extractEnergy(consumed, false);
		return 1;
	}
	public void turnOff()
	{
		TileEntityBlastFurnacePreheater master = getPart(0);
		if(master!=null)
			master.setWorking(false);
	}
	private void setWorking(boolean working)
	{
		if(active!=working)
		{
			active = working;
			sendUpdate();
		}
	}

	@Override
	public void updateEntity()
	{
		if(!worldObj.isRemote || dummy>0)
			return;
		if(active)
			angle = (angle+ANGLE_PER_TICK)%180;
		ImmersiveEngineering.proxy.handleTileSound("preheater", this, active, .5f, 1);
	}
	@Override
	public void invalidate()
	{
		super.invalidate();
		if(worldObj.isRemote)
			ImmersiveEngineering.proxy.stopTileSound("preheater", this);
	}
	@Override
	public void onChunkUnload()
	{
		super.onChunkUnload();
		if(worldObj.isRemote)
			ImmersiveEngineering.proxy.stopTileSound("preheater", this);
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]+"]@0,"+dummy+",0";
	}

	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return dummy==2 && from==ForgeDirection.UP && getPart(0)!=null;
	}
	@Override
	public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		return worldObj.isRemote || !canConnectEnergy(from)?0: this.<TileEntityBlastFurnacePreheater>getPart(0).energyStorage.receiveEnergy(amount, simulate);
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
		active = nbt.getBoolean("active");
		if(!descPacket)
			energyStorage.readFromNBT(nbt);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setBoolean("active", active);
		if(!descPacket)
			energyStorage.writeToNBT(nbt);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox()
	{
		return AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord+1, yCoord+3, zCoord+1);
	}
}
