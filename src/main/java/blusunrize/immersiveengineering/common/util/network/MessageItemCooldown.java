package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.Item;

/** The player can't use an item for some time, because of something that only the server knows about */
public class MessageItemCooldown implements IMessage
{
	private int item;
	private int ticks;

	public MessageItemCooldown(Item item, int ticks)
	{
		this.item = Item.getIdFromItem(item);
		this.ticks = ticks;
	}
	public MessageItemCooldown()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		item = buf.readInt();
		ticks = buf.readInt();
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(item);
		buf.writeInt(ticks);
	}

	public static class Handler implements IMessageHandler<MessageItemCooldown, IMessage>
	{
		@Override
		public IMessage onMessage(MessageItemCooldown message, MessageContext ctx)
		{
			ImmersiveEngineering.proxy.startItemCooldown(Item.getItemById(message.item), message.ticks);
			return null;
		}
	}
}
