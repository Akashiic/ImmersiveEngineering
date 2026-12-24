package blusunrize.immersiveengineering.common.items;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.google.common.collect.ImmutableSet;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseBuzzsaw;
import blusunrize.immersiveengineering.api.tool.IScrollwheel;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.ModernSound;
import blusunrize.immersiveengineering.common.util.TreeFeller;
import blusunrize.immersiveengineering.common.util.compat.EtFuturumHelper;

public class ItemBuzzsaw extends ItemDieselTool implements IScrollwheel
{
	private static final String BLADES = "blades";
	/** The slots of the blade in use and of the spare ones */
	private static final int[] BLADE_SLOTS = {0, 3, 4};

	public ItemBuzzsaw()
	{
		super("buzzsaw", "BUZZSAW");
	}

	/** The item is drawn as a model; the icon only serves the particles of a broken tool */
	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister ir)
	{
		this.icons[0] = ir.registerIcon("immersiveengineering:sawblade");
	}

	/* Workbench */

	@Override
	public int getInternalSlots(ItemStack stack)
	{
		return 5;
	}
	@Override
	public ResourceLocation getShaderType()
	{
		return ShaderCaseBuzzsaw.TYPE;
	}
	public static boolean isSawblade(ItemStack stack)
	{
		return stack!=null&&stack.getItem() instanceof ItemSawblade;
	}
	public boolean hasQuiver(ItemStack stack)
	{
		return getUpgrades(stack).getBoolean("spareblades");
	}
	private static boolean isQuiver(ItemStack upgrade)
	{
		return upgrade!=null&&upgrade.getItem()==IEContent.itemToolUpgrades&&upgrade.getItemDamage()==ItemToolUpgrade.BUZZSAW_SPAREBLADES;
	}
	@Override
	public Slot[] getWorkbenchSlots(Container container, ItemStack stack, IInventory invItem)
	{
		boolean quiver = hasQuiver(stack);
		List<Slot> slots = new ArrayList<Slot>();
		slots.add(new IESlot.Sawblade(container, invItem, 0, quiver?88: 98, 22));
		slots.add(new IESlot.Upgrades(container, invItem, 1, 88, 52, "BUZZSAW", stack, true));
		slots.add(new IESlot.Upgrades(container, invItem, 2, 108, 52, "BUZZSAW", stack, true));
		if(quiver)
		{
			slots.add(new IESlot.Sawblade(container, invItem, 3, 108, 12));
			slots.add(new IESlot.Sawblade(container, invItem, 4, 108, 32));
		}
		return slots.toArray(new Slot[slots.size()]);
	}
	/** The quiver takes the spare blades along */
	@Override
	public ItemStack getUpgradeAfterRemoval(ItemStack stack, ItemStack upgrade)
	{
		if(!isQuiver(upgrade))
			return upgrade;
		NBTTagList blades = new NBTTagList();
		for(int i = 1; i < BLADE_SLOTS.length; i++)
		{
			ItemStack blade = getSawblade(stack, i);
			if(blade==null)
				continue;
			NBTTagCompound tag = blade.writeToNBT(new NBTTagCompound());
			tag.setByte("Slot", (byte)i);
			blades.appendTag(tag);
		}
		ItemStack removed = upgrade.copy();
		if(blades.tagCount() > 0)
			removed.setTagInfo(BLADES, blades);
		return removed;
	}
	@Override
	public void removeUpgrade(ItemStack stack, EntityPlayer player, ItemStack upgrade)
	{
		if(isQuiver(upgrade))
			for(int i = 1; i < BLADE_SLOTS.length; i++)
				setSawblade(stack, null, i);
	}
	@Override
	public void recalculateUpgrades(ItemStack stack)
	{
		super.recalculateUpgrades(stack);
		ItemStack[] contained = getContainedItems(stack);
		boolean changed = false;
		for(int slot = 1; slot <= 2; slot++)
			if(isQuiver(contained[slot])&&contained[slot].hasTagCompound()&&contained[slot].getTagCompound().hasKey(BLADES))
			{
				NBTTagList blades = contained[slot].getTagCompound().getTagList(BLADES, 10);
				for(int i = 0; i < blades.tagCount(); i++)
				{
					int spare = blades.getCompoundTagAt(i).getByte("Slot");
					if(spare > 0&&spare < BLADE_SLOTS.length)
						contained[BLADE_SLOTS[spare]] = ItemStack.loadItemStackFromNBT(blades.getCompoundTagAt(i));
				}
				contained[slot].getTagCompound().removeTag(BLADES);
				if(contained[slot].getTagCompound().hasNoTags())
					contained[slot].setTagCompound(null);
				changed = true;
			}
		if(changed)
			setContainedItems(stack, contained);
	}

	/* Blades */

	/** @param spare 0 for the one in use */
	public ItemStack getSawblade(ItemStack stack, int spare)
	{
		ItemStack blade = getContainedItems(stack)[BLADE_SLOTS[spare]];
		return isSawblade(blade)?blade: null;
	}
	public void setSawblade(ItemStack stack, ItemStack blade, int spare)
	{
		ItemStack[] contained = getContainedItems(stack);
		contained[BLADE_SLOTS[spare]] = blade;
		setContainedItems(stack, contained);
	}
	@Override
	public void setContainedItems(ItemStack stack, ItemStack[] contained)
	{
		super.setContainedItems(stack, contained);
		setEnchantment(stack, Enchantment.silkTouch.effectId, isSawblade(contained[0])&&((ItemSawblade)contained[0].getItem()).hasSilkTouch()?1: 0);
	}
	@Override
	public ItemStack getHead(ItemStack stack)
	{
		return getSawblade(stack, 0);
	}
	@Override
	public void setHead(ItemStack stack, ItemStack blade)
	{
		setSawblade(stack, blade, 0);
	}
	private ItemSawblade getBlade(ItemStack stack)
	{
		ItemStack head = getHead(stack);
		return head==null?null: (ItemSawblade)head.getItem();
	}
	@Override
	public int getMaxHeadDamage(ItemStack stack)
	{
		ItemStack head = getHead(stack);
		return head==null?0: head.getMaxDamage();
	}
	@Override
	public int getHeadDamage(ItemStack stack)
	{
		ItemStack head = getHead(stack);
		return head==null?0: head.getItemDamage();
	}
	@Override
	protected void damageHead(ItemStack head, int amount, EntityLivingBase living)
	{
		if(living instanceof EntityPlayer&&((EntityPlayer)living).capabilities.isCreativeMode)
			return;
		if(head.getItemDamage()+amount < head.getMaxDamage())
			head.setItemDamage(head.getItemDamage()+amount);
		else
		{
			living.worldObj.playSoundAtEntity(living, "random.break", .8f, .8f+living.worldObj.rand.nextFloat()*.4f);
			head.stackSize = 0;
		}
	}
	@Override
	protected double getAttackDamage(ItemStack stack, ItemStack head)
	{
		return ((ItemSawblade)head.getItem()).getDamage();
	}
	@Override
	public void onScrollwheel(ItemStack stack, EntityPlayer player, boolean forward)
	{
		if(!hasQuiver(stack))
			return;
		ItemStack[] blades = {getSawblade(stack, 0), getSawblade(stack, 1), getSawblade(stack, 2)};
		for(int i = 0; i < blades.length; i++)
			setSawblade(stack, blades[(i+(forward?2: 1))%3], i);
	}

	/* Looks */

	@Override
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		addFuelInformation(stack, list);
		addHeadInformation(stack, list, "buzzsaw.noBlade", "buzzsaw.bladeDamage");
	}

	/* Work */

	@Override
	public boolean isEffective(ItemStack stack, Block block, int meta)
	{
		ItemSawblade blade = getBlade(stack);
		return blade!=null&&blade.isEffective(block, meta);
	}
	@Override
	public int getMiningLevel(ItemStack stack)
	{
		return getHead(stack)==null?-1: 3;
	}
	@Override
	public Set<String> getToolClasses(ItemStack stack)
	{
		return canToolBeUsed(stack)?ImmutableSet.of(getBlade(stack).getToolClass()): ImmutableSet.of();
	}
	@Override
	public int getHarvestLevel(ItemStack stack, String toolClass)
	{
		return getToolClasses(stack).contains(toolClass)?getMiningLevel(stack): -1;
	}
	@Override
	public boolean canHarvestBlock(Block block, ItemStack stack)
	{
		return isEffective(stack, block, 0)&&canToolBeUsed(stack);
	}
	@Override
	public float getDigSpeed(ItemStack stack, Block block, int meta)
	{
		return isEffective(stack, block, meta)&&canToolBeUsed(stack)?getBlade(stack).getSpeed(): 1;
	}
	@Override
	protected int getToolDamageFromBlock(ItemStack stack, Block block, int meta)
	{
		ItemSawblade blade = getBlade(stack);
		return blade==null?0: blade.getDamageFromBlock(block==null||isEffective(stack, block, meta));
	}
	@Override
	protected void consumeDurability(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase living)
	{
		if(block==null||!block.isLeaves(world, x, y, z)||world.rand.nextInt(10)==0)
			super.consumeDurability(stack, world, block, x, y, z, living);
	}
	@Override
	public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase living)
	{
		consumeDurability(stack, world, block, x, y, z, living);
		if(!world.isRemote&&living instanceof EntityPlayerMP&&!living.isSneaking()&&canToolBeUsed(stack)&&getBlade(stack).canFellTrees()
				&&TreeFeller.isTree(world, x, y, z))
			TreeFeller.fell(world, x, y, z, (EntityPlayerMP)living, stack);
		return true;
	}
	/** One block of a tree that the player cut down */
	public void breakBlockOfTree(ItemStack stack, World world, int x, int y, int z, EntityPlayerMP player)
	{
		if(!world.isAirBlock(x, y, z)&&world.getBlock(x, y, z).getPlayerRelativeBlockHardness(player, world, x, y, z)!=0)
			breakExtraBlock(stack, world, x, y, z, player);
	}
	/** Takes the bark off logs, where another mod has such logs without bark */
	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		ItemSawblade blade = getBlade(stack);
		if(blade==null||!blade.canStrip()||!player.canPlayerEdit(x, y, z, side, stack)||!EtFuturumHelper.stripLog(world, x, y, z))
			return false;
		ModernSound.AXE_STRIP.play(world, x+.5, y+.5, z+.5, 1, 1);
		if(!world.isRemote)
		{
			ItemStack head = getHead(stack);
			damageHead(head, 1, player);
			setHead(stack, head.stackSize > 0?head: null);
		}
		return true;
	}

	/* Sounds */

	@Override
	public String getIdleSound(ItemStack stack)
	{
		return "immersiveengineering:buzzsaw_idle";
	}
	@Override
	public String getBusySound(ItemStack stack)
	{
		return "immersiveengineering:buzzsaw_busy";
	}
	@Override
	public String getFadingSound(ItemStack stack)
	{
		return "immersiveengineering:buzzsaw_fade";
	}
	@Override
	public String getAttackSound(ItemStack stack)
	{
		return "immersiveengineering:buzzsaw_attack";
	}
	@Override
	public String getHarvestSound(ItemStack stack)
	{
		return getBlade(stack) instanceof ItemSawblade.Rockcutter?"immersiveengineering:buzzsaw_harvest_grind": "immersiveengineering:buzzsaw_harvest_saw";
	}
	@Override
	public boolean noisySameStack(ItemStack mainStack, ItemStack otherStack)
	{
		return otherStack!=null&&otherStack.getItem()==this&&getBlade(mainStack)==getBlade(otherStack);
	}

	@Override
	public void removeFromWorkbench(EntityPlayer player, ItemStack stack)
	{
		ItemStack[] contents = getContainedItems(stack);
		if(contents[0]!=null&&contents[1]!=null&&contents[2]!=null)
			IEAchievements.unlock(player, "tools/upgrade_buzzsaw");
	}
}
