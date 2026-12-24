package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry.ShaderRegistryEntry;
import blusunrize.immersiveengineering.common.util.Utils;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/** The pages about shaders ask which ones the player has, and for new ones */
public class MessageShaderManual implements IMessage
{
	public enum MessageType
	{
		/** From the client without shaders, and back with all that the player has */
		SYNC,
		/** Only in creative mode */
		UNLOCK,
		SPAWN
	}

	private MessageType type;
	private Collection<ResourceLocation> shaders;

	public MessageShaderManual()
	{
	}
	public MessageShaderManual(MessageType type, Collection<ResourceLocation> shaders)
	{
		this.type = type;
		this.shaders = shaders;
	}
	public MessageShaderManual(MessageType type)
	{
		this(type, Collections.<ResourceLocation>emptyList());
	}
	public MessageShaderManual(MessageType type, ResourceLocation shader)
	{
		this(type, Collections.singletonList(shader));
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		type = MessageType.values()[buf.readUnsignedByte()%MessageType.values().length];
		List<ResourceLocation> read = new ArrayList<ResourceLocation>();
		int count = buf.readUnsignedShort();
		for(int i = 0; i<count; i++)
			read.add(new ResourceLocation(ByteBufUtils.readUTF8String(buf)));
		shaders = read;
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeByte(type.ordinal());
		buf.writeShort(shaders.size());
		for(ResourceLocation shader : shaders)
			ByteBufUtils.writeUTF8String(buf, shader.toString());
	}

	private void handleFor(EntityPlayerMP player)
	{
		if(type==MessageType.SYNC)
		{
			ImmersiveEngineering.packetHandler.sendTo(
					new MessageShaderManual(MessageType.SYNC, new ArrayList<ResourceLocation>(ShaderRegistry.receivedShaders.get(player.getUniqueID()))), player);
			return;
		}
		ShaderRegistryEntry shader = shaders.isEmpty()?null: ShaderRegistry.shaderRegistry.get(shaders.iterator().next());
		if(shader==null)
			return;
		boolean creative = player.capabilities.isCreativeMode;
		boolean known = ShaderRegistry.receivedShaders.get(player.getUniqueID()).contains(shader.getName());
		if(type==MessageType.UNLOCK&&creative&&!known)
			ShaderRegistry.receivedShaders.put(player.getUniqueID(), shader.getName());
		else if(type==MessageType.SPAWN&&known&&(creative||Utils.hasPlayerIngredient(player, shader.replicationCost.get())))
		{
			if(!creative)
				Utils.consumePlayerIngredient(player, shader.replicationCost.get());
			EntityItem item = player.dropPlayerItemWithRandomChoice(ShaderRegistry.makeShaderStack(shader.getName()), false);
			if(item!=null)
			{
				item.delayBeforeCanPickup = 0;
				item.func_145797_a(player.getCommandSenderName());
			}
		}
	}

	public static class ServerHandler implements IMessageHandler<MessageShaderManual, IMessage>
	{
		@Override
		public IMessage onMessage(MessageShaderManual message, MessageContext ctx)
		{
			EntityPlayerMP player = ctx.getServerHandler().playerEntity;
			ServerNetworkTaskQueue.enqueue(player, () -> message.handleFor(player));
			return null;
		}
	}
	public static class ClientHandler implements IMessageHandler<MessageShaderManual, IMessage>
	{
		@Override
		public IMessage onMessage(MessageShaderManual message, MessageContext ctx)
		{
			ImmersiveEngineering.proxy.receiveShaders(message.shaders);
			return null;
		}
	}
}
