package blusunrize.immersiveengineering.common.blocks.metal.conveyors;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorHandler;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorType;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorWall;
import blusunrize.immersiveengineering.api.tool.conveyor.IConveyorBelt;
import blusunrize.immersiveengineering.api.tool.conveyor.IConveyorTile;

/** Sends things to its left and right in turns */
public class ConveyorSplitter extends ConveyorBase
{
	public static final ConveyorType TYPE = new ConveyorType("immersiveengineering:splitter", false, true, true, ConveyorSplitter::new);

	private boolean nextOutputLeft = true;

	public ConveyorSplitter(TileEntity tile)
	{
		super(tile);
	}
	@Override
	public ConveyorType getType()
	{
		return TYPE;
	}
	@Override
	public boolean changeConveyorDirection()
	{
		return false;
	}
	@Override
	public boolean setConveyorDirection(ConveyorDirection direction)
	{
		return false;
	}
	/** Every entity remembers under this where it goes */
	private String getKey()
	{
		return "immersiveengineering:conveyorDir"+Integer.toHexString(new ChunkCoordinates(getTile().xCoord, getTile().yCoord, getTile().zCoord).hashCode());
	}
	private ForgeDirection getOutput()
	{
		return (nextOutputLeft?ConveyorWall.LEFT: ConveyorWall.RIGHT).getSide(getFacing());
	}
	/** @return how far an entity is from the middle of the next block at a side */
	private double getDistance(Entity entity, ForgeDirection side)
	{
		return Math.abs(side.offsetZ!=0?getTile().zCoord+side.offsetZ+.5-entity.posZ: getTile().xCoord+side.offsetX+.5-entity.posX);
	}
	private TileEntity getNeighbour(ForgeDirection side)
	{
		return ConveyorHandler.getTile(getTile().getWorldObj(), getTile().xCoord+side.offsetX, getTile().yCoord, getTile().zCoord+side.offsetZ);
	}
	@Override
	public void handleInsertion(EntityItem entity, double distX, double distZ)
	{
		if(!entity.getEntityData().hasKey(getKey()))
			return;
		ForgeDirection redirect = ForgeDirection.getOrientation(entity.getEntityData().getInteger(getKey()));
		World world = getTile().getWorldObj();
		if(getDistance(entity, redirect)<.7 && !(getNeighbour(redirect) instanceof IConveyorTile))
			ConveyorUtils.insert(world, getTile().xCoord+redirect.offsetX, getTile().yCoord, getTile().zCoord+redirect.offsetZ, redirect.getOpposite(), entity);
	}
	@Override
	public void onEntityCollision(Entity entity)
	{
		if(!isActive())
			return;
		ForgeDirection redirect = null;
		String key = getKey();
		if(entity.isEntityAlive())
			if(entity.getEntityData().hasKey(key))
				redirect = ForgeDirection.getOrientation(entity.getEntityData().getInteger(key));
			else
			{
				redirect = getOutput();
				entity.getEntityData().setInteger(key, redirect.ordinal());
				ForgeDirection other = redirect.getOpposite();
				if(getTile().getWorldObj().blockExists(getTile().xCoord+other.offsetX, getTile().yCoord, getTile().zCoord+other.offsetZ))
				{
					TileEntity next = getNeighbour(other);
					if(!(next instanceof IConveyorTile) || ((IConveyorTile)next).getConveyorFacing()!=redirect)
						nextOutputLeft = !nextOutputLeft;
				}
			}
		super.onEntityCollision(entity);
		if(redirect!=null && getDistance(entity, redirect)<.4)
			entity.getEntityData().removeTag(key);
	}
	@Override
	public ForgeDirection[] getTransportDirections()
	{
		return new ForgeDirection[]{ConveyorWall.RIGHT.getSide(getFacing()), ConveyorWall.LEFT.getSide(getFacing())};
	}
	@Override
	public Vec3 getMotion(Entity entity, boolean outputBlocked)
	{
		Vec3 motion = super.getMotion(entity, outputBlocked);
		if(!entity.getEntityData().hasKey(getKey()))
			return motion;
		ForgeDirection redirect = ForgeDirection.getOrientation(entity.getEntityData().getInteger(getKey()));
		double distance = getDistance(entity, getFacing());
		if(distance<1.33)
		{
			double sideways = Math.pow(1+distance, .1)*.2;
			if(distance<.8)
				if(getFacing().offsetX!=0)
					motion.xCoord = 0;
				else
					motion.zCoord = 0;
			motion.xCoord += redirect.offsetX*sideways;
			motion.zCoord += redirect.offsetZ*sideways;
		}
		return motion;
	}
	@Override
	public ChunkCoordinates[] getNextConveyorCandidates()
	{
		int x = getTile().xCoord+getOutput().offsetX, y = getTile().yCoord, z = getTile().zCoord+getOutput().offsetZ;
		return new ChunkCoordinates[]{new ChunkCoordinates(x, y, z), new ChunkCoordinates(x, y-1, z)};
	}
	@Override
	public boolean isOutputBlocked()
	{
		for(ConveyorWall side : ConveyorWall.values())
		{
			TileEntity next = getNeighbour(side.getSide(getFacing()));
			IConveyorBelt belt = next instanceof IConveyorTile?((IConveyorTile)next).getConveyor(): null;
			if(belt!=null && belt.isBlocked())
				return true;
		}
		return false;
	}
	@Override
	public NBTTagCompound writeConveyorNBT()
	{
		NBTTagCompound nbt = super.writeConveyorNBT();
		nbt.setBoolean("nextLeft", nextOutputLeft);
		return nbt;
	}
	@Override
	public void readConveyorNBT(NBTTagCompound nbt)
	{
		super.readConveyorNBT(nbt);
		nextOutputLeft = nbt.getBoolean("nextLeft");
	}
	@Override
	protected boolean showsWall(ConveyorWall wall)
	{
		return false;
	}
}
