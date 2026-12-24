package blusunrize.immersiveengineering.common.blocks.connectors;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.IEnergyWire;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.util.Lib;

/** Lets energy pass or stops it. Active is on. */
public class TileEntityBreakerSwitch extends TileEntityWired
{
	private static final int LEFT = 0;
	private static final int RIGHT = 1;
	/** South, west, north and east for the sides from 2 to 5 */
	private static final int[] QUARTERS = {2, 0, 1, 3};

	/** Quarters around the axis to the attached block */
	protected int rotation = 0;
	protected boolean inverted = false;

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	protected boolean canTakeHV()
	{
		return false;
	}
	public boolean allowEnergyToPass()
	{
		return isActive();
	}

	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		int from = 3, sign = -1;
		if(side<2)
		{
			float x = hitX-.5f, z = hitZ-.5f;
			from = Math.abs(x)>=Math.abs(z)?(x<0?4: 5): z<0?2: 3;
			if(side==0)
			{
				from ^= 1;
				sign = 1;
			}
		}
		rotation = 2+sign*QUARTERS[from-2]&3;
	}
	@Override
	public boolean useHammer(EntityPlayer player, int side)
	{
		if(!worldObj.isRemote)
		{
			rotation = rotation+3&3;
			updateWireEnds();
			markDirty();
			sendUpdate();
		}
		return true;
	}
	@Override
	public boolean useScrewdriver(EntityPlayer player, int side)
	{
		if(!worldObj.isRemote)
		{
			boolean passed = allowEnergyToPass();
			inverted = !inverted;
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"rsSignal."+(inverted?"invertedOn": "invertedOff")));
			notifyNeighbours();
			if(passed!=allowEnergyToPass())
				updateConductivity();
		}
		return true;
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(!worldObj.isRemote)
		{
			setActive(!isActive());
			worldObj.playSoundEffect(xCoord+.5, yCoord+.5, zCoord+.5, "immersiveengineering:direSwitch", 2.5f, 1);
			notifyNeighbours();
			updateConductivity();
		}
		return true;
	}
	protected void updateConductivity()
	{
		Connection inside = new Connection(getPosition(), LEFT, RIGHT);
		if(allowEnergyToPass())
			getNet().addConnection(inside);
		else
			getNet().removeConnection(inside);
	}
	private void notifyNeighbours()
	{
		markDirty();
		worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
		for(ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS)
			worldObj.notifyBlocksOfNeighborChange(xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ, getBlockType());
	}

	@Override
	public ConnectionPoint getTargetedPoint(TargetingInfo info, ChunkCoordinates offset)
	{
		Vec3 hit = WireUtils.vec(info.hitX, info.hitY, info.hitZ);
		getInverseTurn(getFacing(), rotation).apply(hit);
		return getPoint(hit.xCoord>.5?RIGHT: LEFT);
	}
	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		if(!(cableType instanceof IEnergyWire) || WireType.HV_CATEGORY.equals(cableType.getCategory()) && !canTakeHV())
			return false;
		for(ConnectionPoint point : getConnectionPoints())
			for(Connection connection : getLocalNet(point.index).getConnections(point))
				if(!connection.isInternal() && (point.equals(target) || !cableType.getCategory().equals(connection.type.getCategory())))
					return false;
		return true;
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		return getConnectionOffset(here.index==LEFT?.25: .75, .125);
	}
	protected Vec3 getConnectionOffset(double x, double z)
	{
		Vec3 offset = WireUtils.vec(x, .5, z);
		getTurn(getFacing(), rotation).apply(offset);
		return offset;
	}
	@Override
	public Collection<ConnectionPoint> getConnectionPoints()
	{
		return Arrays.asList(getPoint(LEFT), getPoint(RIGHT));
	}
	@Override
	public Collection<Connection> getInternalConnections()
	{
		return allowEnergyToPass()?Collections.singletonList(new Connection(getPosition(), LEFT, RIGHT)): Collections.<Connection>emptyList();
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(transform(getTurn(getFacing(), rotation), box(.25, .1875, 0, .75, .8125, .5)));
	}
	@Override
	public String getLook(String canonId)
	{
		return super.getLook(canonId)+"^"+rotation*90;
	}
	@Override
	public int getWeakPower(int side)
	{
		return isActive()^inverted?15: 0;
	}
	@Override
	public int getStrongPower(int side)
	{
		return side==(getFacing()^1)?getWeakPower(side): 0;
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return true;
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		rotation = nbt.getInteger("rotation");
		inverted = nbt.getBoolean("inverted");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setInteger("rotation", rotation);
		nbt.setBoolean("inverted", inverted);
	}
}
