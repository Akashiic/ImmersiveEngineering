package blusunrize.immersiveengineering.api.wires;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

public interface IWireCoil
{
	WireType getWireType(ItemStack stack);
	/** @return whether this coil in particular fits there; the tile was asked already */
	boolean canConnectCable(ItemStack stack, TileEntity target);
	int getMaxLength(ItemStack stack);
	/** Takes the wire for a new connection from the stack */
	void consumeWire(ItemStack stack, int length);
}
