package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.IChatComponent;

/** A short text above the hotbar, where it does not fill the chat */
public class MessageStatus implements IMessage
{
	private IChatComponent text;

	private MessageStatus(IChatComponent text)
	{
		this.text = text;
	}
	public MessageStatus()
	{
	}

	/** Works on both sides, but only shows it once if called on both */
	public static void show(EntityPlayer player, IChatComponent text)
	{
		if(player instanceof EntityPlayerMP)
			ImmersiveEngineering.packetHandler.sendTo(new MessageStatus(text), (EntityPlayerMP)player);
		else if(player.worldObj.isRemote)
			ImmersiveEngineering.proxy.showStatus(text);
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		text = IChatComponent.Serializer.func_150699_a(ByteBufUtils.readUTF8String(buf));
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		ByteBufUtils.writeUTF8String(buf, IChatComponent.Serializer.func_150696_a(text));
	}

	public static class Handler implements IMessageHandler<MessageStatus, IMessage>
	{
		@Override
		public IMessage onMessage(MessageStatus message, MessageContext ctx)
		{
			ImmersiveEngineering.proxy.showStatus(message.text);
			return null;
		}
	}
}
