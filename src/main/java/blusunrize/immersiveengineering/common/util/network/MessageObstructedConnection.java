package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.wires.Connection;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.ChunkCoordinates;

import java.util.ArrayList;
import java.util.Collection;

/** Shows a player why a wire could not be placed */
public class MessageObstructedConnection implements IMessage
{
	private Connection connection;
	private Collection<ChunkCoordinates> blocking;

	public MessageObstructedConnection(Connection connection, Collection<ChunkCoordinates> blocking)
	{
		this.connection = connection;
		this.blocking = blocking;
	}
	public MessageObstructedConnection()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		connection = new Connection(ByteBufUtils.readTag(buf));
		int count = buf.readUnsignedShort();
		blocking = new ArrayList<ChunkCoordinates>();
		for(int i=0; i<count; i++)
			blocking.add(new ChunkCoordinates(buf.readInt(), buf.readInt(), buf.readInt()));
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		ByteBufUtils.writeTag(buf, connection.toNBT());
		buf.writeShort(blocking.size());
		for(ChunkCoordinates pos : blocking)
		{
			buf.writeInt(pos.posX);
			buf.writeInt(pos.posY);
			buf.writeInt(pos.posZ);
		}
	}

	public static class Handler implements IMessageHandler<MessageObstructedConnection, IMessage>
	{
		@Override
		public IMessage onMessage(MessageObstructedConnection message, MessageContext ctx)
		{
			ImmersiveEngineering.proxy.showObstructedWire(message.connection, message.blocking);
			return null;
		}
	}
}
