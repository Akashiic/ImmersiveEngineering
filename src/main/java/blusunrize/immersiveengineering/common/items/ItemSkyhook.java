package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import blusunrize.immersiveengineering.common.util.IEDamageSources.ElectricDamageSource;
import blusunrize.immersiveengineering.api.tool.IElectricEquipment;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.nbt.NBTTagCompound;
import java.util.Map;
import java.util.List;

import com.google.common.collect.Multimap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.tool.ITool;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.common.entities.EntitySkylineHook;
import blusunrize.immersiveengineering.common.entities.SkyhookUser;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.ItemCooldowns;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.SkylineHelper;

public class ItemSkyhook extends ItemUpgradeableTool implements ITool, IElectricEquipment
{
	public ItemSkyhook()
	{
		super("skyhook", 1, "SKYHOOK");
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv)
	{
		list.add(StatCollector.translateToLocal(Lib.DESC_FLAVOUR+"skyhook"));
		list.add(StatCollector.translateToLocal(Lib.CANON_DESC+"flavour.skyhook."+(isSpeedLimited(stack)?"speedLimit": "noLimit")));
	}

	@Override
	public Multimap getAttributeModifiers(ItemStack stack)
	{
		Multimap multimap = super.getAttributeModifiers(stack);
		multimap.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(field_111210_e, "Weapon modifier", 5, 0));
		return multimap;
	}
	/**
	 * With a certain upgrade, the skyhook hits harder the further its owner has fallen. That breaks their fall.
	 *
	 * @return the additional damage
	 */
	public static float getFallDamage(EntityLivingBase attacker)
	{
		ItemStack held = attacker.getHeldItem();
		float distance = attacker.fallDistance;
		if(distance <= 1.5f || held==null || !(held.getItem() instanceof ItemSkyhook) || !((ItemSkyhook)held.getItem()).getUpgrades(held).getBoolean("mace"))
			return 0;
		attacker.fallDistance = 0;
		return distance <= 3?4*distance: distance <= 8?12+2*(distance-3): 14+distance;
	}

	@Override
	public void onStrike(ItemStack equipped, int slot, EntityLivingBase owner, Map<String, Object> cache, DamageSource dmg, ElectricSource desc)
	{
		if(slot==0 && dmg instanceof ElectricDamageSource && dmg.getDamageType().equals(Lib.DMG_WireShock) && getUpgrades(equipped).getBoolean("insulated")
				&& (owner.ridingEntity instanceof EntitySkylineHook || owner instanceof EntityPlayer&&((EntityPlayer)owner).isUsingItem()))
			((ElectricDamageSource)dmg).dmg = 0;
	}

	private static boolean isSpeedLimited(ItemStack stack)
	{
		return ItemNBTHelper.getBoolean(stack, "limitSpeed");
	}
	private float getSlopeModifier(ItemStack stack)
	{
		NBTTagCompound upgrades = getUpgrades(stack);
		return upgrades.hasKey("slope")?Math.max(upgrades.getFloat("slope"), .5f): 1;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		SkyhookUser user = SkyhookUser.get(player);
		if(ItemCooldowns.isActive(player, this))
			return stack;
		if(player.isSneaking())
		{
			if(world.isRemote)
				return stack;
			boolean limit = !isSpeedLimited(stack);
			ItemNBTHelper.setBoolean(stack, "limitSpeed", limit);
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+(limit?"skyhookLimited": "skyhookUnlimited")));
		}
		else if(player.ridingEntity instanceof EntitySkylineHook)
		{
			if(!world.isRemote)
				user.dismount();
		}
		else
		{
			user.startHolding(player);
			player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
		}
		return stack;
	}
	@Override
	public void onUsingTick(ItemStack stack, EntityPlayer player, int count)
	{
		if(player.worldObj.isRemote)
			return;
		Connection wire = SkyhookUser.get(player).findWire(player);
		if(wire!=null)
			SkylineHelper.spawnHook(player, wire, isSpeedLimited(stack), getSlopeModifier(stack));
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack)
	{
		return 72000;
	}

	@Override
	public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int ticks)
	{
		if(!world.isRemote)
			SkyhookUser.get(player).release();
	}

	@Override
	public boolean canModify(ItemStack stack)
	{
		return true;
	}

	@Override
	public Slot[] getWorkbenchSlots(Container container, ItemStack stack, IInventory invItem)
	{
		return new Slot[]
				{
				new IESlot.Upgrades(container, invItem,0, 102,42, "SKYHOOK", stack, true),
				new IESlot.Upgrades(container, invItem,1, 102,22, "SKYHOOK", stack, true),
				};
	}

	@Override
	public int getInternalSlots(ItemStack stack)
	{
		return 2;
	}

	@Override
	public boolean isTool(ItemStack item)
	{
		return true;
	}

}
