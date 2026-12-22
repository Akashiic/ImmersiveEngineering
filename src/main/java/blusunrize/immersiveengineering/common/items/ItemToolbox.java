package blusunrize.immersiveengineering.common.items;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.devices.ItemBlockDevice;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityToolbox;
import blusunrize.immersiveengineering.common.util.Lib;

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
	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv)
	{
		for(ItemStack content : getContainedItems(stack))
			if(content!=null)
				list.add(EnumChatFormatting.GRAY.toString()+content.stackSize+"x "+content.getDisplayName());
	}
}
