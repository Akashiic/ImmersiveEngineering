package blusunrize.immersiveengineering.common.items;

import java.util.List;
import java.util.Locale;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.IESaveData;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;

public class ItemShaderBag extends ItemIEBase
{
	public ItemShaderBag()
	{
		super("shaderBag", 64);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getColorFromItemStack(ItemStack stack, int pass)
	{
		return ClientUtils.getFormattingColour(getRarity(stack).rarityColor);
	}
	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void getSubItems(Item item, CreativeTabs tab, List list)
	{
		for(int i = ShaderRegistry.sortedRarityMap.size()-1; i >= 0; i--)
			list.add(ShaderRegistry.makeShaderBag(ShaderRegistry.sortedRarityMap.get(i)));
	}
	@Override
	public String getItemStackDisplayName(ItemStack stack)
	{
		String key = "item.immersiveengineering.shader_bag_"+getRarity(stack).name().toLowerCase(Locale.US);
		return StatCollector.canTranslate(key)?StatCollector.translateToLocal(key): getRarity(stack).rarityName+" "+super.getItemStackDisplayName(stack);
	}
	@Override
	public EnumRarity getRarity(ItemStack stack)
	{
		String name = ItemNBTHelper.getString(stack, "rarity");
		for(EnumRarity rarity : ShaderRegistry.rarityWeightMap.keySet())
			if(rarity.toString().equalsIgnoreCase(name))
				return rarity;
		return EnumRarity.common;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		EnumRarity rarity = getRarity(stack);
		if(world.isRemote||!ShaderRegistry.totalWeight.containsKey(rarity))
			return stack;
		ResourceLocation shader = ShaderRegistry.getRandomShader(player.getUniqueID(), player.getRNG(), rarity, true);
		if(shader==null)
			return stack;
		IESaveData.setDirty(0);
		List<EnumRarity> rarities = ShaderRegistry.sortedRarityMap;
		if(rarities.indexOf(ShaderRegistry.shaderRegistry.get(shader).getRarity()) <= rarities.indexOf(EnumRarity.epic)&&rarities.indexOf(rarity) >= rarities.indexOf(EnumRarity.common))
			player.triggerAchievement(IEAchievements.secret_luckOfTheDraw);
		ItemStack shaderItem = ShaderRegistry.makeShaderStack(shader);
		if(--stack.stackSize <= 0)
			return shaderItem;
		if(!player.inventory.addItemStackToInventory(shaderItem))
			player.func_146097_a(shaderItem, false, true);
		return stack;
	}
}
