package blusunrize.immersiveengineering.api.wires;

import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.localhandlers.ILocalHandlerProvider;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;

import java.util.Collection;

/**
 * @author BluSunrize - 08.03.2015<br>
 * An interface to be implemented by TileEntities, to allow them to connect to the IE net
 */
public interface IImmersiveConnectable extends ILocalHandlerProvider
{
	/**
	 * @return if wires can directly connect to this
	 */
	boolean canConnect();

	/**
	 * @return the block to do the connection check for.<br>For multiblocks like transformers
	 */
	ChunkCoordinates getConnectionMaster(WireType cableType, TargetingInfo target);

	/**
	 * @param offset from the master to the block that was clicked
	 * @return whether you can connect the given CableType to the tile
	 */
	boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset);

	/**
	 * fired when a cable is attached, use to limit the cables attached to one type
	 */
	void connectCable(WireType cableType, ConnectionPoint target, IImmersiveConnectable other, ConnectionPoint otherTarget);

	/**
	 * @return the point that the player means, or null
	 */
	ConnectionPoint getTargetedPoint(TargetingInfo info, ChunkCoordinates offset);

	/**
	 * used to reset the CableType limiter of the tile, provided it matches the given argument
	 * acts as a wildcard, meaning if connection is null, you /always/ reset the limiter
	 */
	void removeCable(Connection connection, ConnectionPoint attachedPoint);

	/**
	 * @return Where the cable should attach
	 */
	Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type);

	/**
	 * @return the blocks that never stand in the way of a wire to this
	 */
	Collection<ChunkCoordinates> getIgnored(IImmersiveConnectable other);

	Collection<ConnectionPoint> getConnectionPoints();

	/**
	 * @return the connections between the own points
	 */
	Collection<Connection> getInternalConnections();

	/**
	 * @return whether this stands in for a tile in a chunk that is not loaded
	 */
	boolean isProxy();

	ChunkCoordinates getPosition();
}
