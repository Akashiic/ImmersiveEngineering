package blusunrize.immersiveengineering.common.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.tool.ToolboxHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.devices.ItemBlockDevice;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityToolbox;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.ModernSound;

public class ItemToolbox extends ItemInternalStorage
{
	public ItemToolbox()
	{
		super("toolbox", 1);
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if(!world.isRemote)
			player.openGui(ImmersiveEngineering.instance, Lib.GUIID_Toolbox, world, (int)player.posX, (int)player.posY, (int)player.posZ);
		return stack;
	}
	/** Puts it down when sneaking */
	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		return player.isSneaking() && ItemBlockDevice.placeInstead(IEContent.blockToolbox, stack, player, world, x, y, z, side, hitX, hitY, hitZ);
	}

	@Override
	public int getInternalSlots(ItemStack stack)
	{
		return TileEntityToolbox.SLOTS;
	}

	/** Moves as much of a stack as fits into the part of the toolbox that is meant for it */
	public boolean insert(ItemStack toolbox, ItemStack stack, EntityPlayer player)
	{
		ToolboxHandler.ToolboxCategory category = ToolboxHandler.ToolboxCategory.ANY;
		for(ToolboxHandler.ToolboxCategory candidate : ToolboxHandler.ToolboxCategory.values())
			if(candidate.accepts(stack))
			{
				category = candidate;
				break;
			}
		ItemStack[] contents = getContainedItems(toolbox);
		int before = stack.stackSize;
		for(int slot = category.getFirstSlot(); slot<=category.getLastSlot() && stack.stackSize>0; slot++)
			if(contents[slot]==null)
				contents[slot] = stack.splitStack(Math.min(stack.stackSize, stack.getMaxStackSize()));
			else if(ItemPort.areSame(contents[slot], stack))
			{
				int moved = Math.min(stack.stackSize, stack.getMaxStackSize()-contents[slot].stackSize);
				contents[slot].stackSize += moved;
				stack.stackSize -= moved;
			}
		if(stack.stackSize==before)
			return false;
		setContainedItems(toolbox, contents);
		String sound = ModernSound.BUNDLE_INSERT.getName();
		float pitch = .8f+player.worldObj.rand.nextFloat()*.4f;
		if(player.worldObj.isRemote)
			player.playSound(sound, .8f, pitch);
		else
			player.worldObj.playSoundToNearExcept(player, sound, .8f, pitch);
		return true;
	}
}
