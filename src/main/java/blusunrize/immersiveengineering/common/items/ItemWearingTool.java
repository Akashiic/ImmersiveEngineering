package blusunrize.immersiveengineering.common.items;

import java.util.List;
import java.util.Set;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.tool.ITool;
import blusunrize.immersiveengineering.common.util.Utils;
import com.google.common.collect.ImmutableSet;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.ForgeHooks;

/** The hammer and the wirecutter: they wear when crafting with them, take the enchantments that suit them and are repaired with iron */
public abstract class ItemWearingTool extends ItemIEBase implements ITool, IEnchantFilter
{
	private final Set<String> toolClass;

	public ItemWearingTool(String name, String toolClass, int durability)
	{
		super(name, 1);
		this.toolClass = ImmutableSet.of(toolClass);
		setMaxDamage(durability);
		setHasSubtypes(false);
		setFull3D();
	}

	@Override
	public boolean hasContainerItem(ItemStack stack)
	{
		return true;
	}
	@Override
	public ItemStack getContainerItem(ItemStack stack)
	{
		ItemStack left = Utils.copyStackWithAmount(stack, 1);
		int damage = stack.getItemDamage()+1;
		if(damage>stack.getMaxDamage())
			return null;
		left.setItemDamage(damage);
		return left;
	}
	@Override
	public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack)
	{
		return false;
	}

	@Override
	public Set<String> getToolClasses(ItemStack stack)
	{
		return toolClass;
	}
	@Override
	public int getHarvestLevel(ItemStack stack, String toolClass)
	{
		return this.toolClass.contains(toolClass)?2: -1;
	}
	@Override
	public float getDigSpeed(ItemStack stack, Block block, int meta)
	{
		return ForgeHooks.isToolEffective(stack, block, meta)?6: super.getDigSpeed(stack, block, meta);
	}

	@Override
	public boolean isItemTool(ItemStack stack)
	{
		return stack.stackSize==1;
	}
	@Override
	public int getItemEnchantability()
	{
		return 14;
	}
	@Override
	public boolean canEnchant(ItemStack stack, Enchantment enchantment)
	{
		// mending comes from Et Futurum
		return enchantment==Enchantment.efficiency||enchantment==Enchantment.unbreaking||enchantment.getName().endsWith("mending");
	}
	@Override
	@SuppressWarnings("unchecked")
	public boolean isBookEnchantable(ItemStack stack, ItemStack book)
	{
		for(Integer id : (Set<Integer>)EnchantmentHelper.getEnchantments(book).keySet())
			if(!canEnchant(stack, Enchantment.enchantmentsList[id]))
				return false;
		return true;
	}
	@Override
	public boolean getIsRepairable(ItemStack stack, ItemStack material)
	{
		return Utils.compareToOreName(material, "ingotIron");
	}

	@Override
	public boolean isTool(ItemStack item)
	{
		return true;
	}
}
