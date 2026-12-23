package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

/** Gives banners a design and stays. Sneaking players choose between the designs of an item. */
public class ItemBannerPattern extends ItemIEBase
{
	private static final BannerPattern[] PATTERNS = BannerPattern.values();

	public ItemBannerPattern()
	{
		super("bannerPattern", 1, getNames());
		for(BannerPattern pattern : PATTERNS)
			if(pattern.group!=pattern)
				setMetaHidden(pattern.ordinal());
	}
	private static String[] getNames()
	{
		String[] names = new String[PATTERNS.length];
		for(BannerPattern pattern : PATTERNS)
			names[pattern.ordinal()] = pattern.getName();
		return names;
	}
	private static BannerPattern getPattern(ItemStack stack)
	{
		int meta = stack.getItemDamage();
		return PATTERNS[meta < 0||meta >= PATTERNS.length?0: meta];
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if(player.isSneaking()&&getPattern(stack).getNextDesign()!=getPattern(stack))
		{
			stack.setItemDamage(getPattern(stack).getNextDesign().ordinal());
			if(!world.isRemote)
				MessageStatus.show(player, new ChatComponentText(getDescription(stack)));
		}
		return stack;
	}
	private static String getDescription(ItemStack stack)
	{
		BannerPattern pattern = getPattern(stack);
		String name = StatCollector.translateToLocal("item.immersiveengineering.bannerpattern_"+pattern.group.getName()+".desc");
		if(pattern.group==pattern)
			return name;
		//The names of patterns have a colour in front and the design in brackets
		String full = StatCollector.translateToLocal("block.minecraft.banner.immersiveengineering."+pattern.getName()+".white");
		int design = full.indexOf('(');
		return design < 0?full: name+" "+full.substring(design);
	}

	@Override
	public boolean hasContainerItem(ItemStack stack)
	{
		return true;
	}
	@Override
	public ItemStack getContainerItem(ItemStack stack)
	{
		ItemStack kept = stack.copy();
		kept.stackSize = 1;
		return kept;
	}
	@Override
	public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack)
	{
		return false;
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack)
	{
		return StatCollector.translateToLocal("item.immersiveengineering.bannerpattern_"+getPattern(stack).group.getName());
	}
	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv)
	{
		list.add(EnumChatFormatting.GRAY+getDescription(stack));
	}
	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister register)
	{
		for(BannerPattern pattern : PATTERNS)
			icons[pattern.ordinal()] = register.registerIcon("immersiveengineering:banner_pattern_"+pattern.group.getName());
	}
}
