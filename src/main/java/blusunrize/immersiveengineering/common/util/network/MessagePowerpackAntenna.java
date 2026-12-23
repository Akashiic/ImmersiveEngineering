package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.ChunkCoordinates;

import java.util.UUID;

/** The antenna on the back of a player touches a wire, or doesn't any more */
public class MessagePowerpackAntenna implements IMessage
{
	public UUID player;
	public boolean remove;
	public ChunkCoordinates from;
	public ChunkCoordinates to;

	public MessagePowerpackAntenna(UUID player, boolean remove, ChunkCoordinates from, ChunkCoordinates to)
	{
		this.player = player;
		this.remove = remove;
		this.from = from;
		this.to = to;
	}
	public MessagePowerpackAntenna()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		player = new UUID(buf.readLong(), buf.readLong());
		remove = buf.readBoolean();
		from = new ChunkCoordinates(buf.readInt(), buf.readInt(), buf.readInt());
		to = new ChunkCoordinates(buf.readInt(), buf.readInt(), buf.readInt());
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeLong(player.getMostSignificantBits());
		buf.writeLong(player.getLeastSignificantBits());
		buf.writeBoolean(remove);
		for(ChunkCoordinates end : new ChunkCoordinates[]{from, to})
		{
			buf.writeInt(end.posX);
			buf.writeInt(end.posY);
			buf.writeInt(end.posZ);
		}
	}

	public static class Handler implements IMessageHandler<MessagePowerpackAntenna, IMessage>
	{
		@Override
		public IMessage onMessage(MessagePowerpackAntenna message, MessageContext ctx)
		{
			ImmersiveEngineering.proxy.receiveAntenna(message);
			return null;
		}
	}
}
