package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseShield;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import blusunrize.immersiveengineering.common.util.IEPotions;
import blusunrize.immersiveengineering.common.util.ItemCooldowns;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.network.MessageItemCooldown;
import blusunrize.immersiveengineering.common.util.ModernSound;
import blusunrize.immersiveengineering.mixins.EntityPlayerAccessor;
import cofh.api.energy.IEnergyContainerItem;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

import java.util.List;

/** Holds off everything that comes from the front, like the shields of later versions */
public class ItemShield extends ItemUpgradeableTool implements IShaderEquipableItem, IEnergyContainerItem
{
	public static final String TYPE = "SHIELD";
	private static final String ENERGY = "energy";
	/** The slot that the glove took the shield from, plus one */
	private static final String PREVIOUS_SLOT = "magnetSlot";
	public static final String FLASH = "flash";
	public static final String SHOCK = "shock";
	public static final String MAGNET = "magnet";
	public static final int UPGRADE_COOLDOWN = 40;
	/** How long the shield has to be held up before it works */
	private static final int RAISING_TIME = 5;
	private static final int DISABLED_TIME = 100;

	public ItemShield()
	{
		super("shield", 1, TYPE);
		setMaxDamage(1024);
	}

	@Override
	public ResourceLocation getShaderType()
	{
		return ShaderCaseShield.TYPE;
	}
	@Override
	public int getInternalSlots(ItemStack stack)
	{
		return 2;
	}
	@Override
	public Slot[] getWorkbenchSlots(Container container, ItemStack stack, IInventory invItem)
	{
		return new Slot[]{
				new IESlot.Upgrades(container, invItem, 0, 80, 32, TYPE, stack, true),
				new IESlot.Upgrades(container, invItem, 1, 100, 32, TYPE, stack, true)
		};
	}
	@Override
	public boolean canModify(ItemStack stack)
	{
		return true;
	}
	@Override
	public boolean getIsRepairable(ItemStack stack, ItemStack material)
	{
		return Utils.compareToOreName(material, "ingotSteel");
	}
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		if(getMaxEnergyStored(stack) > 0)
			list.add(StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.energyStored", getEnergyStored(stack)+"/"+getMaxEnergyStored(stack)));
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean isFull3D()
	{
		return true;
	}
	@Override
	public boolean hasEffect(ItemStack stack, int pass)
	{
		return false;
	}

	@Override
	public EnumAction getItemUseAction(ItemStack stack)
	{
		return EnumAction.block;
	}
	@Override
	public int getMaxItemUseDuration(ItemStack stack)
	{
		return 72000;
	}
	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if(!ItemCooldowns.isActive(player, this))
			player.setItemInUse(stack, getMaxItemUseDuration(stack));
		return stack;
	}
	private static ItemStack getUsed(EntityPlayer player)
	{
		return ((EntityPlayerAccessor)player).getUsedItem();
	}
	/** Changes to the item give the client a new one, which has to stay raised */
	public static void keepRaised(EntityPlayer player)
	{
		ItemStack used = getUsed(player), held = player.getCurrentEquippedItem();
		if(used==null||used==held||held==null||!(used.getItem() instanceof ItemShield)||held.getItem()!=used.getItem())
			return;
		int left = ((EntityPlayerAccessor)player).getUseTicksLeft();
		player.clearItemInUse();
		player.setItemInUse(held, left);
	}

	public static int getCooldown(ItemStack stack, String upgrade)
	{
		return ItemNBTHelper.getInt(stack, upgrade+"Cooldown");
	}
	private static void setCooldown(ItemStack stack, String upgrade, int ticks)
	{
		if(ticks > 0)
			ItemNBTHelper.setInt(stack, upgrade+"Cooldown", ticks);
		else
			ItemNBTHelper.remove(stack, upgrade+"Cooldown");
	}
	private boolean isReady(ItemStack stack, String upgrade)
	{
		return getUpgrades(stack).getBoolean(upgrade)&&getCooldown(stack, upgrade)==0;
	}
	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld)
	{
		//It doesn't recharge while it is in use
		if(world.isRemote||isHeld&&entity instanceof EntityPlayer&&((EntityPlayer)entity).isBlocking())
			return;
		for(String upgrade : new String[]{FLASH, SHOCK})
			if(getCooldown(stack, upgrade) > 0&&extractEnergy(stack, 10, true)==10)
			{
				extractEnergy(stack, 10, false);
				setCooldown(stack, upgrade, getCooldown(stack, upgrade)-1);
			}
	}

	/** Stops an attack if the player holds the shield against it */
	public static void onAttack(LivingAttackEvent event)
	{
		if(event.entity.worldObj.isRemote||!(event.entity instanceof EntityPlayer)||event.ammount <= 0)
			return;
		EntityPlayer player = (EntityPlayer)event.entity;
		ItemStack stack = getUsed(player);
		if(stack==null||!(stack.getItem() instanceof ItemShield)||stack.getMaxItemUseDuration()-((EntityPlayerAccessor)player).getUseTicksLeft() < RAISING_TIME||player.capabilities.disableDamage||!isInFront(player, event.source))
			return;
		event.setCanceled(true);
		player.worldObj.playSoundAtEntity(player, ModernSound.SHIELD_BLOCK.getName(), 1, .8f+player.getRNG().nextFloat()*.4f);
		if(event.ammount >= 3)
		{
			((ItemShield)stack.getItem()).onHit(stack, player, event.source);
			stack.damageItem(1+MathHelper.floor_float(event.ammount), player);
			if(stack.stackSize <= 0)
			{
				player.clearItemInUse();
				player.destroyCurrentEquippedItem();
			}
		}
		Entity attacker = event.source.getSourceOfDamage();
		if(attacker instanceof EntityLivingBase)
		{
			((EntityLivingBase)attacker).knockBack(player, 0, player.posX-attacker.posX, player.posZ-attacker.posZ);
			ItemStack weapon = ((EntityLivingBase)attacker).getHeldItem();
			if(weapon!=null&&weapon.getItem() instanceof ItemAxe)
				disable(player);
		}
	}
	/** @return whether a shield that is held up catches the attack */
	public static boolean isInFront(EntityLivingBase holder, DamageSource source)
	{
		Entity origin = source.getSourceOfDamage();
		if(source.isUnblockable()||origin==null)
			return false;
		Vec3 look = holder.getLook(1);
		return (holder.posX-origin.posX)*look.xCoord+(holder.posZ-origin.posZ)*look.zCoord < 0;
	}
	/** Takes down the shield of a player for some seconds */
	public static void disable(EntityPlayer player)
	{
		ItemStack stack = getUsed(player);
		if(stack==null||!(stack.getItem() instanceof ItemShield))
			return;
		ItemCooldowns.add(player, stack.getItem(), DISABLED_TIME);
		player.clearItemInUse();
		if(player instanceof EntityPlayerMP)
			ImmersiveEngineering.packetHandler.sendTo(new MessageItemCooldown(stack.getItem(), DISABLED_TIME), (EntityPlayerMP)player);
		player.worldObj.playSoundAtEntity(player, ModernSound.SHIELD_BREAK.getName(), .8f, .8f+player.getRNG().nextFloat()*.4f);
	}

	private void onHit(ItemStack stack, EntityPlayer player, DamageSource source)
	{
		if(isReady(stack, FLASH))
		{
			Vec3 look = player.getLookVec();
			Vec3 start = Vec3.createVectorHelper(player.posX-look.xCoord, player.boundingBox.minY-look.yCoord, player.posZ-look.zCoord);
			Vec3 direction = Vec3.createVectorHelper(look.xCoord*9, look.yCoord*9, look.zCoord*9);
			for(EntityLivingBase target : Utils.getTargetsInCone(player.worldObj, start, direction, 1.57079f, .5f))
				if(target!=player)
				{
					target.addPotionEffect(new PotionEffect(IEPotions.flashed.id, 100, 1));
					if(target instanceof EntityLiving)
						((EntityLiving)target).setAttackTarget(null);
				}
			setCooldown(stack, FLASH, UPGRADE_COOLDOWN);
		}
		if(isReady(stack, SHOCK))
		{
			boolean worked = false;
			if(source.isProjectile()&&source.getSourceOfDamage()!=null)
			{
				source.getSourceOfDamage().setDead();
				worked = true;
			}
			if(source.getEntity() instanceof EntityLivingBase&&source.getEntity().getDistanceSqToEntity(player) < 4)
			{
				IEDamageSources.causeTeslaDamage(1, true).apply(source.getEntity());
				worked = true;
			}
			if(worked)
			{
				setCooldown(stack, SHOCK, UPGRADE_COOLDOWN);
				player.worldObj.playSoundAtEntity(player, "immersiveengineering:spark", 2.5f, .5f+player.getRNG().nextFloat());
			}
		}
	}

	public boolean isMagnetic(ItemStack stack)
	{
		return getUpgrades(stack).getBoolean(MAGNET);
	}
	/** @return where the glove took the shield from, or -1 */
	public static int getPreviousSlot(ItemStack stack)
	{
		return ItemNBTHelper.getInt(stack, PREVIOUS_SLOT)-1;
	}
	/** Swaps the held item with a shield in another slot, or a shield that came that way with what is in its old place for -1 */
	public static void swapByMagnet(EntityPlayer player, int slot)
	{
		ItemStack[] items = player.inventory.mainInventory;
		int current = player.inventory.currentItem;
		ItemStack held = items[current];
		if(slot >= 0)
		{
			ItemStack shield = slot < items.length&&slot!=current?items[slot]: null;
			if(shield==null||!(shield.getItem() instanceof ItemShield)||!((ItemShield)shield.getItem()).isMagnetic(shield))
				return;
			ItemNBTHelper.setInt(shield, PREVIOUS_SLOT, slot+1);
			items[slot] = held;
			items[current] = shield;
		}
		else if(held!=null&&held.getItem() instanceof ItemShield&&getPreviousSlot(held) >= 0&&getPreviousSlot(held) < items.length)
		{
			int previous = getPreviousSlot(held);
			ItemNBTHelper.remove(held, PREVIOUS_SLOT);
			items[current] = items[previous];
			items[previous] = held;
		}
		player.inventory.markDirty();
	}

	@Override
	public int receiveEnergy(ItemStack container, int maxReceive, boolean simulate)
	{
		int stored = getEnergyStored(container);
		int accepted = Math.max(0, Math.min(maxReceive, getMaxEnergyStored(container)-stored));
		if(!simulate&&accepted > 0)
			ItemNBTHelper.setInt(container, ENERGY, stored+accepted);
		return accepted;
	}
	@Override
	public int extractEnergy(ItemStack container, int maxExtract, boolean simulate)
	{
		int stored = getEnergyStored(container);
		int extracted = Math.max(0, Math.min(maxExtract, stored));
		if(!simulate&&extracted > 0)
			ItemNBTHelper.setInt(container, ENERGY, stored-extracted);
		return extracted;
	}
	@Override
	public int getEnergyStored(ItemStack container)
	{
		return Math.min(ItemNBTHelper.getInt(container, ENERGY), getMaxEnergyStored(container));
	}
	@Override
	public int getMaxEnergyStored(ItemStack container)
	{
		NBTTagCompound upgrades = getUpgrades(container);
		return upgrades.getBoolean(FLASH)||upgrades.getBoolean(SHOCK)?3200: 0;
	}
}
