package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Orientation;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;

/** The three blocks high transformers. The front is the side that the player looked to. */
public class TileEntityTransformer extends TileEntityAbstractTransformer
{
	private boolean highVoltage;

	public TileEntityTransformer()
	{
	}
	public TileEntityTransformer(boolean highVoltage)
	{
		this.highVoltage = highVoltage;
	}

	@Override
	protected String getHigherCategory()
	{
		return highVoltage?WireType.HV_CATEGORY: super.getHigherCategory();
	}
	@Override
	protected boolean isAcceptableLower(String category)
	{
		return super.isAcceptableLower(category) || highVoltage&&WireType.MV_CATEGORY.equals(category);
	}
	private double getLowerHeight()
	{
		return highVoltage?.5625: .5;
	}
	private double getHigherHeight()
	{
		return highVoltage?.75: .5625;
	}

	@Override
	public ChunkCoordinates getConnectionMaster(WireType cableType, TargetingInfo target)
	{
		return new ChunkCoordinates(xCoord, yCoord-dummy, zCoord);
	}
	@Override
	public ConnectionPoint getTargetedPoint(TargetingInfo target, ChunkCoordinates offset)
	{
		if(offset.posY!=2)
			return null;
		boolean leftFree = isFree(LEFT);
		if(leftFree!=isFree(RIGHT))
			return getPoint(leftFree?LEFT: RIGHT);
		int facing = getFacing();
		return getPoint((facing>=4?target.hitZ: 1-target.hitX)<.5==((facing&1)==1)?LEFT: RIGHT);
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		double height = 2+(getHigherCategory().equals(type.getCategory())?getHigherHeight(): getLowerHeight())-type.getRenderDiameter()/2;
		return Orientation.of(getFacing(), false).toWorld(here.index==RIGHT?.8125: .1875, height, .5);
	}
	@Override
	protected void updateMirrored()
	{
		if(types[LEFT]==null && types[RIGHT]==null)
			return;
		boolean mirrored = types[RIGHT]!=null&&getHigherCategory().equals(types[RIGHT].getCategory())
				|| types[LEFT]!=null&&!getHigherCategory().equals(types[LEFT].getCategory());
		for(int i=0; i<3; i++)
		{
			TileEntityWired part = getPart(i);
			if(part!=null)
				part.setActive(mirrored);
		}
	}
	@Override
	public Collection<ChunkCoordinates> getIgnored(IImmersiveConnectable other)
	{
		return Collections.singleton(new ChunkCoordinates(xCoord, yCoord-dummy+2, zCoord));
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		if(dummy!=2)
		{
			boxes.add(box(0, 0, 0, 1, 1, 1));
			return;
		}
		Orientation orientation = Orientation.of(getFacing(), !isActive());
		boxes.add(orientation.toWorld(box(0, 0, .3125, .375, getLowerHeight(), .6875)));
		boxes.add(orientation.toWorld(box(.625, 0, .3125, 1, getHigherHeight(), .6875)));
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]+",mirrored="+isActive()+"]@0,"+dummy+",0";
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		highVoltage = nbt.getBoolean("highVoltage");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setBoolean("highVoltage", highVoltage);
	}
}
