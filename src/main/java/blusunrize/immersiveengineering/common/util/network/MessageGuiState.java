package blusunrize.immersiveengineering.common.util.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.ImmersiveEngineering;

/** Tells a player what the machine does whose GUI is open */
public class MessageGuiState implements IMessage
{
	private int windowId;
	private NBTTagCompound state;

	public MessageGuiState(int windowId, NBTTagCompound state)
	{
		this.windowId = windowId;
		this.state = state;
	}
	public MessageGuiState()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		windowId = buf.readInt();
		state = ByteBufUtils.readTag(buf);
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(windowId);
		ByteBufUtils.writeTag(buf, state);
	}

	public static class Handler implements IMessageHandler<MessageGuiState, IMessage>
	{
		@Override
		public IMessage onMessage(MessageGuiState message, MessageContext ctx)
		{
			ImmersiveEngineering.proxy.receiveGuiState(message.windowId, message.state);
			return null;
		}
	}
}
