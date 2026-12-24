package blusunrize.immersiveengineering.common.items;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import cofh.api.energy.IEnergyContainerItem;
import net.minecraft.block.BlockRailBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.shader.IShaderItem;
import blusunrize.immersiveengineering.api.wires.CatenaryData;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.WireCollisionData.CollisionInfo;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.EnergyConnector;
import blusunrize.immersiveengineering.api.wires.localhandlers.WireDamageHandler.IShockingWire;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.AttachedItems;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import blusunrize.immersiveengineering.common.util.IEPotions;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.network.MessagePowerpackAntenna;

/** Carries a capacitor on the back that charges what its owner wears and holds */
public class ItemPowerpack extends ItemUpgradeableTool implements IEnergyContainerItem
{
	public static final String TYPE = "POWERPACK";
	private static final int CAPACITOR_SLOT = 0;
	private static final int BANNER_SLOT = 1;
	private static final int ITEM_CHARGE_RATE = 256;
	private static final int ANTENNA_CHARGE_RATE = 32;
	private static final int TESLA_CONSUMPTION = 1024;
	private static final int MAGNET_CONSUMPTION = 8;
	private static final int LIGHTNING_CONSUMPTION = 4096;
	private static final double MAGNET_RANGE = 6;
	private static final String BANNERS = "minecraft:banners";

	/** The wires that the antennas of players are on, on the server */
	private static final Map<UUID, Connection> ATTACHED = new HashMap<UUID, Connection>();

	public ItemPowerpack()
	{
		super("powerpack", 1, TYPE);
	}

	@Override
	public int getInternalSlots(ItemStack stack)
	{
		return 4;
	}
	@Override
	public Slot[] getWorkbenchSlots(Container container, ItemStack stack, IInventory invItem)
	{
		return new Slot[]{
				new IESlot(container, invItem, CAPACITOR_SLOT, 98, 22)
				{
					@Override
					public boolean isItemValid(ItemStack stack)
					{
						return isCapacitor(stack);
					}
					@Override
					public int getSlotStackLimit()
					{
						return 1;
					}
				},
				new IESlot(container, invItem, BANNER_SLOT, 134, 22)
				{
					@Override
					public boolean isItemValid(ItemStack stack)
					{
						return isBanner(stack);
					}
				},
				new IESlot.Upgrades(container, invItem, 2, 79, 52, TYPE, stack, true),
				new IESlot.Upgrades(container, invItem, 3, 117, 52, TYPE, stack, true)
		};
	}
	@Override
	public boolean canModify(ItemStack stack)
	{
		return true;
	}
	private static boolean isCapacitor(ItemStack stack)
	{
		return stack!=null&&stack.getItem() instanceof ItemBlockCapacitor;
	}
	public static boolean isVanillaBanner(ItemStack stack)
	{
		return stack!=null&&CanonNames.instance().tagContains(BANNERS, stack);
	}
	private static boolean isBanner(ItemStack stack)
	{
		return stack!=null&&(stack.getItem() instanceof IShaderItem||isVanillaBanner(stack));
	}
	/** @return the banner or shader that hangs from the powerpack, or null */
	public ItemStack getBanner(ItemStack stack)
	{
		ItemStack banner = getContainedItems(stack)[BANNER_SLOT];
		return isBanner(banner)?banner: null;
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		if(isCapacitor(getContainedItems(stack)[CAPACITOR_SLOT]))
			list.add(EnumChatFormatting.GRAY+StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.energyStored", getEnergyStored(stack)+"/"+getMaxEnergyStored(stack)));
	}
	@Override
	public boolean isValidArmor(ItemStack stack, int armorType, Entity entity)
	{
		return armorType==AttachedItems.POWERPACK.armorType;
	}
	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		return equip(stack, player, AttachedItems.POWERPACK.armorType);
	}
	/** Puts an item on if there is nothing yet */
	static ItemStack equip(ItemStack stack, EntityPlayer player, int armorType)
	{
		if(player.getCurrentArmor(3-armorType)==null)
		{
			player.setCurrentItemOrArmor(4-armorType, stack.copy());
			stack.stackSize = 0;
		}
		return stack;
	}

	@Override
	public void onArmorTick(World world, EntityPlayer player, ItemStack stack)
	{
		tickWorn(stack, world, player);
	}
	/** Takes care of a powerpack that is part of a chestplate */
	public void tickAttached(EntityPlayer player)
	{
		ItemStack chestplate = AttachedItems.POWERPACK.getArmour(player);
		ItemStack stack = AttachedItems.POWERPACK.get(chestplate);
		if(stack==null||stack.getItem()!=this)
			return;
		ItemStack before = stack.copy();
		tickWorn(stack, player.worldObj, player);
		if(!ItemStack.areItemStacksEqual(before, stack))
			AttachedItems.POWERPACK.set(chestplate, stack);
	}
	private void tickWorn(ItemStack stack, World world, EntityPlayer player)
	{
		//The client gets to know the result
		if(world.isRemote||!isCapacitor(getContainedItems(stack)[CAPACITOR_SLOT]))
			return;
		NBTTagCompound upgrades = getUpgrades(stack);
		int before = getEnergyStored(stack), energy = before;
		if(energy > 0)
		{
			for(int slot = 0; slot < 5; slot++)
				energy -= charge(player.getEquipmentInSlot(slot), energy);
			if(upgrades.getBoolean("induction")&&player.ticksExisted%4==0)
				for(int i = 0; i < player.inventory.mainInventory.length&&energy > 0; i++)
					if(i!=player.inventory.currentItem)
						energy -= charge(player.inventory.mainInventory[i], energy);
			if(before!=energy)
				extractEnergy(stack, before-energy, false);
		}
		if(upgrades.getBoolean("antenna"))
			tickAntenna(stack, world, player);
		if(upgrades.getBoolean("magnet")&&energy >= MAGNET_CONSUMPTION)
			tickMagnet(stack, world, player);
	}
	private static int charge(ItemStack stack, int energy)
	{
		if(stack==null||!(stack.getItem() instanceof IEnergyContainerItem)||stack.getItem() instanceof ItemPowerpack||stack.getItem() instanceof ItemBlock)
			return 0;
		return ((IEnergyContainerItem)stack.getItem()).receiveEnergy(stack, Math.min(energy, ITEM_CHARGE_RATE), false);
	}

	private void tickAntenna(ItemStack stack, World world, EntityPlayer player)
	{
		Entity vehicle = player;
		while(vehicle.ridingEntity!=null)
			vehicle = vehicle.ridingEntity;
		boolean grounded = vehicle.onGround;
		if(!grounded&&vehicle instanceof EntityMinecart)
		{
			int x = MathHelper.floor_double(vehicle.posX), y = MathHelper.floor_double(vehicle.posY), z = MathHelper.floor_double(vehicle.posZ);
			grounded = BlockRailBase.func_150049_b_(world, x, y, z)||BlockRailBase.func_150049_b_(world, x, y-1, z);
		}
		if(!grounded)
			return;
		GlobalWireNetwork net = GlobalWireNetwork.getNetwork(world);
		Connection connection = ATTACHED.get(player.getUniqueID());
		if(connection==null)
		{
			connection = findWire(net, player);
			if(connection==null)
				return;
			ATTACHED.put(player.getUniqueID(), connection);
			sendAntenna(player, connection, false);
			if(player.ridingEntity instanceof EntityMinecart)
				travelInTime(world, net, connection, player, player.ridingEntity);
		}
		else if(isWhole(net, connection)&&isInReach(connection, player))
		{
			EnergyConnector source = findBestSource(net, connection);
			if(source!=null)
			{
				int charge = receiveEnergy(stack, Math.min(source.getAvailableEnergy(), ANTENNA_CHARGE_RATE), false);
				if(charge > 0)
					source.extractEnergy(charge);
			}
		}
		else
		{
			ATTACHED.remove(player.getUniqueID());
			sendAntenna(player, connection, true);
		}
	}
	private static void sendAntenna(EntityPlayer player, Connection connection, boolean remove)
	{
		ImmersiveEngineering.packetHandler.sendToAll(new MessagePowerpackAntenna(player.getUniqueID(), remove, connection.getEndA().position, connection.getEndB().position));
	}
	private static Connection findWire(GlobalWireNetwork net, EntityPlayer player)
	{
		int x = MathHelper.floor_double(player.posX), y = MathHelper.floor_double(player.boundingBox.minY-1e-5)+4, z = MathHelper.floor_double(player.posZ);
		for(CollisionInfo info : net.getCollisionData().getCollisionInfo(new ChunkCoordinates(x, y, z)))
		{
			if(!info.isInBlock||!(info.connection.type instanceof IShockingWire))
				continue;
			CatenaryData catenary = info.connection.getCatenaryData();
			Vec3 delta = catenary.delta;
			if(!catenary.isVertical&&Math.abs(delta.yCoord/Math.sqrt(delta.xCoord*delta.xCoord+delta.zCoord*delta.zCoord)) < .5)
				return info.connection;
		}
		return null;
	}
	private static boolean isWhole(GlobalWireNetwork net, Connection connection)
	{
		LocalWireNetwork local = net.getNullableLocalNet(connection.getEndA());
		return local!=null&&local.getConnections(connection.getEndA()).contains(connection);
	}
	private static boolean isInReach(Connection connection, EntityPlayer player)
	{
		ChunkCoordinates start = connection.getEndA().position;
		Vec3 offset = connection.getEndAOffset(), delta = connection.getCatenaryData().delta;
		double tipX = player.posX-start.posX, tipY = player.boundingBox.minY+2.5-start.posY, tipZ = player.posZ-start.posZ;
		double along = ((tipX-offset.xCoord)*delta.xCoord+(tipY-offset.yCoord)*delta.yCoord+(tipZ-offset.zCoord)*delta.zCoord)/delta.dotProduct(delta);
		if(along < 0||along > 1)
			return false;
		return connection.getPoint(along, connection.getEndA()).squareDistanceTo(WireUtils.vec(tipX, tipY, tipZ)) < 8;
	}
	private static EnergyConnector findBestSource(GlobalWireNetwork net, Connection connection)
	{
		EnergyTransferHandler handler = connection.getContainingNet(net).getHandler(EnergyTransferHandler.ID, EnergyTransferHandler.class);
		EnergyConnector best = null;
		if(handler!=null)
			for(EnergyConnector source : handler.getSources().values())
				if(source.getAvailableEnergy() > (best==null?0: best.getAvailableEnergy()))
					best = source;
		return best;
	}
	/** Catching a wire at high speed leaves burning tracks */
	private static void travelInTime(World world, GlobalWireNetwork net, Connection connection, EntityPlayer player, Entity cart)
	{
		Vec3 direction = WireUtils.vec(cart.motionX, cart.motionY, cart.motionZ);
		double speed = direction.lengthVector();
		EnergyConnector source = speed > 2?findBestSource(net, connection): null;
		if(source==null||source.getAvailableEnergy() < LIGHTNING_CONSUMPTION)
			return;
		source.extractEnergy(LIGHTNING_CONSUMPTION);
		world.addWeatherEffect(new EntityLightningBolt(world, player.posX, player.boundingBox.minY, player.posZ));
		for(int side = -1; side <= 1; side += 2)
			for(int i = 1; i <= 80; i++)
			{
				double way = i*.125/speed, aside = side*.625/speed;
				((WorldServer)world).func_147487_a("flame", cart.posX+direction.xCoord*way+direction.zCoord*aside, cart.posY+direction.yCoord*way,
						cart.posZ+direction.zCoord*way-direction.xCoord*aside, 1, 0, 0, 0, 0);
			}
		IEAchievements.unlock(player, "tools/secret_bttf");
	}

	private void tickMagnet(ItemStack stack, World world, EntityPlayer player)
	{
		AxisAlignedBB area = player.boundingBox.expand(MAGNET_RANGE, MAGNET_RANGE, MAGNET_RANGE);
		for(Object o : world.getEntitiesWithinAABB(EntityItem.class, area))
		{
			EntityItem item = (EntityItem)o;
			NBTTagCompound data = item.getEntityData();
			String source = data.getString(Lib.MAGNET_SOURCE_NBT), id = player.getUniqueID().toString();
			if(item.delayBeforeCanPickup > 0||data.hasKey(Lib.MAGNET_PREVENT_NBT)||!source.isEmpty()&&!source.equals(id)||item.getDistanceToEntity(player) <= .001)
				continue;
			if(extractEnergy(stack, MAGNET_CONSUMPTION, false) < MAGNET_CONSUMPTION)
				return;
			if(source.isEmpty())
			{
				item.playSound("immersiveengineering:electromagnet", .125f+player.getRNG().nextFloat()*.25f, 1);
				data.setString(Lib.MAGNET_SOURCE_NBT, id);
			}
			item.motionX = (Math.min(player.posX-item.posX, 1)-player.motionX)*.2;
			item.motionY = (Math.min(player.boundingBox.minY-item.boundingBox.minY, 1)-player.motionY)*.2;
			item.motionZ = (Math.min(player.posZ-item.posZ, 1)-player.motionZ)*.2;
			item.velocityChanged = true;
		}
	}

	/** Gives an electric shock to someone who comes close to attack */
	public void onAttacked(EntityPlayer player, Entity attacker)
	{
		ItemStack stack = AttachedItems.POWERPACK.getWorn(player, this);
		if(stack==null||!getUpgrades(stack).getBoolean("tesla")||!(attacker instanceof EntityLivingBase)||attacker.getDistanceSqToEntity(player) >= 4
				||extractEnergy(stack, TESLA_CONSUMPTION, true)!=TESLA_CONSUMPTION)
			return;
		extractEnergy(stack, TESLA_CONSUMPTION, false);
		AttachedItems.POWERPACK.update(player, stack);
		if(IEDamageSources.causeTeslaDamage(2+player.getRNG().nextInt(4), true).apply(attacker))
			((EntityLivingBase)attacker).addPotionEffect(new PotionEffect(IEPotions.stunned.id, 60));
		player.worldObj.playSoundAtEntity(player, "immersiveengineering:spark", 2.5f, .5f+player.getRNG().nextFloat());
	}

	private int transfer(ItemStack stack, int amount, boolean simulate, boolean receive)
	{
		ItemStack[] contained = getContainedItems(stack);
		ItemStack capacitor = contained[CAPACITOR_SLOT];
		if(!isCapacitor(capacitor))
			return 0;
		ItemBlockCapacitor item = (ItemBlockCapacitor)capacitor.getItem();
		int moved = receive?item.receiveEnergy(capacitor, amount, simulate): item.extractEnergy(capacitor, amount, simulate);
		if(!simulate&&moved > 0)
			setContainedItems(stack, contained);
		return moved;
	}
	@Override
	public int receiveEnergy(ItemStack container, int maxReceive, boolean simulate)
	{
		return transfer(container, maxReceive, simulate, true);
	}
	@Override
	public int extractEnergy(ItemStack container, int maxExtract, boolean simulate)
	{
		return transfer(container, maxExtract, simulate, false);
	}
	@Override
	public int getEnergyStored(ItemStack container)
	{
		ItemStack capacitor = getContainedItems(container)[CAPACITOR_SLOT];
		return isCapacitor(capacitor)?((ItemBlockCapacitor)capacitor.getItem()).getEnergyStored(capacitor): 0;
	}
	@Override
	public int getMaxEnergyStored(ItemStack container)
	{
		ItemStack capacitor = getContainedItems(container)[CAPACITOR_SLOT];
		return isCapacitor(capacitor)?((ItemBlockCapacitor)capacitor.getItem()).getMaxEnergyStored(capacitor): 0;
	}

	@Override
	public void removeFromWorkbench(EntityPlayer player, ItemStack stack)
	{
		ItemStack[] contents = getContainedItems(stack);
		if(contents[0]!=null&&contents[2]!=null&&contents[3]!=null)
			IEAchievements.unlock(player, "tools/upgrade_powerpack");
	}
}
