package blusunrize.immersiveengineering.common.util.network;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.Utils;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

/** Sets slots of the open container that only show items */
public class MessageGhostSlots implements IMessage
{
	private Map<Integer, ItemStack> slots;

	/** @param slots null empties a slot */
	public MessageGhostSlots(Map<Integer, ItemStack> slots)
	{
		this.slots = slots;
	}
	public MessageGhostSlots()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		slots = new HashMap<Integer, ItemStack>();
		int count = buf.readUnsignedByte();
		for(int i = 0; i < count; i++)
			slots.put((int)buf.readShort(), ByteBufUtils.readItemStack(buf));
	}
	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeByte(slots.size());
		for(Entry<Integer, ItemStack> slot : slots.entrySet())
		{
			buf.writeShort(slot.getKey());
			ByteBufUtils.writeItemStack(buf, slot.getValue());
		}
	}

	public static class Handler implements IMessageHandler<MessageGhostSlots, IMessage>
	{
		@Override
		public IMessage onMessage(MessageGhostSlots message, MessageContext context)
		{
			EntityPlayerMP player = context.getServerHandler().playerEntity;
			ServerNetworkTaskQueue.enqueue(player, () -> {
				Container container = player.openContainer;
				for(Entry<Integer, ItemStack> slot : message.slots.entrySet())
				{
					int id = slot.getKey();
					if(id<0||id>=container.inventorySlots.size()||!(container.getSlot(id) instanceof IESlot.Ghost))
						continue;
					ItemStack stack = slot.getValue();
					int limit = container.getSlot(id).getSlotStackLimit();
					container.getSlot(id).putStack(stack==null?null: Utils.copyStackWithAmount(stack, Math.max(1, Math.min(limit, stack.stackSize))));
				}
				container.detectAndSendChanges();
			});
			return null;
		}
	}
}
