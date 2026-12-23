package blusunrize.immersiveengineering.common.blocks.stone;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.devices.ItemBlockDevice;

public class ItemCoresample extends ItemBlockDevice
{
	public ItemCoresample(Block block)
	{
		super(block);
	}

	/** Only put down by sneaking */
	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		return player.isSneaking() && super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
	}
	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advInfo)
	{
		World world = ImmersiveEngineering.proxy.getClientWorld();
		if(world!=null)
			CoreSample.get(stack).addInfo(list, EnumChatFormatting.GRAY, world, true, true);
	}
}
