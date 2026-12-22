package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.EnergyConnector;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.EventHandler;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.ISpawnInterdiction;

/** Hangs or stands; the side it faces is the one without a hook */
public class TileEntityElectricLantern extends TileEntityWired implements ISpawnInterdiction, EnergyConnector
{
	private int energyStorage = 0;

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
			return;
		int draw = Config.getInt("lantern_consumption");
		boolean lit = energyStorage>=draw;
		if(lit)
			energyStorage -= draw;
		if(lit!=isActive())
		{
			setActive(lit);
			checkLight();
		}
	}
	@Override
	public int getLight()
	{
		return isActive()?15: 0;
	}

	@Override
	public double getInterdictionRangeSquared()
	{
		return isActive()?1024: 0;
	}
	@Override
	public void validate()
	{
		super.validate();
		if(!worldObj.isRemote && Config.getBoolean("lantern_spawnPrevent"))
			synchronized(EventHandler.interdictionTiles)
			{
				if(!EventHandler.interdictionTiles.contains(this))
					EventHandler.interdictionTiles.add(this);
			}
	}
	@Override
	public void invalidate()
	{
		stopInterdiction();
		super.invalidate();
	}
	@Override
	public void onChunkUnload()
	{
		stopInterdiction();
		super.onChunkUnload();
	}
	private void stopInterdiction()
	{
		synchronized(EventHandler.interdictionTiles)
		{
			EventHandler.interdictionTiles.remove(this);
		}
	}

	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return WireType.LV_CATEGORY.equals(cableType.getCategory());
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		int dx = other.getX()-xCoord, dz = other.getZ()-zCoord;
		double y = getFacing()==1?.9375: .0625;
		if(Math.abs(dx)>=Math.abs(dz))
			return WireUtils.vec(.5+.25*Integer.signum(dx), y, .5);
		return WireUtils.vec(.5, y, .5+.25*Integer.signum(dz));
	}
	@Override
	public Collection<ResourceLocation> getRequestedHandlers()
	{
		return Collections.singleton(EnergyTransferHandler.ID);
	}
	@Override
	public boolean isSource(ConnectionPoint point)
	{
		return false;
	}
	@Override
	public boolean isSink(ConnectionPoint point)
	{
		return true;
	}
	@Override
	public int getRequestedEnergy()
	{
		return Math.max(0, Config.getInt("lantern_storage")-energyStorage);
	}
	@Override
	public void insertEnergy(int amount)
	{
		energyStorage += amount;
		markDirty();
	}

	@Override
	public boolean useHammer(EntityPlayer player, int side)
	{
		if(!worldObj.isRemote)
		{
			setFacing(getFacing()^1);
			updateWireEnds();
			markDirty();
		}
		return true;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(box(.1875, 0, .1875, .8125, 1, .8125));
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		energyStorage = nbt.getInteger("energyStorage");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		if(!descPacket)
			nbt.setInteger("energyStorage", energyStorage);
	}
}
