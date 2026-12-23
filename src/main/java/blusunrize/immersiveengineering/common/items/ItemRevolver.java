package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.api.tool.BulletHandler.IBullet;
import blusunrize.immersiveengineering.api.tool.ZoomHandler.IZoomTool;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.api.tool.IBulletContainer;
import blusunrize.immersiveengineering.api.tool.ITool;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershot;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.ItemCooldowns;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.network.MessageSpeedloaderSync;

public class ItemRevolver extends ItemUpgradeableTool implements IShaderEquipableItem, ITool, IBulletContainer, IZoomTool
{
	private static final String RELOAD_END = "reloadEnd";
	private static final int RELOAD_TIME = 60;

	public ItemRevolver()
	{
		super("revolver", 1, "REVOLVER");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister ir)
	{
	}

	@Override
	public int getInternalSlots(ItemStack stack)
	{
		return 18+2+1;
	}
	@Override
	public Slot[] getWorkbenchSlots(Container container, ItemStack stack, IInventory invItem)
	{
		return new Slot[]
				{
				new IESlot.Upgrades(container, invItem,18+0, 80,32, "REVOLVER", stack, true),
				new IESlot.Upgrades(container, invItem,18+1,100,32, "REVOLVER", stack, true),
				new IESlot.Shader(container, invItem,20,130,32, stack)
				};
	}
	@Override
	public boolean canModify(ItemStack stack)
	{
		return true;
	}

	@Override
	public void setShaderItem(ItemStack stack, ItemStack shader)
	{
		ItemStack[] contained = this.getContainedItems(stack);
		contained[20] =  shader;
		this.setContainedItems(stack, contained);
	}
	@Override
	public ItemStack getShaderItem(ItemStack stack)
	{
		ItemStack[] contained = this.getContainedItems(stack);
		return contained[20];
	}
	@Override
	public String getShaderType()
	{
		return "revolver";
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv)
	{
		String tag = getRevolverDisplayTag(stack);
		if(tag.isEmpty())
			tag = ItemNBTHelper.getString(stack, "flavour");
		list.add(StatCollector.translateToLocal(Lib.DESC_FLAVOUR+"revolver"+(tag.isEmpty()?"": "."+tag)));
		RevolverPerk.addTooltip(stack, list);
		ItemStack shader = getShaderItem(stack);
		if(shader!=null)
			list.add(EnumChatFormatting.DARK_GRAY+shader.getDisplayName());
	}
	@Override
	public String getItemStackDisplayName(ItemStack stack)
	{
		String tag = getRevolverDisplayTag(stack);
		String key = "item.immersiveengineering.revolver."+tag;
		return !tag.isEmpty()&&StatCollector.canTranslate(key)?StatCollector.translateToLocal(key): super.getItemStackDisplayName(stack);
	}
	@Override
	public boolean isFull3D()
	{
		return true;
	}

	@Override
	public Multimap getAttributeModifiers(ItemStack stack)
	{
		Multimap multimap = super.getAttributeModifiers(stack);
		double melee = getUpgrades(stack).getDouble("melee");
		if(melee!=0)
			multimap.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(field_111210_e, "Weapon modifier", melee, 0));
		double speed = getUpgrades(stack).getDouble("speed");
		if(speed!=0)
			multimap.put(SharedMonsterAttributes.movementSpeed.getAttributeUnlocalizedName(), new AttributeModifier(field_111210_e, "Weapon modifier", speed, 1));
		return multimap;
	}

	@Override
	public EnumAction getItemUseAction(ItemStack p_77661_1_)
	{
		return EnumAction.bow;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack revolver, World world, EntityPlayer player)
	{
		if(player.isSneaking())
		{
			if(!world.isRemote)
				player.openGui(ImmersiveEngineering.instance, Lib.GUIID_Revolver, world, (int)player.posX, (int)player.posY, (int)player.posZ);
			return revolver;
		}
		if(this.getUpgrades(revolver).getBoolean("nerf"))
		{
			if(!world.isRemote)
				world.playSoundAtEntity(player, "random.pop", 1, .6f);
			return revolver;
		}
		if(ItemCooldowns.isActive(player, this))
			return revolver;
		ItemStack[] bullets = getBullets(revolver);
		boolean empty = true;
		for(ItemStack bullet : bullets)
			empty &= BulletHandler.getBullet(bullet)==null;
		if(empty&&useSpeedloader(world, player, revolver, bullets))
			return revolver;
		IBullet bullet = BulletHandler.getBullet(bullets[0]);
		if(bullet!=null)
		{
			if(!world.isRemote)
			{
				float noise = fireProjectile(world, player, revolver, bullet, bullets[0]);
				Utils.attractEnemies(player, 64*noise);
			}
			bullets[0] = bullet.getCasing(bullets[0]);
		}
		else if(!world.isRemote)
			world.playSoundAtEntity(player, "note.hat", 1, 1);
		rotateCylinder(revolver, player, true, bullets);
		ItemCooldowns.add(player, this, getMaxShootCooldown(revolver));
		return revolver;
	}

	/** Drops the casings and takes the cartridges of a speedloader in the inventory, if there is one */
	private boolean useSpeedloader(World world, EntityPlayer player, ItemStack revolver, ItemStack[] casings)
	{
		for(int i = 0; i < player.inventory.getSizeInventory(); i++)
		{
			ItemStack stack = player.inventory.getStackInSlot(i);
			if(stack==null||!(stack.getItem() instanceof ItemSpeedloader)||((ItemSpeedloader)stack.getItem()).isEmpty(stack))
				continue;
			if(!world.isRemote)
			{
				for(ItemStack casing : casings)
					if(casing!=null)
						world.spawnEntityInWorld(new EntityItem(world, player.posX, player.posY, player.posZ, casing));
				ItemStack[] loaded = ((ItemSpeedloader)stack.getItem()).getBullets(stack);
				//the magazine is not filled
				int extra = getBulletCount(revolver)-loaded.length;
				ItemStack[] bullets = new ItemStack[getBulletCount(revolver)];
				for(int j = 0; j < loaded.length; j++)
					bullets[j < 2?j: j+extra] = loaded[j];
				setBullets(revolver, bullets);
				((ItemSpeedloader)stack.getItem()).setContainedItems(stack, new ItemStack[loaded.length]);
				player.inventory.markDirty();
				if(player instanceof EntityPlayerMP)
					ImmersiveEngineering.packetHandler.sendTo(new MessageSpeedloaderSync(i), (EntityPlayerMP)player);
			}
			revolver.getTagCompound().setLong(RELOAD_END, world.getTotalWorldTime()+RELOAD_TIME);
			ItemCooldowns.add(player, this, RELOAD_TIME);
			return true;
		}
		return false;
	}
	/** @return how many ticks are left until the revolver is closed again */
	public static float getReloadTimer(ItemStack revolver, World world, float partialTicks)
	{
		if(world==null||!revolver.hasTagCompound()||!revolver.getTagCompound().hasKey(RELOAD_END))
			return 0;
		float left = revolver.getTagCompound().getLong(RELOAD_END)-world.getTotalWorldTime()-partialTicks;
		return left > RELOAD_TIME?0: Math.max(0, left);
	}

	/** @return how loud it was */
	public static float fireProjectile(World world, EntityPlayer shooter, ItemStack revolver, IBullet bullet, ItemStack cartridge)
	{
		ItemRevolver item = (ItemRevolver)revolver.getItem();
		EntityRevolvershot.shoot(world, shooter, Vec3.createVectorHelper(shooter.posX, shooter.posY+shooter.getEyeHeight(), shooter.posZ),
				shooter.getLookVec(), cartridge, item.getUpgrades(revolver).getBoolean("electro"));
		float noise = (float)item.getUpgraded(revolver, RevolverPerk.NOISE)/2;
		String sound = bullet.getSound();
		world.playSoundAtEntity(shooter, sound==null?"immersiveengineering:revolver_fire": sound, noise, 1);
		return noise;
	}
	/** @return the value of upgrades and perks together */
	private double getUpgraded(ItemStack revolver, RevolverPerk perk)
	{
		String key = perk.name().toLowerCase(Locale.US);
		NBTTagCompound upgrades = getUpgrades(revolver);
		return perk.concat(upgrades.hasKey(key)?upgrades.getDouble(key): perk.median, RevolverPerk.getValue(revolver, perk));
	}
	public int getMaxShootCooldown(ItemStack stack)
	{
		return (int)Math.ceil(15*getUpgraded(stack, RevolverPerk.COOLDOWN));
	}

	@Override
	public int getBulletCount(ItemStack revolver)
	{
		return 8+this.getUpgrades(revolver).getInteger("bullets");
	}
	@Override
	public ItemStack[] getBullets(ItemStack revolver)
	{
		return Arrays.copyOf(this.getContainedItems(revolver), getBulletCount(revolver));
	}
	public void setBullets(ItemStack revolver, ItemStack[] bullets)
	{
		ItemStack[] contained = this.getContainedItems(revolver);
		for(int i = 0; i < 18; i++)
			contained[i] = i < bullets.length?bullets[i]: null;
		this.setContainedItems(revolver, contained);
	}
	private void rotateCylinder(ItemStack revolver, EntityPlayer player, boolean forward, ItemStack[] bullets)
	{
		ItemStack[] turned = new ItemStack[bullets.length];
		for(int i = 0; i < turned.length; i++)
			turned[(i+(forward?-1: 1)+turned.length)%turned.length] = bullets[i];
		setBullets(revolver, turned);
		player.inventory.markDirty();
	}
	public void rotateCylinder(ItemStack revolver, EntityPlayer player, boolean forward)
	{
		rotateCylinder(revolver, player, forward, getBullets(revolver));
	}

	private static final float[] ZOOM_STEPS = {.3125f, .4f, .5f, .625f};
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

	public NBTTagCompound getUpgradeBase(ItemStack stack)
	{
		return ItemNBTHelper.getTagCompound(stack, "baseUpgrades");
	}

	public String getRevolverDisplayTag(ItemStack revolver)
	{
		String tag = ItemNBTHelper.getString(revolver, "elite");
		if(!tag.isEmpty())
		{
			int split = tag.lastIndexOf("_");
			if(split<0)
				split = tag.length();
			return tag.substring(0,split);
		}
		return "";
	}

	/** @return the parts that are only on special revolvers */
	public String[] getRenderAdditions(ItemStack revolver)
	{
		String key = ItemNBTHelper.getString(revolver, "elite");
		if(key.isEmpty())
			key = ItemNBTHelper.getString(revolver, "flavour");
		SpecialRevolver special = specialRevolversByTag.get(key);
		return special==null||special.renderAdditions==null?new String[0]: special.renderAdditions;
	}

	@Override
	public void onCreated(ItemStack stack, World world, EntityPlayer player)
	{
		if(stack==null || player==null)
			return;

		String uuid = player.getUniqueID().toString();
		if(specialRevolvers.containsKey(uuid))
		{
			ArrayList<SpecialRevolver> list = new ArrayList(specialRevolvers.get(uuid));
			if(!list.isEmpty())
			{
				list.add(null);
				String existingTag = ItemNBTHelper.getString(stack, "elite");
				if(existingTag.isEmpty())
					applySpecialCrafting(stack, list.get(0));
				else
				{
					int i=0;
					for(; i<list.size(); i++)
						if(list.get(i)!=null && existingTag.equals(list.get(i).tag))
							break;
					int next = (i+1)%list.size();
					applySpecialCrafting(stack, list.get(next));
				}
			}
		}
		this.recalculateUpgrades(stack);
	}
	public void applySpecialCrafting(ItemStack stack, SpecialRevolver r)
	{
		if(r==null)
		{
			ItemNBTHelper.remove(stack, "elite");
			ItemNBTHelper.remove(stack, "flavour");
			ItemNBTHelper.remove(stack, "baseUpgrades");
			return;
		}
		if(r.tag!=null && !r.tag.isEmpty())
			ItemNBTHelper.setString(stack, "elite", r.tag);
		if(r.flavour!=null && !r.flavour.isEmpty())
			ItemNBTHelper.setString(stack, "flavour", r.flavour);
		NBTTagCompound baseUpgrades = new NBTTagCompound();
		for(Map.Entry<String, Object> e : r.baseUpgrades.entrySet())
		{
			if(e.getValue() instanceof Boolean)
				baseUpgrades.setBoolean(e.getKey(), (Boolean)e.getValue());
			else if(e.getValue() instanceof Integer)
				baseUpgrades.setInteger(e.getKey(), (Integer)e.getValue());
			else if(e.getValue() instanceof Float)
				baseUpgrades.setDouble(e.getKey(), (Float)e.getValue());
			else if(e.getValue() instanceof Double)
				baseUpgrades.setDouble(e.getKey(), (Double)e.getValue());
			else if(e.getValue() instanceof String)
				baseUpgrades.setString(e.getKey(), (String)e.getValue());
		}
		ItemNBTHelper.setTagCompound(stack, "baseUpgrades", baseUpgrades);
	}
	@Override
	public void removeFromWorkbench(EntityPlayer player, ItemStack stack)
	{
		ItemStack[] contents = this.getContainedItems(stack);
		if(contents[18]!=null&&contents[19]!=null)
			player.triggerAchievement(IEAchievements.upgradeRevolver);
	}

	public static final ArrayListMultimap<String, SpecialRevolver> specialRevolvers = ArrayListMultimap.create();
	public static final Map<String, SpecialRevolver> specialRevolversByTag = new HashMap<String, SpecialRevolver>();

	public static class SpecialRevolver
	{
		public final String[] uuid;
		public final String tag;
		public final String flavour;
		public final HashMap<String, Object> baseUpgrades;
		public final String[] renderAdditions;
		public SpecialRevolver(String[] uuid, String tag, String flavour, HashMap<String, Object> baseUpgrades, String[] renderAdditions)
		{
			this.uuid=uuid;
			this.tag=tag;
			this.flavour=flavour;
			this.baseUpgrades=baseUpgrades;
			this.renderAdditions=renderAdditions;
		}
	}

	@Override
	public boolean isTool(ItemStack item)
	{
		return true;
	}
}
