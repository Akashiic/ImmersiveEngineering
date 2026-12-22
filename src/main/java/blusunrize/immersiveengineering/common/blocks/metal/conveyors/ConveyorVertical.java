package blusunrize.immersiveengineering.common.blocks.metal.conveyors;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Orientation;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorHandler;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorType;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorWall;
import blusunrize.immersiveengineering.api.tool.conveyor.IConveyorTile;

/** Carries things up along the wall that it faces */
public class ConveyorVertical extends ConveyorBase
{
	public static final ConveyorType TYPE = new ConveyorType("immersiveengineering:vertical", false, true, true, ConveyorVertical::new);

	public ConveyorVertical(TileEntity tile)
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
	@Override
	public ForgeDirection[] getTransportDirections()
	{
		return new ForgeDirection[]{ForgeDirection.UP, getFacing()};
	}
	private boolean isAtWall(Entity entity)
	{
		TileEntity tile = getTile();
		ForgeDirection facing = getFacing();
		double distance = Math.abs(facing.offsetZ!=0?tile.zCoord+facing.offsetZ+.5-entity.posZ: tile.xCoord+facing.offsetX+.5-entity.posX);
		return distance<=.625+entity.width;
	}
	private boolean isAtTop(Entity entity)
	{
		return Math.abs(getTile().yCoord+1.5-entity.boundingBox.minY)<.9;
	}
	private boolean hasConveyorAbove()
	{
		return ConveyorHandler.getTile(getTile().getWorldObj(), getTile().xCoord, getTile().yCoord+1, getTile().zCoord) instanceof IConveyorTile;
	}
	@Override
	public Vec3 getMotion(Entity entity, boolean outputBlocked)
	{
		if(!isAtWall(entity))
			return super.getMotion(entity, outputBlocked);
		TileEntity tile = getTile();
		ForgeDirection facing = getFacing();
		double vBase = entity instanceof EntityLivingBase?1.5: 1.15;
		double vX = entity.motionX, vY = .1*vBase, vZ = entity.motionZ;
		if(entity.motionY<0)
			vY += entity.motionY*.9;
		if(!(entity instanceof EntityPlayer))
		{
			vX = .05*facing.offsetX;
			vZ = .05*facing.offsetZ;
			if(facing.offsetX!=0)
			{
				if(entity.posZ>tile.zCoord+.65)
					vZ = -.1*vBase;
				else if(entity.posZ<tile.zCoord+.35)
					vZ = .1*vBase;
			}
			else if(entity.posX>tile.xCoord+.65)
				vX = -.1*vBase;
			else if(entity.posX<tile.xCoord+.35)
				vX = .1*vBase;
		}
		//Throws things over the edge
		if(isAtTop(entity) && !hasConveyorAbove())
			vY *= 2.25;
		return Vec3.createVectorHelper(vX, vY, vZ);
	}
	@Override
	public void onEntityCollision(Entity entity)
	{
		collisionTracker.onEntityCollided(entity);
		if(!isActive() || !entity.isEntityAlive() || entity instanceof EntityPlayer && entity.isSneaking())
			return;
		if(!isAtWall(entity))
		{
			super.onEntityCollision(entity);
			return;
		}
		ConveyorUtils.resetFloating(entity);
		TileEntity tile = getTile();
		World world = tile.getWorldObj();
		boolean outputBlocked = isOutputBlocked();
		boolean atTop = isAtTop(entity);
		entity.onGround = false;
		if(entity.fallDistance<3)
			entity.fallDistance = 0;
		else
			entity.fallDistance *= .9;
		Vec3 motion = getMotion(entity, outputBlocked);
		boolean handledBefore = !ConveyorHandler.markEntityAsHandled(entity);
		if(outputBlocked && entity.boundingBox.minY>=tile.yCoord+.25)
		{
			//Holds it where it is
			motion.yCoord = entity.posY<entity.prevPosY?entity.prevPosY-entity.posY: entity.motionY;
			if(!handledBefore)
				motion.xCoord = motion.zCoord = 0;
		}
		entity.motionX = motion.xCoord;
		entity.motionY = motion.yCoord;
		entity.motionZ = motion.zCoord;
		int x = tile.xCoord, y = tile.yCoord+1, z = tile.zCoord;
		if(!atTop)
			ConveyorHandler.applyMagnetSuppression(entity, tile);
		else if(!hasConveyorAbove() && !(world.isAirBlock(x, y, z) && ConveyorHandler.getTile(world, x+getFacing().offsetX, y, z+getFacing().offsetZ) instanceof IConveyorTile))
			ConveyorHandler.revertMagnetSuppression(entity, tile);
		if(entity instanceof EntityItem)
			if(!atTop)
				ConveyorUtils.keepAlive((EntityItem)entity);
			else if(!world.isRemote && !hasConveyorAbove())
				ConveyorUtils.insert(world, x, y, z, ForgeDirection.DOWN, (EntityItem)entity);
		keepCovered(entity);
	}
	@Override
	public ChunkCoordinates getOutputInventory()
	{
		return new ChunkCoordinates(getTile().xCoord, getTile().yCoord+1, getTile().zCoord);
	}
	@Override
	public ChunkCoordinates[] getNextConveyorCandidates()
	{
		ChunkCoordinates above = getOutputInventory();
		return new ChunkCoordinates[]{above, new ChunkCoordinates(above.posX+getFacing().offsetX, above.posY, above.posZ+getFacing().offsetZ)};
	}

	/** @return whether things come in from another side than from below, so that there is a belt on the ground */
	private boolean hasBottomBelt()
	{
		TileEntity tile = getTile();
		if(!tile.hasWorldObj())
			return false;
		TileEntity below = ConveyorHandler.getTile(tile.getWorldObj(), tile.xCoord, tile.yCoord-1, tile.zCoord);
		if(below instanceof IConveyorTile)
			for(ForgeDirection output : ((IConveyorTile)below).getOutputDirections())
				if(output==ForgeDirection.UP)
					return false;
		for(int side=2; side<6; side++)
			if(side!=getFacing().ordinal() && isFedFrom(ForgeDirection.getOrientation(side)))
				return true;
		return false;
	}
	private boolean isFedFrom(ForgeDirection side)
	{
		return ConveyorHandler.isFedFrom(getTile().getWorldObj(), getTile().xCoord, getTile().yCoord, getTile().zCoord, side);
	}
	private boolean isClosed(ForgeDirection side)
	{
		return ConveyorHandler.hasWall(getTile().getWorldObj(), getTile().xCoord+side.offsetX, getTile().yCoord, getTile().zCoord+side.offsetZ, side);
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		addCollision(boxes);
	}
	@Override
	public void addCollision(List<AxisAlignedBB> boxes)
	{
		add(boxes, 0, 0, 0, 1, 1, .125);
		if(getCover()!=null)
		{
			add(boxes, 0, isClosed(ConveyorWall.LEFT.getSide(getFacing()))?0: .75, 0, .0625, 1, 1);
			add(boxes, .9375, isClosed(ConveyorWall.RIGHT.getSide(getFacing()))?0: .75, 0, 1, 1, 1);
			add(boxes, 0, isClosed(getFacing().getOpposite())?0: .75, .9375, 1, 1, 1);
		}
		if(hasBottomBelt())
			boxes.add(AxisAlignedBB.getBoundingBox(0, 0, 0, 1, .125, 1));
	}
	private void add(List<AxisAlignedBB> boxes, double minX, double minY, double minZ, double maxX, double maxY, double maxZ)
	{
		boxes.add(Orientation.of(getFacing().ordinal(), false).toWorld(AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ)));
	}

	@Override
	protected boolean showsWall(ConveyorWall wall)
	{
		return true;
	}
	@Override
	protected String getMoreLook()
	{
		return hasBottomBelt()?",bottom=true,inward="+isFedFrom(getFacing().getOpposite())+",bottom_left="+super.showsWall(ConveyorWall.LEFT)+",bottom_right="+super.showsWall(ConveyorWall.RIGHT): "";
	}
}
