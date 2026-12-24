package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.wires.Connection;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** A wire that a player has to know about, or to forget */
public class MessageWireSync implements IMessage
{
	public enum Operation
	{
		ADD, REMOVE, UPDATE
	}

	public Connection connection;
	public Operation operation;
	public int dimension;

	public MessageWireSync(Connection connection, Operation operation, int dimension)
	{
		this.connection = connection;
		this.operation = operation;
		this.dimension = dimension;
	}
	public MessageWireSync()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		dimension = buf.readInt();
		operation = Operation.values()[buf.readByte()];
		connection = new Connection(ByteBufUtils.readTag(buf));
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(dimension);
		buf.writeByte(operation.ordinal());
		ByteBufUtils.writeTag(buf, connection.toNBT());
	}

	public static class Handler implements IMessageHandler<MessageWireSync, IMessage>
	{
		@Override
		public IMessage onMessage(MessageWireSync message, MessageContext ctx)
		{
			ImmersiveEngineering.proxy.receiveWire(message);
			return null;
		}
	}
}
