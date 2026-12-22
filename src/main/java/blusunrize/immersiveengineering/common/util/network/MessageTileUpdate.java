package blusunrize.immersiveengineering.common.util.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

/** Tells players near a device about something that just happens there */
public class MessageTileUpdate implements IMessage
{
	private int x;
	private int y;
	private int z;
	private NBTTagCompound nbt;

	public MessageTileUpdate()
	{
	}
	private MessageTileUpdate(TileEntity tile, NBTTagCompound nbt)
	{
		x = tile.xCoord;
		y = tile.yCoord;
		z = tile.zCoord;
		this.nbt = nbt;
	}
	public static void send(TileEntityDevice tile, NBTTagCompound nbt)
	{
		ImmersiveEngineering.packetHandler.sendToAllAround(new MessageTileUpdate(tile, nbt),
				new TargetPoint(tile.getWorldObj().provider.dimensionId, tile.xCoord+.5, tile.yCoord+.5, tile.zCoord+.5, 128));
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		x = buf.readInt();
		y = buf.readInt();
		z = buf.readInt();
		nbt = ByteBufUtils.readTag(buf);
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(x);
		buf.writeInt(y);
		buf.writeInt(z);
		ByteBufUtils.writeTag(buf, nbt);
	}

	public static class Handler implements IMessageHandler<MessageTileUpdate, IMessage>
	{
		@Override
		public IMessage onMessage(MessageTileUpdate message, MessageContext ctx)
		{
			World world = ImmersiveEngineering.proxy.getClientWorld();
			TileEntity tile = world==null || !world.blockExists(message.x, message.y, message.z)?null: world.getTileEntity(message.x, message.y, message.z);
			if(tile instanceof TileEntityDevice)
				((TileEntityDevice)tile).receiveMessageFromServer(message.nbt);
			return null;
		}
	}
}
