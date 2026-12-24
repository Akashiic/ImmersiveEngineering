package blusunrize.immersiveengineering.common.util.network;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.items.VoltmeterReading;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

/** The client asks for a measurement with the position alone, and gets the same back with the values */
public class MessageVoltmeter implements IMessage
{
	private VoltmeterReading reading = new VoltmeterReading();

	public MessageVoltmeter()
	{
	}
	public MessageVoltmeter(VoltmeterReading reading)
	{
		this.reading = reading;
	}
	public MessageVoltmeter(int x, int y, int z)
	{
		reading.x = x;
		reading.y = y;
		reading.z = z;
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		reading.x = buf.readInt();
		reading.y = buf.readInt();
		reading.z = buf.readInt();
		if(buf.readBoolean())
			reading.energy = new int[]{buf.readInt(), buf.readInt()};
		int channels = buf.readByte();
		if(channels>=0)
		{
			reading.redstone = new int[channels][];
			for(int i=0; i<channels; i++)
				reading.redstone[i] = new int[]{buf.readByte(), buf.readByte()};
		}
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(reading.x).writeInt(reading.y).writeInt(reading.z);
		buf.writeBoolean(reading.energy!=null);
		if(reading.energy!=null)
			buf.writeInt(reading.energy[0]).writeInt(reading.energy[1]);
		buf.writeByte(reading.redstone==null?-1: reading.redstone.length);
		if(reading.redstone!=null)
			for(int[] level : reading.redstone)
				buf.writeByte(level[0]).writeByte(level[1]);
	}

	public static class HandlerServer implements IMessageHandler<MessageVoltmeter, IMessage>
	{
		@Override
		public IMessage onMessage(MessageVoltmeter message, MessageContext ctx)
		{
			EntityPlayerMP player = ctx.getServerHandler().playerEntity;
			VoltmeterReading asked = message.reading;
			ServerNetworkTaskQueue.enqueue(player, () -> ImmersiveEngineering.packetHandler.sendTo(
					new MessageVoltmeter(VoltmeterReading.of(player.worldObj, asked.x, asked.y, asked.z)), player));
			return null;
		}
	}
	public static class HandlerClient implements IMessageHandler<MessageVoltmeter, IMessage>
	{
		@Override
		public IMessage onMessage(MessageVoltmeter message, MessageContext ctx)
		{
			EntityPlayer player = ImmersiveEngineering.proxy.getClientPlayer();
			if(player!=null)
			{
				message.reading.time = player.worldObj.getTotalWorldTime();
				VoltmeterReading.latest = message.reading;
			}
			return null;
		}
	}
}
