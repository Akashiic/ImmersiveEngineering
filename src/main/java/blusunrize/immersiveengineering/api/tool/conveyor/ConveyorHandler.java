package blusunrize.immersiveengineering.api.tool.conveyor;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** The types of conveyors, and what they have in common */
public class ConveyorHandler
{
	private static final Map<String, ConveyorType> types = new LinkedHashMap<String, ConveyorType>();
	/** Filled by the mod when it makes the blocks */
	public static final Map<ConveyorType, Block> blocks = new HashMap<ConveyorType, Block>();
	private static final Set<BiConsumer<Entity, IConveyorTile>> magnetSuppression = new HashSet<BiConsumer<Entity, IConveyorTile>>();
	private static final Set<BiConsumer<Entity, IConveyorTile>> magnetSuppressionReverse = new HashSet<BiConsumer<Entity, IConveyorTile>>();
	private static final HandledEntities handledByClient = new HandledEntities();
	private static final HandledEntities handledByServer = new HandledEntities();

	private static class HandledEntities
	{
		private final Set<Integer> ids = new HashSet<Integer>();
		private long tick;
	}

	/** @return whether no conveyor has moved this entity in this tick yet */
	public static boolean markEntityAsHandled(Entity entity)
	{
		HandledEntities handled = entity.worldObj.isRemote?handledByClient: handledByServer;
		long now = entity.worldObj.getTotalWorldTime();
		if(now!=handled.tick)
		{
			handled.tick = now;
			handled.ids.clear();
		}
		return handled.ids.add(entity.getEntityId());
	}

	/** @return false if there is a type with the same id */
	public static boolean registerType(ConveyorType type)
	{
		if(types.containsKey(type.id))
			return false;
		types.put(type.id, type);
		return true;
	}
	public static ConveyorType getType(String id)
	{
		return types.get(id);
	}
	public static Collection<ConveyorType> getTypes()
	{
		return types.values();
	}
	public static Block getBlock(ConveyorType type)
	{
		return blocks.get(type);
	}
	public static boolean isConveyor(Block block)
	{
		return block!=null && blocks.containsValue(block);
	}

	/**
	 * For mods with magnets, which should leave items on conveyors alone
	 *
	 * @param revert for items that leave a conveyor, can be null
	 */
	public static void registerMagnetSuppression(BiConsumer<Entity, IConveyorTile> function, BiConsumer<Entity, IConveyorTile> revert)
	{
		magnetSuppression.add(function);
		if(revert!=null)
			magnetSuppressionReverse.add(revert);
	}
	public static void applyMagnetSuppression(Entity entity, TileEntity tile)
	{
		if(entity!=null && tile instanceof IConveyorTile)
			for(BiConsumer<Entity, IConveyorTile> function : magnetSuppression)
				function.accept(entity, (IConveyorTile)tile);
	}
	public static void revertMagnetSuppression(Entity entity, TileEntity tile)
	{
		if(entity!=null && tile instanceof IConveyorTile)
			for(BiConsumer<Entity, IConveyorTile> function : magnetSuppressionReverse)
				function.accept(entity, (IConveyorTile)tile);
	}

	/** @return the tile entity at a position, without loading its chunk */
	public static TileEntity getTile(World world, int x, int y, int z)
	{
		return world.blockExists(x, y, z)?world.getTileEntity(x, y, z): null;
	}
	/**
	 * @param x, y, z the position beside a conveyor
	 * @param side    the side of the conveyor that this is at
	 * @return whether nothing comes in from there, so that the conveyor has a wall
	 */
	public static boolean hasWall(World world, int x, int y, int z, ForgeDirection side)
	{
		TileEntity tile = getTile(world, x, y, z);
		if(tile instanceof IConveyorAttachable)
		{
			boolean enters = false;
			for(ForgeDirection output : ((IConveyorAttachable)tile).getOutputDirections())
				if(output==side.getOpposite())
					enters = true;
				else if(output==ForgeDirection.UP)
					enters = false;
			return !enters;
		}
		tile = getTile(world, x, y-1, z);
		if(tile instanceof IConveyorAttachable)
		{
			int matches = 0;
			for(ForgeDirection output : ((IConveyorAttachable)tile).getOutputDirections())
				if(output==side.getOpposite() || output==ForgeDirection.UP)
					matches++;
			return matches<2;
		}
		return true;
	}
	/** @return whether a conveyor brings something in from a side of this position, from the same height or from below */
	public static boolean isFedFrom(World world, int x, int y, int z, ForgeDirection side)
	{
		return isFedBy(getTile(world, x+side.offsetX, y, z+side.offsetZ), side, false) || isFedBy(getTile(world, x+side.offsetX, y-1, z+side.offsetZ), side, true);
	}
	private static boolean isFedBy(TileEntity tile, ForgeDirection side, boolean below)
	{
		if(!(tile instanceof IConveyorTile))
			return false;
		boolean enters = false, up = false;
		for(ForgeDirection output : ((IConveyorTile)tile).getOutputDirections())
		{
			enters |= output==side.getOpposite();
			up |= output==ForgeDirection.UP;
		}
		return enters && (up || !below);
	}
}
