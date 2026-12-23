package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseDrill;
import java.util.List;
import java.util.Set;

import blusunrize.immersiveengineering.api.tool.IDrillHead;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.MineableBlocks;
import com.google.common.collect.ImmutableSet;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ItemDrill extends ItemDieselTool
{
	private static final String SINGLE_BLOCK = "singleBlock";

	public ItemDrill()
	{
		super("drill", "DRILL", "diesel");
	}

	/* Workbench */

	@Override
	public int getInternalSlots(ItemStack stack)
	{
		return 4;
	}
	@Override
	public ResourceLocation getShaderType()
	{
		return ShaderCaseDrill.TYPE;
	}
	@Override
	public Slot[] getWorkbenchSlots(Container container, ItemStack stack, IInventory invItem)
	{
		return new Slot[]{
				new IESlot.DrillHead(container, invItem, 0, 98, 22),
				new IESlot.Upgrades(container, invItem, 1, 78, 52, "DRILL", stack, true),
				new IESlot.Upgrades(container, invItem, 2, 98, 52, "DRILL", stack, true),
				new IESlot.Upgrades(container, invItem, 3, 118, 52, "DRILL", stack, true)
		};
	}
	@Override
	public void removeFromWorkbench(EntityPlayer player, ItemStack stack)
	{
		ItemStack[] contents = getContainedItems(stack);
		if(contents[0]!=null&&contents[1]!=null&&contents[2]!=null&&contents[3]!=null)
			player.triggerAchievement(IEAchievements.upgradeDrill);
	}
	@Override
	public void finishUpgradeRecalculation(ItemStack stack)
	{
		super.finishUpgradeRecalculation(stack);
		setEnchantment(stack, Enchantment.fortune.effectId, getUpgrades(stack).getBoolean("fortune")?3: 0);
	}

	/* Head */

	@Override
	public ItemStack getHead(ItemStack drill)
	{
		ItemStack head = getContainedItems(drill)[0];
		return head!=null&&head.getItem() instanceof IDrillHead?head: null;
	}
	@Override
	public void setHead(ItemStack drill, ItemStack head)
	{
		ItemStack[] contained = getContainedItems(drill);
		contained[0] = head;
		setContainedItems(drill, contained);
	}
	@Override
	public int getMaxHeadDamage(ItemStack stack)
	{
		ItemStack head = getHead(stack);
		return head!=null?((IDrillHead)head.getItem()).getMaximumHeadDamage(head): 0;
	}
	@Override
	public int getHeadDamage(ItemStack stack)
	{
		ItemStack head = getHead(stack);
		return head!=null?((IDrillHead)head.getItem()).getHeadDamage(head): 0;
	}
	@Override
	protected void damageHead(ItemStack head, int amount, EntityLivingBase living)
	{
		((IDrillHead)head.getItem()).damageHead(head, amount);
	}
	@Override
	protected double getAttackDamage(ItemStack stack, ItemStack head)
	{
		return ((IDrillHead)head.getItem()).getAttackDamage(head)+getUpgrades(stack).getInteger("damage");
	}

	/* Looks */

	@Override
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		addFuelInformation(stack, list);
		addHeadInformation(stack, list, "drill.noHead", "drill.headDamage");
	}

	/* Work */

	public static boolean isSingleBlockMode(ItemStack stack)
	{
		return ItemNBTHelper.getBoolean(stack, SINGLE_BLOCK);
	}
	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if(player.isSneaking()&&!world.isRemote)
		{
			boolean single = !isSingleBlockMode(stack);
			ItemNBTHelper.setBoolean(stack, SINGLE_BLOCK, single);
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"drill_mode."+(single?"single": "multi")));
		}
		return stack;
	}
	public boolean isEffective(Material material)
	{
		return MineableBlocks.isForDrill(material);
	}
	@Override
	public boolean isEffective(ItemStack stack, Block block, int meta)
	{
		return MineableBlocks.isForDrill(block, meta);
	}
	@Override
	public int getMiningLevel(ItemStack stack)
	{
		ItemStack head = getHead(stack);
		return head!=null&&canToolBeUsed(stack)?((IDrillHead)head.getItem()).getMiningLevel(head): -1;
	}
	@Override
	public boolean canHarvest(ItemStack stack, Block block, int meta, EntityPlayer player)
	{
		return super.canHarvest(stack, block, meta, player)&&(getUpgrades(stack).getBoolean("waterproof")||!player.isInsideOfMaterial(Material.water));
	}
	@Override
	public Set<String> getToolClasses(ItemStack stack)
	{
		return canToolBeUsed(stack)?ImmutableSet.of("pickaxe", "shovel"): ImmutableSet.of();
	}
	@Override
	public int getHarvestLevel(ItemStack stack, String toolClass)
	{
		return "pickaxe".equals(toolClass)||"shovel".equals(toolClass)?getMiningLevel(stack): -1;
	}
	@Override
	public boolean canHarvestBlock(Block block, ItemStack stack)
	{
		return isEffective(block.getMaterial())&&canToolBeUsed(stack);
	}
	@Override
	public float func_150893_a(ItemStack stack, Block block)
	{
		ItemStack head = getHead(stack);
		return head!=null&&canToolBeUsed(stack)?((IDrillHead)head.getItem()).getMiningSpeed(head)+getUpgrades(stack).getFloat("speed"): 1;
	}
	@Override
	public float getDigSpeed(ItemStack stack, Block block, int meta)
	{
		return func_150893_a(stack, block);
	}
	public boolean canBreakExtraBlock(World world, int x, int y, int z, EntityPlayer player, ItemStack drill, ItemStack head)
	{
		Block block = world.getBlock(x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		return block.canHarvestBlock(player, meta)&&isEffective(drill, block, meta)&&canToolBeUsed(drill)
				&&!((IDrillHead)head.getItem()).beforeBlockbreak(drill, head, player);
	}
	@Override
	public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase living)
	{
		if(!(living instanceof EntityPlayerMP))
			return false;
		EntityPlayerMP player = (EntityPlayerMP)living;
		//The block is still there, so what the player looks at can be found out before the head wears out
		MovingObjectPosition target = getMovingObjectPositionFromPlayer(world, player, false);
		ItemStack head = getHead(stack);
		List<ChunkCoordinates> extra = head==null||player.isSneaking()||isSingleBlockMode(stack)||target==null?null:
				((IDrillHead)head.getItem()).getExtraBlocksDug(head, world, player, target);
		onExtraBlockMined(stack, world, block, x, y, z, player);
		if(extra!=null&&canToolBeUsed(stack))
			for(ChunkCoordinates pos : extra)
				if(world.blockExists(pos.posX, pos.posY, pos.posZ)&&!world.isAirBlock(pos.posX, pos.posY, pos.posZ)
						&&world.getBlock(pos.posX, pos.posY, pos.posZ).getPlayerRelativeBlockHardness(player, world, pos.posX, pos.posY, pos.posZ)!=0
						&&canBreakExtraBlock(world, pos.posX, pos.posY, pos.posZ, player, stack, head))
					breakExtraBlock(stack, world, pos.posX, pos.posY, pos.posZ, player);
		return false;
	}
	@Override
	protected void onExtraBlockMined(ItemStack stack, World world, Block block, int x, int y, int z, EntityPlayer player)
	{
		ItemStack head = getHead(stack);
		if(head==null||player.capabilities.isCreativeMode||block.getBlockHardness(world, x, y, z)==0)
			return;
		((IDrillHead)head.getItem()).afterBlockbreak(stack, head, player);
		consumeDurability(stack, world, block, x, y, z, player);
	}

	/* Sounds */

	@Override
	public String getIdleSound(ItemStack stack)
	{
		return "immersiveengineering:drill_idle";
	}
	@Override
	public String getBusySound(ItemStack stack)
	{
		return "immersiveengineering:drill_busy";
	}
	@Override
	public String getFadingSound(ItemStack stack)
	{
		return "immersiveengineering:drill_fade";
	}
	@Override
	public String getAttackSound(ItemStack stack)
	{
		return "immersiveengineering:drill_attack";
	}
	@Override
	public String getHarvestSound(ItemStack stack)
	{
		return "immersiveengineering:drill_harvest";
	}
	@Override
	public boolean noisySameStack(ItemStack mainStack, ItemStack otherStack)
	{
		return otherStack!=null&&otherStack.getItem()==this;
	}
}
