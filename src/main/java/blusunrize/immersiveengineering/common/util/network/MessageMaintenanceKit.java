package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.common.gui.ContainerMaintenanceKit;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

/** A setting of the tool in the maintenance kit was changed */
public class MessageMaintenanceKit implements IMessage
{
	private NBTTagCompound data;

	public MessageMaintenanceKit(NBTTagCompound data)
	{
		this.data = data;
	}
	public MessageMaintenanceKit()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		data = ByteBufUtils.readTag(buf);
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		ByteBufUtils.writeTag(buf, data);
	}

	public static class Handler implements IMessageHandler<MessageMaintenanceKit, IMessage>
	{
		@Override
		public IMessage onMessage(MessageMaintenanceKit message, MessageContext ctx)
		{
			EntityPlayerMP player = ctx.getServerHandler().playerEntity;
			ServerNetworkTaskQueue.enqueue(player, () -> {
				if(player.openContainer instanceof ContainerMaintenanceKit)
					((ContainerMaintenanceKit)player.openContainer).applyConfig(message.data);
			});
			return null;
		}
	}
}
