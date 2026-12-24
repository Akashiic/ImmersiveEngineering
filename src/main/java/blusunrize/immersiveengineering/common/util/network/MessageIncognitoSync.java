package blusunrize.immersiveengineering.common.util.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import blusunrize.immersiveengineering.ImmersiveEngineering;

/** Tells whether a player hides in a crate */
public class MessageIncognitoSync implements IMessage
{
	private int entity;
	private boolean hidden;
	public MessageIncognitoSync(int entity, boolean hidden)
	{
		this.entity = entity;
		this.hidden = hidden;
	}
	public MessageIncognitoSync()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		entity = buf.readInt();
		hidden = buf.readBoolean();
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(entity);
		buf.writeBoolean(hidden);
	}

	public static class Handler implements IMessageHandler<MessageIncognitoSync, IMessage>
	{
		@Override
		public IMessage onMessage(MessageIncognitoSync message, MessageContext ctx)
		{
			ImmersiveEngineering.proxy.setPlayerHidden(message.entity, message.hidden);
			return null;
		}
	}
}
