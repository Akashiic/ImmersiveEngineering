package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.api.tool.IScrollwheel;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

/** The player sneaks and turns the mouse wheel with an item that uses it */
public class MessageScrollwheelItem implements IMessage
{
	private boolean forward;

	public MessageScrollwheelItem(boolean forward)
	{
		this.forward = forward;
	}
	public MessageScrollwheelItem()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		forward = buf.readBoolean();
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeBoolean(forward);
	}

	public static class Handler implements IMessageHandler<MessageScrollwheelItem, IMessage>
	{
		@Override
		public IMessage onMessage(MessageScrollwheelItem message, MessageContext ctx)
		{
			EntityPlayerMP player = ctx.getServerHandler().playerEntity;
			ServerNetworkTaskQueue.enqueue(player, () -> {
				ItemStack held = player.getCurrentEquippedItem();
				if(held!=null&&held.getItem() instanceof IScrollwheel)
					((IScrollwheel)held.getItem()).onScrollwheel(held, player, message.forward);
			});
			return null;
		}
	}
}
