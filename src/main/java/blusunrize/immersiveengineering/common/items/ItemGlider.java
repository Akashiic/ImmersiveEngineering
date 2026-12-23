package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import blusunrize.immersiveengineering.common.util.GliderFlight;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

/** Wings for the back, see {@link GliderFlight} */
public class ItemGlider extends ItemIEBase
{
	private static final int CHEST = 1;

	public ItemGlider()
	{
		super("glider", 1);
		setMaxDamage(216);
		BlockDispenser.dispenseBehaviorRegistry.putObject(this, new BehaviorDefaultDispenseItem()
		{
			@Override
			protected ItemStack dispenseStack(IBlockSource source, ItemStack stack)
			{
				EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
				int x = source.getXInt()+facing.getFrontOffsetX(), y = source.getYInt()+facing.getFrontOffsetY(), z = source.getZInt()+facing.getFrontOffsetZ();
				for(Object o : source.getWorld().getEntitiesWithinAABB(EntityPlayer.class, AxisAlignedBB.getBoundingBox(x, y, z, x+1, y+1, z+1)))
					if(((EntityPlayer)o).getCurrentArmor(3-CHEST)==null)
					{
						((EntityPlayer)o).setCurrentItemOrArmor(4-CHEST, stack.splitStack(1));
						return stack;
					}
				return super.dispenseStack(source, stack);
			}
		});
	}

	@Override
	public boolean getIsRepairable(ItemStack stack, ItemStack material)
	{
		return Utils.compareToOreName(material, "fabricHemp");
	}
	@Override
	public boolean isValidArmor(ItemStack stack, int armorType, Entity entity)
	{
		return armorType==CHEST;
	}
	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		return ItemPowerpack.equip(stack, player, CHEST);
	}
	/** @return whether it can carry someone. It never breaks entirely. */
	public static boolean isUsable(ItemStack stack)
	{
		return stack!=null&&stack.getItem() instanceof ItemGlider&&stack.getItemDamage() < stack.getMaxDamage()-1;
	}

	/**
	 * Is called on the server for every tick in the air
	 *
	 * @param speed in blocks per tick
	 */
	public static void onFlightTick(ItemStack stack, EntityPlayer player, int ticks, double speed)
	{
		if(ticks%10!=0)
			return;
		boolean fast = speed > 1.5;
		if(fast)
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"glider.too_fast"));
		if(fast&&(ticks+40)%60==0)
			player.worldObj.playSoundAtEntity(player, "immersiveengineering:glider", 1, 1);
		if(ticks%20==0)
			stack.damageItem(Math.min(fast?3: 1, stack.getMaxDamage()-1-stack.getItemDamage()), player);
	}
}
