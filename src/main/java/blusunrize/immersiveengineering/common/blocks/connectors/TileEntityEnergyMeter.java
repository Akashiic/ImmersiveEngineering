package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.IWireCoil;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.EnergyConnector;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.IEnergyWire;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.util.Lib;

/** The current transformer, which measures what flows through it. It is two blocks high. */
public class TileEntityEnergyMeter extends TileEntityWired implements EnergyConnector
{
	private static final int MEASURED_TICKS = 20;

	private final double[] transferred = new double[MEASURED_TICKS];
	private int measured = 0;
	private int next = 0;
	private int comparatorSignal = -1;

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote || dummy!=0)
			return;
		if((worldObj.getTotalWorldTime()&31)==((xCoord^zCoord)&31) || comparatorSignal<0)
			updateComparator();
		EnergyTransferHandler handler = getLocalNet(0).getHandler(EnergyTransferHandler.ID, EnergyTransferHandler.class);
		Double amount = handler==null?null: handler.getTransferredLastTick().get(getShunt());
		transferred[next] = amount==null?0: amount;
		next = (next+1)%MEASURED_TICKS;
		measured = Math.min(measured+1, MEASURED_TICKS);
	}
	private Connection getShunt()
	{
		return new Connection(getPosition(), 0, 1);
	}
	/** How many ticks the average is about */
	public int getMeasuredTicks()
	{
		TileEntityEnergyMeter master = getPart(0);
		return master==null?0: master.measured;
	}
	public int getAveragePower()
	{
		TileEntityEnergyMeter master = getPart(0);
		if(master==null)
			return -1;
		double sum = 0;
		for(int i=0; i<master.measured; i++)
			sum += master.transferred[i];
		return master.measured==0?0: (int)Math.round(sum/master.measured);
	}
	private void updateComparator()
	{
		int max = Integer.MAX_VALUE;
		for(ConnectionPoint point : getConnectionPoints())
		{
			int maxHere = 0;
			for(Connection connection : getLocalNet(point.index).getConnections(point))
				if(!connection.isInternal() && connection.type instanceof IEnergyWire)
					maxHere += ((IEnergyWire)connection.type).getTransferRate();
			max = Math.min(max, maxHere);
		}
		int signal = max==0?0: (int)Math.ceil(15*(getAveragePower()/(double)max));
		if(signal==comparatorSignal)
			return;
		comparatorSignal = signal;
		worldObj.func_147453_f(xCoord, yCoord, zCoord, getBlockType());
		worldObj.func_147453_f(xCoord, yCoord+1, zCoord, getBlockType());
	}
	@Override
	public int getComparatorSignal()
	{
		TileEntityEnergyMeter master = getPart(0);
		return master==null?0: Math.max(0, master.comparatorSignal);
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(player.getCurrentEquippedItem()!=null && player.getCurrentEquippedItem().getItem() instanceof IWireCoil)
			return false;
		if(!worldObj.isRemote)
			player.addChatMessage(new ChatComponentTranslation(Lib.CHAT_INFO+"energyTransfered", getMeasuredTicks(), Math.max(0, getAveragePower())));
		return true;
	}

	@Override
	public ChunkCoordinates getConnectionMaster(WireType cableType, TargetingInfo target)
	{
		return new ChunkCoordinates(xCoord, yCoord-dummy, zCoord);
	}
	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		if(!(cableType instanceof IEnergyWire))
			return false;
		for(ConnectionPoint point : getConnectionPoints())
			for(Connection connection : getLocalNet(point.index).getConnections(point))
				if(!connection.isInternal() && (target.equals(point) || !connection.type.getCategory().equals(cableType.getCategory())))
					return false;
		return true;
	}
	@Override
	public ConnectionPoint getTargetedPoint(TargetingInfo info, ChunkCoordinates offset)
	{
		int index = (getFacing()>=4?info.hitZ: info.hitX)>.5?0: 1;
		return getPoint(isFree(index)?index: 1-index);
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		double along = here.index==0?.8125: .1875;
		return getFacing()>=4?WireUtils.vec(.5, 1.4375, along): WireUtils.vec(along, 1.4375, .5);
	}
	@Override
	public Collection<ChunkCoordinates> getIgnored(IImmersiveConnectable other)
	{
		return Arrays.asList(new ChunkCoordinates(xCoord, yCoord-dummy, zCoord), new ChunkCoordinates(xCoord, yCoord-dummy+1, zCoord));
	}
	@Override
	public Collection<ConnectionPoint> getConnectionPoints()
	{
		return dummy!=0?Collections.<ConnectionPoint>emptyList(): Arrays.asList(getPoint(0), getPoint(1));
	}
	@Override
	public Collection<Connection> getInternalConnections()
	{
		return dummy!=0?Collections.<Connection>emptyList(): Collections.singletonList(getShunt());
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
		return false;
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(box(.1875, .375-dummy, .1875, .8125, 1.8125-dummy, .8125));
		boxes.add(box(0, -dummy, 0, 1, .375-dummy, 1));
	}
	@Override
	public String getLook(String canonId)
	{
		return super.getLook(canonId)+"@0,"+(dummy-1)+",0";
	}
}
