package blusunrize.immersiveengineering.common.util.network;

import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;

/** A jagged ring of light that shaders and other things make */
public class MessageFractal implements IMessage
{
	/** The colours of the outside and the inside */
	public static final int[] ORANGE = {0x80f78034, 0xbffff7de};
	public static final int[] RED = {0x80c94f4f, 0xbffff7de};
	public static final int[] LIGHTNING = {0xbf4d4a98, 0xffffffff};
	private static final double RANGE = 32;

	private final double[] numbers = new double[7];
	private final int[] colours = new int[2];

	private MessageFractal(Vec3 pos, Vec3 dir, double scale, int[] colours)
	{
		numbers[0] = pos.xCoord;
		numbers[1] = pos.yCoord;
		numbers[2] = pos.zCoord;
		numbers[3] = dir.xCoord;
		numbers[4] = dir.yCoord;
		numbers[5] = dir.zCoord;
		numbers[6] = scale;
		this.colours[0] = colours[0];
		this.colours[1] = colours[1];
	}
	public MessageFractal()
	{
	}

	/** Shows it to all players who are near */
	public static void send(World world, Vec3 pos, Vec3 dir, double scale, int[] colours)
	{
		if(!world.isRemote)
			ImmersiveEngineering.packetHandler.sendToAllAround(new MessageFractal(pos, dir, scale, colours), new TargetPoint(world.provider.dimensionId, pos.xCoord, pos.yCoord, pos.zCoord, RANGE));
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		for(int i = 0; i < numbers.length; i++)
			numbers[i] = buf.readDouble();
		for(int i = 0; i < 2; i++)
			colours[i] = buf.readInt();
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		for(double number : numbers)
			buf.writeDouble(number);
		for(int colour : colours)
			buf.writeInt(colour);
	}

	public static class Handler implements IMessageHandler<MessageFractal, IMessage>
	{
		@Override
		public IMessage onMessage(MessageFractal message, MessageContext ctx)
		{
			double[] n = message.numbers;
			ImmersiveEngineering.proxy.spawnFractalFX(n[0], n[1], n[2], Vec3.createVectorHelper(n[3], n[4], n[5]), n[6], message.colours[0], message.colours[1]);
			return null;
		}
	}
}
