package blusunrize.immersiveengineering.common.items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.crafting.PotionRecipes;
import blusunrize.immersiveengineering.common.fluids.FluidPotion;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;

/** A bucket of any potion. It can only be emptied at once. */
public class ItemPotionBucket extends ItemIEBase implements IFluidContainerItem
{
	private static final String KEY = "Potion";
	private IIcon content;

	public ItemPotionBucket()
	{
		super("potionBucket", 1);
	}
	public static ItemStack getStack(int potion)
	{
		if(potion==0)
			return new ItemStack(Items.water_bucket);
		ItemStack stack = new ItemStack(IEContent.itemPotionBucket);
		ItemNBTHelper.setInt(stack, KEY, FluidPotion.getDrinkable(potion));
		return stack;
	}
	public static int getPotion(ItemStack stack)
	{
		return ItemNBTHelper.getInt(stack, KEY);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void getSubItems(Item item, CreativeTabs tab, List list)
	{
		List<Integer> potions = new ArrayList<Integer>(PotionRecipes.getDrinkable());
		Collections.sort(potions, Comparator.comparing(FluidPotion::getName));
		for(int potion : potions)
			list.add(getStack(potion));
	}
	@Override
	public String getItemStackDisplayName(ItemStack stack)
	{
		return StatCollector.translateToLocalFormatted("item.immersiveengineering.potion_bucket", FluidPotion.getName(getPotion(stack)));
	}
	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		FluidPotion.addTooltip(getPotion(stack), list);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister ir)
	{
		icons[0] = ir.registerIcon("bucket_empty");
		content = ir.registerIcon("immersiveengineering:potion_bucket_fluid");
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean requiresMultipleRenderPasses()
	{
		return true;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamageForRenderPass(int damage, int pass)
	{
		return pass==0?icons[0]: content;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public int getColorFromItemStack(ItemStack stack, int pass)
	{
		return pass==0?0xffffff: PotionHelper.calcPotionLiquidColor(FluidPotion.getEffects(getPotion(stack)));
	}

	@Override
	public FluidStack getFluid(ItemStack stack)
	{
		return stack.getItem()!=this?null: FluidPotion.getStack(getPotion(stack), FluidContainerRegistry.BUCKET_VOLUME);
	}
	@Override
	public int getCapacity(ItemStack stack)
	{
		return FluidContainerRegistry.BUCKET_VOLUME;
	}
	@Override
	public int fill(ItemStack stack, FluidStack resource, boolean doFill)
	{
		return 0;
	}
	@Override
	public FluidStack drain(ItemStack stack, int amount, boolean doDrain)
	{
		if(stack.getItem()!=this||stack.stackSize>1||amount<FluidContainerRegistry.BUCKET_VOLUME)
			return null;
		FluidStack fluid = getFluid(stack);
		if(doDrain)
		{
			stack.setTagCompound(null);
			stack.func_150996_a(Items.bucket);
		}
		return fluid;
	}
}
