package blusunrize.immersiveengineering.common.items.bullets;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.tool.BulletHandler.IBullet;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershot;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershotFlare;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;

public class FlareBullet implements IBullet
{
	public static final int DEFAULT_COLOUR = 0xcc2e06;
	public static final String COLOUR = "flareColour";

	public static int getFlareColour(ItemStack cartridge)
	{
		return cartridge!=null&&ItemNBTHelper.hasKey(cartridge, COLOUR)?ItemNBTHelper.getInt(cartridge, COLOUR): DEFAULT_COLOUR;
	}
	public static void setFlareColour(ItemStack cartridge, int colour)
	{
		ItemNBTHelper.setInt(cartridge, COLOUR, colour&0xffffff);
	}

	@Override
	public Entity getProjectile(EntityLivingBase shooter, ItemStack cartridge, Entity projectile, boolean electro)
	{
		EntityRevolvershotFlare flare = new EntityRevolvershotFlare(projectile.worldObj);
		flare.replace((EntityRevolvershot)projectile);
		return flare;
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
		list.add(StatCollector.translateToLocal(Lib.CANON_DESC+"info.bullet.flareColour")+" "+String.format("#%06x", getFlareColour(cartridge)));
	}
	@Override
	public int getColour(ItemStack cartridge, int layer)
	{
		return layer==1?getFlareColour(cartridge): 0xffffff;
	}
	@Override
	public boolean isValidForTurret()
	{
		return true;
	}
}
