package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.api.tool.IBulletContainer;
import blusunrize.immersiveengineering.common.util.Lib;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemSpeedloader extends ItemInternalStorage implements IBulletContainer
{
	private static final int BULLETS = 8;

	public ItemSpeedloader()
	{
		super("speedloader", 1);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister ir)
	{
		this.icons[0] = ir.registerIcon("immersiveengineering:revolver_speedloader");
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if(!world.isRemote)
			player.openGui(ImmersiveEngineering.instance, Lib.GUIID_Revolver, world, (int)player.posX, (int)player.posY, (int)player.posZ);
		return stack;
	}

	/** @return whether there is nothing left to shoot */
	public boolean isEmpty(ItemStack stack)
	{
		for(ItemStack bullet : getContainedItems(stack))
			if(BulletHandler.getBullet(bullet)!=null)
				return false;
		return true;
	}

	@Override
	public int getInternalSlots(ItemStack stack)
	{
		return BULLETS;
	}
	@Override
	public int getBulletCount(ItemStack container)
	{
		return BULLETS;
	}
	@Override
	public ItemStack[] getBullets(ItemStack container)
	{
		return getContainedItems(container);
	}
}
