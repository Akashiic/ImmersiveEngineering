package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.util.Utils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

/** The head of a child is replaced with a firework */
public class MessageBirthdayParty implements IMessage
{
	private int entity;

	public MessageBirthdayParty(Entity entity)
	{
		this.entity = entity.getEntityId();
	}
	public MessageBirthdayParty()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		entity = buf.readInt();
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(entity);
	}

	public static class Handler implements IMessageHandler<MessageBirthdayParty, IMessage>
	{
		@Override
		public IMessage onMessage(MessageBirthdayParty message, MessageContext ctx)
		{
			World world = ImmersiveEngineering.proxy.getClientPlayer().worldObj;
			Entity entity = world.getEntityByID(message.entity);
			if(entity instanceof EntityLivingBase)
			{
				world.makeFireworks(entity.posX, entity.posY, entity.posZ, 0, 0, 0, Utils.getRandomFireworkExplosion(world.rand, 4));
				entity.getEntityData().setBoolean("headshot", true);
			}
			return null;
		}
	}
}
