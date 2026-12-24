package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.util.Lib;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Changes the upgrades and settings of tools like the workbench */
public class ItemMaintenanceKit extends ItemIEBase
{
	public ItemMaintenanceKit()
	{
		super("maintenanceKit", 1);
		setMaxDamage(50);
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if(!world.isRemote)
			player.openGui(ImmersiveEngineering.instance, Lib.GUIID_MaintenanceKit, world, (int)player.posX, (int)player.posY, (int)player.posZ);
		return stack;
	}
}
