package blusunrize.immersiveengineering.common.items;

import java.util.List;

import cofh.api.energy.IEnergyContainerItem;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseRailgun;
import blusunrize.immersiveengineering.api.tool.IScrollwheel;
import blusunrize.immersiveengineering.api.tool.ITool;
import blusunrize.immersiveengineering.api.tool.RailgunHandler;
import blusunrize.immersiveengineering.api.tool.RailgunHandler.RailgunProjectileProperties;
import blusunrize.immersiveengineering.api.tool.ZoomHandler.IZoomTool;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.entities.EntityRailgunShot;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.ShaderEffects;
import blusunrize.immersiveengineering.common.util.Utils;

public class ItemRailgun extends ItemUpgradeableTool implements IShaderEquipableItem, IEnergyContainerItem, IZoomTool, ITool, IScrollwheel
{
	private static final float SPEED = 20;
	/** Where the last projectile came from */
	private static final String AMMO_SLOT = "ammoSlot";
	private static final float[] ZOOM_STEPS = {.1f, .15625f, .2f, .25f, .3125f, .4f, .5f, .625f};

	public ItemRailgun()
	{
		super("railgun", 1, "RAILGUN");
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
				new IESlot.Upgrades(container, invItem, 0, 80, 32, "RAILGUN", stack, true),
				new IESlot.Upgrades(container, invItem, 1, 100, 32, "RAILGUN", stack, true)
		};
	}
	@Override
	public boolean canModify(ItemStack stack)
	{
		return true;
	}
	@Override
	public boolean isTool(ItemStack item)
	{
		return true;
	}

	@Override
	public ResourceLocation getShaderType()
	{
		return ShaderCaseRailgun.TYPE;
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		list.add(StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.energyStored", getEnergyStored(stack)+"/"+getMaxEnergyStored(stack)));
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean isFull3D()
	{
		return true;
	}
	@Override
	public EnumAction getItemUseAction(ItemStack stack)
	{
		return EnumAction.none;
	}
	@Override
	public int getMaxItemUseDuration(ItemStack stack)
	{
		return 72000;
	}

	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean inHand)
	{
		//A change of the item while it charges would interrupt that, so its slot has to be known before
		if(inHand&&!world.isRemote&&entity instanceof EntityPlayer&&!((EntityPlayer)entity).isUsingItem())
		{
			int ammoSlot = findAmmoSlot(stack, (EntityPlayer)entity);
			if(ammoSlot >= 0&&ammoSlot!=getAmmoSlot(stack))
				ItemNBTHelper.setInt(stack, AMMO_SLOT, ammoSlot);
		}
	}
	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		int consumption = Config.getInt("railgun_consumption");
		if(extractEnergy(stack, consumption, true)==consumption&&findAmmo(stack, player)!=null)
		{
			player.setItemInUse(stack, getMaxItemUseDuration(stack));
			player.playSound(getChargeSound(getChargeTime(stack)), 1.5f, 1);
		}
		return stack;
	}
	@Override
	public void onUsingTick(ItemStack stack, EntityPlayer player, int count)
	{
		int inUse = getMaxItemUseDuration(stack)-count;
		if(inUse > getChargeTime(stack)&&inUse%20==itemRand.nextInt(20))
		{
			player.playSound("immersiveengineering:spark", .8f+.2f*itemRand.nextFloat(), .5f+.5f*itemRand.nextFloat());
			if(!player.worldObj.isRemote)
				ShaderEffects.show(player.worldObj, stack, Utils.getLivingFrontPos(player, .4375), null, .0625f);
		}
	}
	@Override
	public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int timeLeft)
	{
		if(getMaxItemUseDuration(stack)-timeLeft < getChargeTime(stack))
			return;
		int consumption = Config.getInt("railgun_consumption");
		int slot = findAmmoSlot(stack, player);
		if(slot < 0||extractEnergy(stack, consumption, true)!=consumption)
			return;
		player.playSound("immersiveengineering:railgun_fire", 1, .5f+.5f*itemRand.nextFloat());
		if(world.isRemote)
			return;
		fireProjectile(world, player, player.inventory.decrStackSize(slot, 1));
		extractEnergy(stack, consumption, false);
		ShaderEffects.show(world, stack, Utils.getLivingFrontPos(player, .75), player.getLookVec(), .125f);
	}
	/** Shoots without a sound */
	public static Entity fireProjectile(World world, EntityLivingBase shooter, ItemStack ammo)
	{
		RailgunProjectileProperties properties = RailgunHandler.getProjectileProperties(ammo);
		Entity shot = new EntityRailgunShot(world, shooter, SPEED, ammo);
		if(properties!=null)
			shot = properties.getProjectile(shooter instanceof EntityPlayer?(EntityPlayer)shooter: null, ammo, shot);
		world.spawnEntityInWorld(shot);
		return shot;
	}

	private static boolean isAmmo(EntityPlayer player, int slot)
	{
		ItemStack stack = slot < 0||slot >= player.inventory.getSizeInventory()?null: player.inventory.getStackInSlot(slot);
		return stack!=null&&RailgunHandler.getProjectileProperties(stack)!=null;
	}
	private static int getAmmoSlot(ItemStack railgun)
	{
		return ItemNBTHelper.hasKey(railgun, AMMO_SLOT)?ItemNBTHelper.getInt(railgun, AMMO_SLOT): -1;
	}
	private static int findAmmoSlot(ItemStack railgun, EntityPlayer player)
	{
		int last = getAmmoSlot(railgun);
		if(isAmmo(player, last))
			return last;
		for(int i = 0; i < player.inventory.getSizeInventory(); i++)
			if(isAmmo(player, i))
				return i;
		return -1;
	}
	/** @return what would be shot next, or null */
	public static ItemStack findAmmo(ItemStack railgun, EntityPlayer player)
	{
		int slot = findAmmoSlot(railgun, player);
		return slot < 0?null: player.inventory.getStackInSlot(slot);
	}
	@Override
	public void onScrollwheel(ItemStack stack, EntityPlayer player, boolean forward)
	{
		int count = player.inventory.getSizeInventory();
		int slot = Math.max(0, getAmmoSlot(stack));
		for(int i = 1; i < count; i++)
		{
			int next = (slot+(forward?i: count-i))%count;
			if(isAmmo(player, next))
			{
				ItemNBTHelper.setInt(stack, AMMO_SLOT, next);
				return;
			}
		}
	}

	public static String getChargeSound(int chargeTime)
	{
		return "immersiveengineering:"+(chargeTime <= 20?"charge_fast": "charge_slow");
	}
	public int getChargeTime(ItemStack railgun)
	{
		return (int)(40/(1+getUpgrades(railgun).getFloat("speed")));
	}

	@Override
	public int receiveEnergy(ItemStack container, int maxReceive, boolean simulate)
	{
		int stored = getEnergyStored(container);
		int accepted = Math.max(0, Math.min(maxReceive, getMaxEnergyStored(container)-stored));
		if(!simulate&&accepted > 0)
			ItemNBTHelper.setInt(container, "energy", stored+accepted);
		return accepted;
	}
	@Override
	public int extractEnergy(ItemStack container, int maxExtract, boolean simulate)
	{
		int stored = getEnergyStored(container);
		int extracted = Math.max(0, Math.min(maxExtract, stored));
		if(!simulate&&extracted > 0)
			ItemNBTHelper.setInt(container, "energy", stored-extracted);
		return extracted;
	}
	@Override
	public int getEnergyStored(ItemStack container)
	{
		return ItemNBTHelper.getInt(container, "energy");
	}
	@Override
	public int getMaxEnergyStored(ItemStack container)
	{
		return 8000;
	}

	@Override
	public boolean canZoom(ItemStack stack, EntityPlayer player)
	{
		return getUpgrades(stack).getBoolean("scope");
	}
	@Override
	public float[] getZoomSteps(ItemStack stack, EntityPlayer player)
	{
		return ZOOM_STEPS;
	}

	@Override
	public void removeFromWorkbench(EntityPlayer player, ItemStack stack)
	{
		ItemStack[] contents = getContainedItems(stack);
		if(contents[0]!=null&&contents[1]!=null)
			IEAchievements.unlock(player, "tools/upgrade_railgun");
	}
}
