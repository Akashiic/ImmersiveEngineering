package blusunrize.immersiveengineering.common.items.bullets;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.tool.BulletHandler.IBullet;
import blusunrize.immersiveengineering.common.entities.EntityFireworkShot;

public class FireworkBullet implements IBullet
{
	/** @return the rocket that was put in the cartridge */
	private static ItemStack getRocket(ItemStack cartridge)
	{
		ItemStack rocket = new ItemStack(Items.fireworks);
		NBTTagCompound nbt = new NBTTagCompound(), fireworks = new NBTTagCompound();
		if(cartridge!=null&&cartridge.hasTagCompound()&&cartridge.getTagCompound().hasKey("Fireworks", 10))
			fireworks = (NBTTagCompound)cartridge.getTagCompound().getCompoundTag("Fireworks").copy();
		else
			fireworks.setByte("Flight", (byte)1);
		nbt.setTag("Fireworks", fireworks);
		rocket.setTagCompound(nbt);
		return rocket;
	}

	@Override
	public Entity getProjectile(EntityLivingBase shooter, ItemStack cartridge, Entity projectile, boolean electro)
	{
		return new EntityFireworkShot(projectile.worldObj, shooter, projectile, getRocket(cartridge));
	}
	@Override
	public String getSound()
	{
		return IEBullets.THUMP;
	}
	@Override
	public void onHitTarget(World world, MovingObjectPosition target, Entity shooter, Entity projectile, boolean headshot, ItemStack cartridge)
	{
	}
	@Override
	public ItemStack getCasing(ItemStack cartridge)
	{
		return IEBullets.SHELL.get().copy();
	}
	@Override
	public void addTooltip(ItemStack cartridge, EntityPlayer player, List<String> list, boolean advanced)
	{
		Items.fireworks.addInformation(getRocket(cartridge), player, list, advanced);
	}
	@Override
	public boolean isValidForTurret()
	{
		return true;
	}
}
