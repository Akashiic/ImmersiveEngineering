package blusunrize.immersiveengineering.common.items;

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

public class ItemSkyhook extends ItemUpgradeableTool implements ITool
{
	public ItemSkyhook()
	{
		super("skyhook", 1, "SKYHOOK");
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv)
	{
		list.add(StatCollector.translateToLocal(Lib.DESC_FLAVOUR+"skyhook"));
		if(isSpeedLimited(stack))
			list.add(StatCollector.translateToLocal(Lib.CANON_DESC+"flavour.skyhook.speedLimit"));
	}

	@Override
	public void onUpdate(ItemStack stack, World world, Entity ent, int slot, boolean inHand)
	{
		if(getUpgrades(stack).getBoolean("fallBoost"))
		{
			float dmg = (float)Math.ceil(ent.fallDistance/5);
			ItemNBTHelper.setFloat(stack, "fallDamageBoost", dmg);
		}
	}
	@Override
	public Multimap getAttributeModifiers(ItemStack stack)
	{
		float dmg = 5+ItemNBTHelper.getFloat(stack, "fallDamageBoost");
		Multimap multimap = super.getAttributeModifiers(stack);
		multimap.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(field_111210_e, "Weapon modifier", dmg, 0));
		return multimap;
	}

	private static boolean isSpeedLimited(ItemStack stack)
	{
		return ItemNBTHelper.getBoolean(stack, "limitSpeed");
	}
	/** Upgrades will change it */
	private float getSlopeModifier(ItemStack stack)
	{
		return 1;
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
			player.addChatMessage(new ChatComponentTranslation(Lib.CANON_CHAT_INFO+(limit?"skyhookLimited": "skyhookUnlimited")));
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
