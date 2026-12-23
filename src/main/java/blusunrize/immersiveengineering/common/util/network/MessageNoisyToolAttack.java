package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.client.NoisyToolSounds;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

/** Somebody hits with a tool that has a motor */
public class MessageNoisyToolAttack implements IMessage
{
	private int holder;

	public MessageNoisyToolAttack(EntityLivingBase holder)
	{
		this.holder = holder.getEntityId();
	}
	public MessageNoisyToolAttack()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		holder = buf.readInt();
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(holder);
	}

	public static class Handler implements IMessageHandler<MessageNoisyToolAttack, IMessage>
	{
		@Override
		public IMessage onMessage(MessageNoisyToolAttack message, MessageContext ctx)
		{
			Minecraft mc = Minecraft.getMinecraft();
			mc.func_152344_a(() -> {
				Entity entity = mc.theWorld==null?null: mc.theWorld.getEntityByID(message.holder);
				if(entity instanceof EntityLivingBase)
					NoisyToolSounds.attack((EntityLivingBase)entity);
			});
			return null;
		}
	}
}
