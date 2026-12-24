package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.common.items.ItemShield;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** The glove of a shield pulls it into the hand from a slot, or puts it back with -1 */
public class MessageMagnetEquip implements IMessage
{
	private int fetchSlot;

	public MessageMagnetEquip(int fetchSlot)
	{
		this.fetchSlot = fetchSlot;
	}
	public MessageMagnetEquip()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		fetchSlot = buf.readInt();
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(fetchSlot);
	}

	public static class Handler implements IMessageHandler<MessageMagnetEquip, IMessage>
	{
		@Override
		public IMessage onMessage(MessageMagnetEquip message, MessageContext ctx)
		{
			EntityPlayerMP player = ctx.getServerHandler().playerEntity;
			ServerNetworkTaskQueue.enqueue(player, () -> ItemShield.swapByMagnet(player, message.fetchSlot));
			return null;
		}
	}
}
