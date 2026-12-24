package blusunrize.immersiveengineering.api.tool.conveyor;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.ConveyorUtils;

/** What a conveyor does with the things on it. There is one for each block. */
public interface IConveyorBelt
{
	ConveyorType getType();
	TileEntity getTile();
	ForgeDirection getFacing();
	default ConveyorDirection getConveyorDirection()
	{
		return ConveyorDirection.HORIZONTAL;
	}
	/** Goes to the next slope. @return false if this has none */
	boolean changeConveyorDirection();
	/** @return false if this has no slopes */
	boolean setConveyorDirection(ConveyorDirection direction);
	default void afterRotation(ForgeDirection oldFacing, ForgeDirection newFacing)
	{
	}
	boolean isActive();
	/** @return the colour of the stripes, with 0 for white, or -1 for none */
	int getDyeColour();
	/** @return false if this had the colour already */
	boolean setDyeColour(int colour);
	/** @return whether something changed */
	default boolean onUsed(EntityPlayer player, ItemStack held, int side, float hitX, float hitY, float hitZ)
	{
		return false;
	}
	/** @see IConveyorAttachable#getOutputDirections() */
	default ForgeDirection[] getTransportDirections()
	{
		switch(getConveyorDirection())
		{
			case UP:
				return new ForgeDirection[]{getFacing(), ForgeDirection.UP};
			case DOWN:
				return new ForgeDirection[]{getFacing(), ForgeDirection.DOWN};
			default:
				return new ForgeDirection[]{getFacing()};
		}
	}

	/** @return how an entity should move */
	default Vec3 getMotion(Entity entity, boolean outputBlocked)
	{
		ConveyorDirection slope = getConveyorDirection();
		TileEntity tile = getTile();
		ForgeDirection facing = getFacing();
		double vBase = 1.15;
		double vX = .1*vBase*facing.offsetX;
		double vY = entity.motionY;
		double vZ = .1*vBase*facing.offsetZ;
		if(facing.offsetX!=0)
		{
			if(entity.posZ>tile.zCoord+.55)
				vZ = -.1*vBase;
			else if(entity.posZ<tile.zCoord+.45)
				vZ = .1*vBase;
		}
		else if(entity.posX>tile.xCoord+.55)
			vX = -.1*vBase;
		else if(entity.posX<tile.xCoord+.45)
			vX = .1*vBase;

		if(slope!=ConveyorDirection.HORIZONTAL)
		{
			double height = entity.boundingBox.minY-tile.yCoord-.5;
			double front = (entity.posX-tile.xCoord-.5-vX)*facing.offsetX+(entity.posZ-tile.zCoord-.5-vZ)*facing.offsetZ+entity.width/2;
			double beltHeight = front+2/16.;
			if(slope==ConveyorDirection.UP)
			{
				if(beltHeight>height || !outputBlocked)
					vY = .17*vBase;
			}
			else
				vY = Math.signum(-beltHeight-height)*.07*vBase;
			entity.onGround = false;
		}
		return Vec3.createVectorHelper(vX, vY, vZ);
	}
	default void onEntityCollision(Entity entity)
	{
		if(!isActive() || !entity.isEntityAlive())
			return;
		if(entity instanceof EntityPlayer && (entity.isSneaking() || ((EntityPlayer)entity).capabilities.isFlying))
			return;
		ConveyorUtils.resetFloating(entity);
		ConveyorDirection slope = getConveyorDirection();
		TileEntity tile = getTile();
		World world = tile.getWorldObj();
		ForgeDirection facing = getFacing();
		double height = entity.boundingBox.minY-tile.yCoord;
		if(height<0 || height>=(slope==ConveyorDirection.HORIZONTAL?.25: 1))
			return;
		boolean handledBefore = !ConveyorHandler.markEntityAsHandled(entity);
		boolean outputBlocked = isOutputBlocked();
		Vec3 motion = getMotion(entity, outputBlocked);
		if(entity.fallDistance<3)
			entity.fallDistance = 0;
		if(outputBlocked)
		{
			motion.xCoord = handledBefore?entity.motionX: 0;
			motion.zCoord = handledBefore?entity.motionZ: 0;
		}
		entity.motionX = motion.xCoord;
		entity.motionY = motion.yCoord;
		entity.motionZ = motion.zCoord;
		double distX = Math.abs(tile.xCoord+facing.offsetX+.5-entity.posX);
		double distZ = Math.abs(tile.zCoord+facing.offsetZ+.5-entity.posZ);
		boolean contact = (facing.offsetZ!=0?distZ: distX)<.9;
		if(contact && slope==ConveyorDirection.UP && !ConveyorUtils.isClosedBelow(world, tile.xCoord+facing.offsetX, tile.yCoord+1, tile.zCoord+facing.offsetZ))
			ConveyorUtils.move(entity, entity.posX+.4*facing.offsetX, entity.boundingBox.minY+.4, entity.posZ+.4*facing.offsetZ);
		if(!contact)
			ConveyorHandler.applyMagnetSuppression(entity, tile);
		else if(!(ConveyorHandler.getTile(world, tile.xCoord+facing.offsetX, tile.yCoord, tile.zCoord+facing.offsetZ) instanceof IConveyorTile))
			ConveyorHandler.revertMagnetSuppression(entity, tile);
		if(entity instanceof EntityItem && entity.ticksExisted>1)
		{
			EntityItem item = (EntityItem)entity;
			if(!contact)
			{
				if(!outputBlocked)
					ConveyorUtils.keepAlive(item);
			}
			else if(!world.isRemote)
				handleInsertion(item, distX, distZ);
		}
	}
	/** @return whether this is so full that nothing else should come */
	default boolean isBlocked()
	{
		return false;
	}
	/** @return whether things have to wait on this */
	default boolean isOutputBlocked()
	{
		World world = getTile().getWorldObj();
		for(ChunkCoordinates pos : getNextConveyorCandidates())
		{
			if(!world.blockExists(pos.posX, pos.posY, pos.posZ))
				return true;
			TileEntity next = world.getTileEntity(pos.posX, pos.posY, pos.posZ);
			if(next instanceof IConveyorTile)
			{
				IConveyorBelt belt = ((IConveyorTile)next).getConveyor();
				return belt!=null && belt.isBlocked();
			}
		}
		return false;
	}
	/** For items that something put on this */
	default void onItemDeployed(EntityItem entity)
	{
		ConveyorHandler.applyMagnetSuppression(entity, getTile());
	}
	/** Puts an item that is at the end of this into the inventory there. Only on the server. */
	default void handleInsertion(EntityItem entity, double distX, double distZ)
	{
		ChunkCoordinates output = getOutputInventory();
		World world = getTile().getWorldObj();
		boolean contact = (getFacing().offsetZ!=0?distZ: distX)<.7;
		if(contact && !(ConveyorHandler.getTile(world, output.posX, output.posY, output.posZ) instanceof IConveyorTile))
			ConveyorUtils.insert(world, output.posX, output.posY, output.posZ, getFacing().getOpposite(), entity);
	}
	default ChunkCoordinates getOutputInventory()
	{
		TileEntity tile = getTile();
		return new ChunkCoordinates(tile.xCoord+getFacing().offsetX, tile.yCoord+getConveyorDirection().getRise(), tile.zCoord+getFacing().offsetZ);
	}
	/** @return where the next conveyor could be, the most likely place first */
	default ChunkCoordinates[] getNextConveyorCandidates()
	{
		ChunkCoordinates output = getOutputInventory();
		return new ChunkCoordinates[]{output, new ChunkCoordinates(output.posX, output.posY+(getConveyorDirection()==ConveyorDirection.DOWN?1: -1), output.posZ)};
	}
	default void tickServer()
	{
	}

	/** The boxes to look at, from 0 to 1 */
	default void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(AxisAlignedBB.getBoundingBox(0, 0, 0, 1, getConveyorDirection()==ConveyorDirection.HORIZONTAL?.125: 1.125, 1));
	}
	/** The boxes to walk against */
	default void addCollision(List<AxisAlignedBB> boxes)
	{
		boxes.add(AxisAlignedBB.getBoundingBox(0, 0, 0, 1, .125, 1));
	}

	NBTTagCompound writeConveyorNBT();
	void readConveyorNBT(NBTTagCompound nbt);

	/** @return the block above the belt with a size of 1, or null */
	ItemStack getCover();
	void setCover(ItemStack cover);

	/** @return what is drawn, see {@link blusunrize.immersiveengineering.common.blocks.ICanonBlock} */
	String getLook();
}
