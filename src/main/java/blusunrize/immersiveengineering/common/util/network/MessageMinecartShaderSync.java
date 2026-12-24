package blusunrize.immersiveengineering.common.util.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.entities.EntityPropertiesShaderCart;

/** Asks for the shader of a minecart, or tells it */
public class MessageMinecartShaderSync implements IMessage
{
	private int entityID;
	private String shader = "";

	public MessageMinecartShaderSync(Entity entity)
	{
		entityID = entity.getEntityId();
		EntityPropertiesShaderCart properties = EntityPropertiesShaderCart.get(entity);
		if(properties!=null&&properties.getShader()!=null)
			shader = properties.getShader().toString();
	}
	public MessageMinecartShaderSync()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		entityID = buf.readInt();
		shader = ByteBufUtils.readUTF8String(buf);
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(entityID);
		ByteBufUtils.writeUTF8String(buf, shader);
	}

	public static class HandlerServer implements IMessageHandler<MessageMinecartShaderSync, IMessage>
	{
		@Override
		public IMessage onMessage(MessageMinecartShaderSync message, MessageContext ctx)
		{
			EntityPlayerMP player = ctx.getServerHandler().playerEntity;
			ServerNetworkTaskQueue.enqueue(player, () -> {
				Entity cart = player.worldObj.getEntityByID(message.entityID);
				if(EntityPropertiesShaderCart.get(cart)!=null)
					ImmersiveEngineering.packetHandler.sendTo(new MessageMinecartShaderSync(cart), player);
			});
			return null;
		}
	}
	public static class HandlerClient implements IMessageHandler<MessageMinecartShaderSync, IMessage>
	{
		@Override
		public IMessage onMessage(MessageMinecartShaderSync message, MessageContext ctx)
		{
			World world = ImmersiveEngineering.proxy.getClientWorld();
			EntityPropertiesShaderCart properties = world==null?null: EntityPropertiesShaderCart.get(world.getEntityByID(message.entityID));
			if(properties!=null)
				properties.setShader(message.shader.isEmpty()?null: new ResourceLocation(message.shader));
			return null;
		}
	}
}
