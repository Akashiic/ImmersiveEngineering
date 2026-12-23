package blusunrize.immersiveengineering.common.util.network;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.items.ItemSpeedloader;

public class MessageSpeedloaderSync implements IMessage
{
	int slot;
	public MessageSpeedloaderSync(int slot)
	{
		this.slot = slot;
	}
	public MessageSpeedloaderSync()
	{
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		slot = buf.readByte();
	}

	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeByte(slot);
	}

	public static class Handler implements IMessageHandler<MessageSpeedloaderSync, IMessage>
	{
		@Override
		public IMessage onMessage(MessageSpeedloaderSync message, MessageContext ctx)
		{
			if (FMLCommonHandler.instance().getEffectiveSide()==Side.CLIENT)
			{
				EntityPlayer player = ImmersiveEngineering.proxy.getClientPlayer();
				player.playSound("immersiveengineering:revolver_reload", 1, 1);
				ItemStack loader = player.inventory.getStackInSlot(message.slot);
				if(loader!=null && loader.getItem() instanceof ItemSpeedloader)
					((ItemSpeedloader)loader.getItem()).setContainedItems(loader, new ItemStack[8]);
			}
			return null;
		}
	}
}
