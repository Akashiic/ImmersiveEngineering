package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.common.items.ItemRevolver;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

/** The player turns the cylinder of the held revolver by hand */
public class MessageRevolverRotate implements IMessage
{
	private boolean forward;

	public MessageRevolverRotate(boolean forward)
	{
		this.forward = forward;
	}
	public MessageRevolverRotate()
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

	public static class Handler implements IMessageHandler<MessageRevolverRotate, IMessage>
	{
		@Override
		public IMessage onMessage(MessageRevolverRotate message, MessageContext ctx)
		{
			EntityPlayerMP player = ctx.getServerHandler().playerEntity;
			ServerNetworkTaskQueue.enqueue(player, () -> {
				ItemStack held = player.getCurrentEquippedItem();
				if(held!=null&&held.getItem() instanceof ItemRevolver)
					((ItemRevolver)held.getItem()).rotateCylinder(held, player, message.forward);
			});
			return null;
		}
	}
}
