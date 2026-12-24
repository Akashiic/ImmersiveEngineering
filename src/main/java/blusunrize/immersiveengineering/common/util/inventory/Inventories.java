package blusunrize.immersiveengineering.common.util.inventory;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraft.inventory.InventoryLargeChest;
import java.util.function.Predicate;
import java.util.stream.IntStream;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.util.Utils;

/** What pipes and hoppers do with the inventories beside them */
public class Inventories
{
	/** @return the inventory of a block, with both halves of a chest, or null */
	public static IInventory at(World world, int x, int y, int z)
	{
		if(!world.blockExists(x, y, z))
			return null;
		Block block = world.getBlock(x, y, z);
		if(block instanceof BlockChest)
			return getChest(world, x, y, z, block);
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof IInventory?(IInventory)tile: null;
	}
	/** The vanilla way to get both halves returns nothing when something is on top of the chest */
	private static IInventory getChest(World world, int x, int y, int z, Block block)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		if(!(tile instanceof IInventory))
			return null;
		for(int side=2; side<6; side++)
		{
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			if(world.getBlock(x+direction.offsetX, y, z+direction.offsetZ)!=block)
				continue;
			TileEntity other = world.getTileEntity(x+direction.offsetX, y, z+direction.offsetZ);
			if(other instanceof IInventory)
				return side==2||side==4?new InventoryLargeChest("container.chestDouble", (IInventory)other, (IInventory)tile):
						new InventoryLargeChest("container.chestDouble", (IInventory)tile, (IInventory)other);
		}
		return (IInventory)tile;
	}
	public static int[] getSlots(IInventory inventory, int side)
	{
		if(inventory instanceof ISidedInventory)
			return ((ISidedInventory)inventory).getAccessibleSlotsFromSide(side);
		return IntStream.range(0, inventory.getSizeInventory()).toArray();
	}
	private static boolean canExtract(IInventory inventory, int slot, ItemStack stack, int side)
	{
		return !(inventory instanceof ISidedInventory) || ((ISidedInventory)inventory).canExtractItem(slot, stack, side);
	}
	/**
	 * Takes items out of the first slot that has fitting ones
	 *
	 * @param side     the side of the inventory
	 * @param filter   null for anything
	 * @param simulate whether to leave them there
	 * @return null if there are none
	 */
	public static ItemStack extract(IInventory inventory, int side, Predicate<ItemStack> filter, int max, boolean simulate)
	{
		if(inventory instanceof IItemRouter)
		{
			ItemStack routed = ((IItemRouter)inventory).pullItem(side, max, true);
			if(routed==null || filter!=null && !filter.test(routed))
				return null;
			return simulate?routed: ((IItemRouter)inventory).pullItem(side, max, false);
		}
		for(int slot : getSlots(inventory, side))
		{
			ItemStack stack = inventory.getStackInSlot(slot);
			if(stack==null || stack.stackSize<=0 || !canExtract(inventory, slot, stack, side) || filter!=null && !filter.test(stack))
				continue;
			int amount = Math.min(max, Math.min(stack.stackSize, stack.getMaxStackSize()));
			if(simulate)
				return Utils.copyStackWithAmount(stack, amount);
			ItemStack taken = inventory.decrStackSize(slot, amount);
			inventory.markDirty();
			if(taken!=null)
				return taken;
		}
		return null;
	}
	/**
	 * Unlike {@link Utils#insertStackIntoInventory}, this doesn't change the stack
	 *
	 * @return what did not fit, or null
	 */
	public static ItemStack insert(IInventory inventory, ItemStack stack, int side, boolean simulate)
	{
		if(stack==null)
			return null;
		if(inventory instanceof IItemRouter)
			return ((IItemRouter)inventory).routeItem(side, stack.copy(), simulate);
		ItemStack rest = stack.copy();
		int[] slots = getSlots(inventory, side);
		for(int pass=0; pass<2; pass++)
			for(int slot : slots)
			{
				ItemStack here = inventory.getStackInSlot(slot);
				if((here==null)!=(pass==1) || here!=null && !ItemPort.areSame(here, rest) || !inventory.isItemValidForSlot(slot, rest)
						|| inventory instanceof ISidedInventory && !((ISidedInventory)inventory).canInsertItem(slot, rest, side))
					continue;
				int space = Math.min(inventory.getInventoryStackLimit(), rest.getMaxStackSize())-(here==null?0: here.stackSize);
				int amount = Math.min(space, rest.stackSize);
				if(amount<=0)
					continue;
				if(!simulate)
				{
					inventory.setInventorySlotContents(slot, Utils.copyStackWithAmount(rest, amount+(here==null?0: here.stackSize)));
					inventory.markDirty();
				}
				rest.stackSize -= amount;
				if(rest.stackSize<=0)
					return null;
			}
		return rest;
	}
}
