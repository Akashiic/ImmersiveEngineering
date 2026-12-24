package blusunrize.immersiveengineering.common.util.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.common.entities.EntitySkylineHook;

/** Tells the rider where a skyhook is */
public class MessageSkyhookSync implements IMessage
{
	private int entity;
	private Connection connection;
	private ConnectionPoint start;
	private double linePos;
	private double speed;

	public MessageSkyhookSync(EntitySkylineHook hook, Connection connection, ConnectionPoint start, double linePos, double speed)
	{
		this.entity = hook.getEntityId();
		this.connection = connection;
		this.start = start;
		this.linePos = linePos;
		this.speed = speed;
	}
	public MessageSkyhookSync()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		entity = buf.readInt();
		connection = new Connection(ByteBufUtils.readTag(buf));
		start = buf.readBoolean()?connection.getEndA(): connection.getEndB();
		linePos = buf.readDouble();
		speed = buf.readDouble();
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(entity);
		ByteBufUtils.writeTag(buf, connection.toNBT());
		buf.writeBoolean(connection.getEndA().equals(start));
		buf.writeDouble(linePos);
		buf.writeDouble(speed);
	}
	/** @param hook what has the number of the entity on this side */
	public void applyTo(World world)
	{
		Entity hook = world==null?null: world.getEntityByID(entity);
		if(hook instanceof EntitySkylineHook)
			((EntitySkylineHook)hook).setConnectionAndPos(connection, start, linePos, speed);
	}

	public static class Handler implements IMessageHandler<MessageSkyhookSync, IMessage>
	{
		@Override
		public IMessage onMessage(MessageSkyhookSync message, MessageContext ctx)
		{
			ImmersiveEngineering.proxy.receiveSkyhook(message);
			return null;
		}
	}
}
