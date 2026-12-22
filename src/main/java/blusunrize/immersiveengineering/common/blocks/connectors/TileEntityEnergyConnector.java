package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import cofh.api.energy.IEnergyHandler;
import cofh.api.energy.IEnergyReceiver;
import cpw.mods.fml.common.Optional;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.EnergyConnector;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.compat.GregTechHelper;
import blusunrize.immersiveengineering.common.util.compat.IC2Helper;
import blusunrize.immersiveengineering.common.util.compat.ModCompatability;

/** Brings energy from the block it faces to the wires and back. A relay only holds wires. */
@Optional.Interface(iface="ic2.api.energy.tile.IEnergySink", modid="IC2")
public class TileEntityEnergyConnector extends TileEntityWired implements EnergyConnector, IEnergyHandler, ic2.api.energy.tile.IEnergySink
{
	private static final String[] CATEGORIES = {WireType.LV_CATEGORY, WireType.MV_CATEGORY, WireType.HV_CATEGORY};

	/** 0 to 2 for low to high */
	private int voltage;
	private boolean relay;
	private int toNet = 0;
	private int toMachine = 0;
	private int currentTickToMachine = 0;
	private int currentTickToNet = 0;
	private boolean inICNet = false;

	public TileEntityEnergyConnector()
	{
	}
	public TileEntityEnergyConnector(int voltage, boolean relay)
	{
		this.voltage = voltage;
		this.relay = relay;
	}

	private int getRate()
	{
		return Config.getIntArray("wireConnectorInput")[voltage];
	}
	private double getLength()
	{
		return voltage==2?(relay?.875: .75): voltage==1&&!relay?.5625: .5;
	}

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote || relay)
			return;
		if(Lib.IC2 && !inICNet)
		{
			IC2Helper.loadIC2Tile(this);
			inICNet = true;
		}
		int maxOut = Math.min(toMachine, getRate()-currentTickToMachine);
		if(maxOut>0)
		{
			int sent = sendToMachine(maxOut);
			if(sent>0)
			{
				toMachine -= sent;
				markDirty();
			}
		}
		currentTickToMachine = 0;
		currentTickToNet = 0;
	}
	private int sendToMachine(int amount)
	{
		ForgeDirection dir = getDirection();
		int x = xCoord+dir.offsetX, y = yCoord+dir.offsetY, z = zCoord+dir.offsetZ;
		if(!worldObj.blockExists(x, y, z))
			return 0;
		TileEntity tile = worldObj.getTileEntity(x, y, z);
		ForgeDirection side = dir.getOpposite();
		if(tile instanceof IEnergyReceiver)
			return ((IEnergyReceiver)tile).canConnectEnergy(side)?((IEnergyReceiver)tile).receiveEnergy(side, amount, false): 0;
		if(Lib.IC2 && IC2Helper.isAcceptingEnergySink(tile, this, side))
		{
			double left = IC2Helper.injectEnergy(tile, side, ModCompatability.convertRFtoEU(amount, voltage+1), voltage==2?256*256: voltage==1?128*128: 32*32, false);
			return amount-ModCompatability.convertEUtoRF(left);
		}
		if(Lib.GREG && GregTechHelper.gregtech_isValidEnergyOutput(tile))
			return ModCompatability.convertEUtoRF(GregTechHelper.gregtech_outputGTPower(tile, (byte)side.ordinal(), (long)ModCompatability.convertRFtoEU(amount, voltage+1), 1L, false));
		return 0;
	}
	private void leaveICNet()
	{
		if(Lib.IC2 && inICNet)
			IC2Helper.unloadIC2Tile(this);
		inICNet = false;
	}
	@Override
	public void invalidate()
	{
		super.invalidate();
		leaveICNet();
	}
	@Override
	public void onChunkUnload()
	{
		super.onChunkUnload();
		leaveICNet();
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(getConnectorBox(getFacing(), getLength()));
	}
	@Override
	public void onNeighbourChange()
	{
		ForgeDirection dir = getDirection();
		if(worldObj.isRemote || !worldObj.blockExists(xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ)
				|| !worldObj.isAirBlock(xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ))
			return;
		getBlockType().dropBlockAsItem(worldObj, xCoord, yCoord, zCoord, getBlockMetadata(), 0);
		worldObj.setBlockToAir(xCoord, yCoord, zCoord);
	}

	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return CATEGORIES[voltage].equals(cableType.getCategory()) && (relay || isFree(0));
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		return getOffset(getLength()-type.getRenderDiameter()/2-.5);
	}
	@Override
	public Collection<ResourceLocation> getRequestedHandlers()
	{
		return Collections.singleton(EnergyTransferHandler.ID);
	}
	@Override
	public boolean isSource(ConnectionPoint point)
	{
		return !relay;
	}
	@Override
	public boolean isSink(ConnectionPoint point)
	{
		return !relay;
	}
	@Override
	public int getAvailableEnergy()
	{
		return toNet;
	}
	@Override
	public int getRequestedEnergy()
	{
		return getRate()-toMachine;
	}
	@Override
	public void insertEnergy(int amount)
	{
		toMachine = Math.min(toMachine+amount, getRate());
		markDirty();
	}
	@Override
	public void extractEnergy(int amount)
	{
		toNet = Math.max(toNet-amount, 0);
		markDirty();
	}

	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return !relay && (from==ForgeDirection.UNKNOWN || from.ordinal()==getFacing());
	}
	@Override
	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate)
	{
		if(worldObj.isRemote || !canConnectEnergy(from))
			return 0;
		int accepted = Math.min(Math.min(getRate()-currentTickToNet, maxReceive), getRate()-toNet);
		if(accepted<=0)
			return 0;
		if(!simulate)
		{
			toNet += accepted;
			currentTickToNet += accepted;
			markDirty();
		}
		return accepted;
	}
	@Override
	public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate)
	{
		if(!canConnectEnergy(from))
			return 0;
		int extracted = Math.max(0, Math.min(maxExtract, toMachine));
		if(!simulate && extracted>0)
		{
			toMachine -= extracted;
			markDirty();
		}
		return extracted;
	}
	@Override
	public int getEnergyStored(ForgeDirection from)
	{
		return toNet;
	}
	@Override
	public int getMaxEnergyStored(ForgeDirection from)
	{
		return relay?0: getRate();
	}

	@Optional.Method(modid="IC2")
	public boolean acceptsEnergyFrom(TileEntity emitter, ForgeDirection direction)
	{
		return Lib.IC2 && canConnectEnergy(direction);
	}
	@Optional.Method(modid="IC2")
	public double getDemandedEnergy()
	{
		return ModCompatability.convertRFtoEU(getRate()-toNet, voltage+1);
	}
	@Optional.Method(modid="IC2")
	public int getSinkTier()
	{
		return voltage+1;
	}
	@Optional.Method(modid="IC2")
	public double injectEnergy(ForgeDirection from, double amount, double potential)
	{
		int accepted = Math.min(getRate()-toNet, ModCompatability.convertEUtoRF(amount));
		toNet += accepted;
		markDirty();
		return amount-ModCompatability.convertRFtoEU(accepted, voltage+1);
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		voltage = nbt.getByte("voltage");
		relay = nbt.getBoolean("relay");
		if(!descPacket)
		{
			toNet = nbt.getInteger("toNet");
			toMachine = nbt.getInteger("toMachine");
		}
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setByte("voltage", (byte)voltage);
		nbt.setBoolean("relay", relay);
		if(!descPacket)
		{
			nbt.setInteger("toNet", toNet);
			nbt.setInteger("toMachine", toMachine);
		}
	}
}
