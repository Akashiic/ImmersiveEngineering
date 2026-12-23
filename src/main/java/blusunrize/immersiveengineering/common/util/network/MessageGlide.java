package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.common.util.GliderFlight;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** The player opens their glider, or lights a rocket while they fly with it */
public class MessageGlide implements IMessage
{
	private boolean rocket;

	public MessageGlide(boolean rocket)
	{
		this.rocket = rocket;
	}
	public MessageGlide()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		rocket = buf.readBoolean();
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeBoolean(rocket);
	}

	public static class Handler implements IMessageHandler<MessageGlide, IMessage>
	{
		@Override
		public IMessage onMessage(MessageGlide message, MessageContext ctx)
		{
			EntityPlayerMP player = ctx.getServerHandler().playerEntity;
			ServerNetworkTaskQueue.enqueue(player, () -> {
				if(message.rocket)
					GliderFlight.useRocket(player);
				else
					GliderFlight.start(player);
			});
			return null;
		}
	}
}
