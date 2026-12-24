package blusunrize.immersiveengineering.common.gui;

import invtweaks.api.container.ChestContainer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWoodenCrate;
import blusunrize.immersiveengineering.common.util.inventory.CrateVariant;

@ChestContainer
public class ContainerCrate extends ContainerMachine<TileEntityWoodenCrate>
{
	public static final int MAX_NAME_LENGTH = 30;
	/** What the crate is on, or null for a block */
	private final Entity cart;
	public ContainerCrate(InventoryPlayer player, TileEntityWoodenCrate crate)
	{
		this(player, crate, null);
	}
	public ContainerCrate(InventoryPlayer player, TileEntityWoodenCrate crate, Entity cart)
	{
		super(crate);
		this.cart = cart;
		for(int i=0; i<CrateVariant.SLOTS; i++)
			addSlotToContainer(new IESlot.Filtered(this, crate.inventory, i, 8+i%9*18, 18+i/9*18));
		addPlayerSlots(player, 8, 87);
	}
	@Override
	public boolean canInteractWith(EntityPlayer player)
	{
		return cart==null?super.canInteractWith(player): !cart.isDead && cart.getDistanceSqToEntity(player)<64;
	}
}
