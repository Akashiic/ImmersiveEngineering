package blusunrize.immersiveengineering.common.blocks.connectors;

import blusunrize.immersiveengineering.common.blocks.devices.BlockDevice;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;

/** One of three blocks through which a wire passes; the middle one still looks like it did before. The metadata is the direction from the first to the last. */
public class TileEntityFeedthrough extends TileEntityWired
{
	private static final int POSITIVE = 0;
	private static final int NEGATIVE = 1;

	public WireType reference = WireType.COPPER;
	public Block middle = Blocks.dirt;
	public int middleMeta = 0;
	/** -1, 0 or 1 */
	public int offset = 0;
	boolean isDisassembling = false;

	/** How the connectors that a wire needs look, and how far they reach */
	public enum Info
	{
		COPPER("lv", .5, .5),
		ELECTRUM("mv", .5625, .5625),
		STEEL("hv", .75, .75),
		REDSTONE("redstone", .5625, .5);

		public final String name;
		final double length;
		final double wireOffset;

		Info(String name, double length, double wireOffset)
		{
			this.name = name;
			this.length = length;
			this.wireOffset = wireOffset;
		}
		public static Info of(WireType type)
		{
			return type==WireType.ELECTRUM?ELECTRUM: type==WireType.STEEL?STEEL: type==WireType.REDSTONE?REDSTONE: COPPER;
		}
		public BlockDevice getConnector()
		{
			return this==COPPER?IEContent.blockConnectorLV: this==ELECTRUM?IEContent.blockConnectorMV: this==STEEL?IEContent.blockConnectorHV: IEContent.blockConnectorRedstone;
		}
	}
	/** @return the wire that a connector is made for, or null */
	public static WireType getWireOf(Block connector)
	{
		return connector==IEContent.blockConnectorLV?WireType.COPPER: connector==IEContent.blockConnectorMV?WireType.ELECTRUM:
				connector==IEContent.blockConnectorHV?WireType.STEEL: connector==IEContent.blockConnectorRedstone?WireType.REDSTONE: null;
	}

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	ConnectionPoint getPointAt(int offset)
	{
		return getPoint(offset==1?POSITIVE: NEGATIVE);
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		double away = .5+Info.of(reference).wireOffset;
		return getOffset(here.index==POSITIVE?-away: away);
	}
	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return WireType.canMix(reference, cableType) && isFree(target.index);
	}
	@Override
	public Collection<ChunkCoordinates> getIgnored(IImmersiveConnectable other)
	{
		ForgeDirection dir = getDirection();
		return Arrays.asList(new ChunkCoordinates(xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ), new ChunkCoordinates(xCoord-dir.offsetX, yCoord-dir.offsetY, zCoord-dir.offsetZ));
	}
	@Override
	public ChunkCoordinates getConnectionMaster(WireType cableType, TargetingInfo target)
	{
		ForgeDirection dir = getDirection();
		return new ChunkCoordinates(xCoord-dir.offsetX*offset, yCoord-dir.offsetY*offset, zCoord-dir.offsetZ*offset);
	}
	@Override
	public Collection<ConnectionPoint> getConnectionPoints()
	{
		return offset!=0?Collections.<ConnectionPoint>emptyList(): Arrays.asList(getPoint(NEGATIVE), getPoint(POSITIVE));
	}
	@Override
	public Collection<Connection> getInternalConnections()
	{
		return offset!=0?Collections.<Connection>emptyList(): Collections.singletonList(new Connection(getPosition(), POSITIVE, NEGATIVE));
	}
	@Override
	public ConnectionPoint getTargetedPoint(TargetingInfo info, ChunkCoordinates offset)
	{
		ForgeDirection dir = getDirection();
		int along = offset.posX*dir.offsetX+offset.posY*dir.offsetY+offset.posZ*dir.offsetZ;
		return along==0?null: getPointAt(along);
	}

	/** Which side the connector at this end is on */
	int getConnectorFacing()
	{
		return offset<0?getFacing(): getFacing()^1;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		if(offset==0)
			boxes.add(box(0, 0, 0, 1, 1, 1));
		else
			boxes.add(getConnectorBox(getConnectorFacing(), Info.of(reference).length));
	}
	@Override
	public String getLook(String canonId)
	{
		return offset==0?null: "feedthrough[wire="+Info.of(reference).name+",facing="+BlockIEShaped.SIDES[getConnectorFacing()]+"]";
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		WireType type = WireType.getValue(nbt.getString("wire"));
		reference = type==null?WireType.COPPER: type;
		offset = nbt.getInteger("offset");
		Block block = Block.getBlockFromName(nbt.getString("middle"));
		middle = block==null?Blocks.dirt: block;
		middleMeta = nbt.getInteger("middleMeta");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setString("wire", reference.getUniqueName());
		nbt.setInteger("offset", offset);
		nbt.setString("middle", Block.blockRegistry.getNameForObject(middle));
		nbt.setInteger("middleMeta", middleMeta);
	}
}
