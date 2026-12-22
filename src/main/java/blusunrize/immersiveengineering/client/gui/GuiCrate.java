package blusunrize.immersiveengineering.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWoodenCrate;
import blusunrize.immersiveengineering.common.entities.EntityMinecartCrate;
import blusunrize.immersiveengineering.common.gui.ContainerCrate;

public class GuiCrate extends GuiNamed<TileEntityWoodenCrate>
{
	private final EntityMinecartCrate cart;
	public GuiCrate(InventoryPlayer player, TileEntityWoodenCrate crate)
	{
		this(new ContainerCrate(player, crate), null);
	}
	public GuiCrate(InventoryPlayer player, EntityMinecartCrate cart)
	{
		this(new ContainerCrate(player, cart.getContents(), cart), cart);
	}
	private GuiCrate(ContainerCrate container, EntityMinecartCrate cart)
	{
		super(container, "crate", ContainerCrate.MAX_NAME_LENGTH);
		this.cart = cart;
		ySize = 168;
	}
	@Override
	protected String getName()
	{
		return cart!=null?cart.getCommandSenderName(): machine.hasCustomInventoryName()?machine.getInventoryName(): new ItemStack(machine.getBlockType()).getDisplayName();
	}
	@Override
	protected void setName(String name)
	{
		//Carts are named with an anvil
		if(cart!=null)
			return;
		NBTTagCompound message = new NBTTagCompound();
		message.setString("name", name);
		sendToServer(message);
	}
}
