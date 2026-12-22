package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.util.inventory.Inventories;

/** Gives those with an empty hand something from the inventory behind it */
public class TileEntityHatch extends TileEntityDevice
{
	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(turn(box(.1875, .1875, .875, .8125, .8125, 1.0625), getFacing()));
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(player.getCurrentEquippedItem()!=null)
			return false;
		ForgeDirection dir = getDirection().getOpposite();
		IInventory inventory = Inventories.at(worldObj, xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ);
		if(inventory==null)
			return false;
		if(!worldObj.isRemote)
		{
			ItemStack taken = Inventories.extract(inventory, getFacing(), null, 64, false);
			if(taken==null)
				return false;
			player.setCurrentItemOrArmor(0, taken);
			player.inventory.markDirty();
			player.inventoryContainer.detectAndSendChanges();
		}
		return true;
	}
}
