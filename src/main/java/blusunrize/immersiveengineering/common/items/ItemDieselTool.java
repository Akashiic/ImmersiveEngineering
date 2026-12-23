package blusunrize.immersiveengineering.common.items;

import java.util.List;
import java.util.UUID;

import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import blusunrize.immersiveengineering.api.tool.INoisyTool;
import blusunrize.immersiveengineering.api.tool.ITool;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import com.google.common.collect.Multimap;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

/** A tool that burns fuel and wears out the head or blade in it */
public abstract class ItemDieselTool extends ItemUpgradeableTool implements IShaderEquipableItem, IFluidContainerItem, ITool, INoisyTool
{
	protected static final int CAPACITY = 2000;
	private static final UUID ATTACK_DAMAGE = field_111210_e;

	public ItemDieselTool(String name, String upgradeType, String... subNames)
	{
		super(name, 1, upgradeType, subNames);
	}

	/* What the drill and the buzzsaw do in their own way */

	public abstract ItemStack getHead(ItemStack tool);
	public abstract void setHead(ItemStack tool, ItemStack head);
	public abstract int getMaxHeadDamage(ItemStack stack);
	public abstract int getHeadDamage(ItemStack stack);
	/** Damages the head only, without putting it back into the tool. Its size becomes 0 when it breaks. */
	protected abstract void damageHead(ItemStack head, int amount, EntityLivingBase living);
	protected abstract double getAttackDamage(ItemStack stack, ItemStack head);
	/** @return whether the tool is made for this block */
	public abstract boolean isEffective(ItemStack stack, Block block, int meta);
	/** @return the mining level of the tool as it is now, or -1 */
	public abstract int getMiningLevel(ItemStack stack);
	protected abstract int getShaderSlot();

	/** @return whether there is fuel and a head that is not worn out */
	public boolean canToolBeUsed(ItemStack stack)
	{
		return getHeadDamage(stack) < getMaxHeadDamage(stack)&&getFluid(stack)!=null;
	}
	/** Replaces the rules of the game for what a player can harvest */
	public boolean canHarvest(ItemStack stack, Block block, int meta, EntityPlayer player)
	{
		return isEffective(stack, block, meta)&&canToolBeUsed(stack)&&getMiningLevel(stack) >= block.getHarvestLevel(meta);
	}

	/* Upgrades and shader */

	@Override
	public boolean canModify(ItemStack stack)
	{
		return true;
	}
	@Override
	public void finishUpgradeRecalculation(ItemStack stack)
	{
		FluidStack fuel = getFluid(stack);
		if(fuel!=null&&fuel.amount > getCapacity(stack))
		{
			fuel.amount = getCapacity(stack);
			ItemNBTHelper.setFluidStack(stack, "fuel", fuel);
		}
	}
	@Override
	public void setShaderItem(ItemStack stack, ItemStack shader)
	{
		ItemStack[] contained = getContainedItems(stack);
		contained[getShaderSlot()] = shader;
		setContainedItems(stack, contained);
	}
	@Override
	public ItemStack getShaderItem(ItemStack stack)
	{
		return getContainedItems(stack)[getShaderSlot()];
	}
	/** Enchantments that come from an upgrade or a blade come and go together with it */
	protected static void setEnchantment(ItemStack stack, int id, int level)
	{
		NBTTagList old = stack.getEnchantmentTagList();
		NBTTagList enchantments = new NBTTagList();
		if(old!=null)
			for(int i = 0; i < old.tagCount(); i++)
				if(old.getCompoundTagAt(i).getShort("id")!=id)
					enchantments.appendTag(old.getCompoundTagAt(i));
		if(level > 0)
		{
			NBTTagCompound enchantment = new NBTTagCompound();
			enchantment.setShort("id", (short)id);
			enchantment.setShort("lvl", (short)level);
			enchantments.appendTag(enchantment);
		}
		if(enchantments.tagCount() > 0)
			stack.setTagInfo("ench", enchantments);
		else if(stack.hasTagCompound())
			stack.getTagCompound().removeTag("ench");
	}

	/* Looks */

	protected void addFuelInformation(ItemStack stack, List<String> list)
	{
		FluidStack fuel = getFluid(stack);
		if(fuel!=null)
			list.add(fuel.getFluid().getRarity(fuel).rarityColor+StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"flavour.fluidStack", fuel.getLocalizedName(), fuel.amount, getCapacity(stack)));
		else
			list.add(StatCollector.translateToLocal(Lib.CANON_DESC+"flavour.drill.empty"));
	}
	protected void addHeadInformation(ItemStack stack, List<String> list, String none, String status)
	{
		if(getHead(stack)==null)
			list.add(StatCollector.translateToLocal(Lib.CANON_DESC+"flavour."+none));
		else
		{
			float part = 1-getHeadDamage(stack)/(float)getMaxHeadDamage(stack);
			list.add(StatCollector.translateToLocal(Lib.CANON_DESC+"flavour."+status)+" "+getColour(part)
					+StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.percent", (int)(part*100)));
		}
	}
	static EnumChatFormatting getColour(float part)
	{
		return part < .1?EnumChatFormatting.RED: part < .3?EnumChatFormatting.GOLD: part < .6?EnumChatFormatting.YELLOW: EnumChatFormatting.GREEN;
	}
	@Override
	public boolean isFull3D()
	{
		return true;
	}
	/** The arm doesn't swing */
	@Override
	public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack)
	{
		return true;
	}
	@Override
	public EnumAction getItemUseAction(ItemStack stack)
	{
		return EnumAction.bow;
	}
	@Override
	public double getDurabilityForDisplay(ItemStack stack)
	{
		return getHeadDamage(stack)/(double)getMaxHeadDamage(stack);
	}
	@Override
	public boolean showDurabilityBar(ItemStack stack)
	{
		return getHeadDamage(stack) > 0;
	}

	/* Work */

	@Override
	public int getItemEnchantability()
	{
		return 0;
	}
	@Override
	@SuppressWarnings("unchecked")
	public Multimap getAttributeModifiers(ItemStack stack)
	{
		Multimap modifiers = super.getAttributeModifiers(stack);
		ItemStack head = getHead(stack);
		if(head!=null&&canToolBeUsed(stack))
			modifiers.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(ATTACK_DAMAGE, "Tool modifier", getAttackDamage(stack, head), 0));
		return modifiers;
	}
	@Override
	public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker)
	{
		consumeDurability(stack, attacker.worldObj, null, 0, 0, 0, attacker);
		return true;
	}
	protected int getToolDamageFromBlock(ItemStack stack, Block block, int meta)
	{
		return block==null||isEffective(stack, block, meta)?1: 3;
	}
	/** @param block that was broken at the position, or null after hitting something */
	protected void consumeDurability(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase living)
	{
		if(world.isRemote||block!=null&&block.getBlockHardness(world, x, y, z)==0)
			return;
		ItemStack head = getHead(stack);
		if(head==null)
			return;
		int damage = getToolDamageFromBlock(stack, block, block==null?0: world.getBlockMetadata(x, y, z));
		if(!getUpgrades(stack).getBoolean("oiled")||world.rand.nextInt(4)==0)
			damageHead(head, damage, living);
		setHead(stack, head.stackSize > 0?head: null);
		drain(stack, 1, true);
	}
	/** Breaks one more block, as if the player had done it */
	protected void breakExtraBlock(ItemStack stack, World world, int x, int y, int z, EntityPlayerMP player)
	{
		BlockEvent.BreakEvent event = ForgeHooks.onBlockBreakEvent(world, player.theItemInWorldManager.getGameType(), player, x, y, z);
		if(event.isCanceled())
			return;
		Block block = world.getBlock(x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		boolean creative = player.capabilities.isCreativeMode;
		if(!creative)
			onExtraBlockMined(stack, world, block, x, y, z, player);
		block.onBlockHarvested(world, x, y, z, meta, player);
		if(block.removedByPlayer(world, player, x, y, z, !creative))
		{
			block.onBlockDestroyedByPlayer(world, x, y, z, meta);
			if(!creative)
			{
				block.harvestBlock(world, player, x, y, z, meta);
				block.dropXpOnBlockBreak(world, x, y, z, event.getExpToDrop());
			}
		}
		world.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(block)+(meta<<12));
		player.playerNetServerHandler.sendPacket(new S23PacketBlockChange(x, y, z, world));
	}
	protected void onExtraBlockMined(ItemStack stack, World world, Block block, int x, int y, int z, EntityPlayer player)
	{
		consumeDurability(stack, world, block, x, y, z, player);
	}

	/* Fuel */

	@Override
	public FluidStack getFluid(ItemStack container)
	{
		FluidStack fuel = ItemNBTHelper.getFluidStack(container, "fuel");
		return fuel!=null&&fuel.amount > 0?fuel: null;
	}
	@Override
	public int getCapacity(ItemStack container)
	{
		return CAPACITY+getUpgrades(container).getInteger("capacity");
	}
	@Override
	public int fill(ItemStack container, FluidStack resource, boolean doFill)
	{
		if(resource==null||!DieselHandler.isValidDrillFuel(resource.getFluid()))
			return 0;
		FluidStack fuel = getFluid(container);
		if(fuel!=null&&!fuel.isFluidEqual(resource))
			return 0;
		int accepted = Math.min(resource.amount, getCapacity(container)-(fuel==null?0: fuel.amount));
		if(accepted <= 0)
			return 0;
		if(doFill)
			ItemNBTHelper.setFluidStack(container, "fuel", new FluidStack(resource, accepted+(fuel==null?0: fuel.amount)));
		return accepted;
	}
	@Override
	public FluidStack drain(ItemStack container, int maxDrain, boolean doDrain)
	{
		FluidStack fuel = getFluid(container);
		if(fuel==null)
			return null;
		FluidStack drained = new FluidStack(fuel, Math.min(maxDrain, fuel.amount));
		if(doDrain)
		{
			fuel.amount -= drained.amount;
			if(fuel.amount <= 0)
				ItemNBTHelper.remove(container, "fuel");
			else
				ItemNBTHelper.setFluidStack(container, "fuel", fuel);
		}
		return drained;
	}

	@Override
	public boolean isTool(ItemStack item)
	{
		return true;
	}

	/* Sounds */

	@Override
	public boolean ableToMakeNoise(ItemStack stack)
	{
		return canToolBeUsed(stack);
	}
}
