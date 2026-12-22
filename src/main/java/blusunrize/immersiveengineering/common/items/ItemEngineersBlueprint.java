package blusunrize.immersiveengineering.common.items;

import java.util.List;
import java.util.Random;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;
import org.lwjgl.input.Keyboard;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;

public class ItemEngineersBlueprint extends ItemIEBase
{
	public ItemEngineersBlueprint()
	{
		super("blueprint", 1);
		setHasSubtypes(true);
	}

	@Override
	public String[] getSubNames()
	{
		return BlueprintCraftingRecipe.blueprintCategories.toArray(new String[BlueprintCraftingRecipe.blueprintCategories.size()]);
	}
	@Override
	public void registerIcons(IIconRegister ir)
	{
		this.icons[0] = ir.registerIcon("immersiveengineering:blueprint");
	}
	@Override
	public IIcon getIconFromDamage(int meta)
	{
		return icons[0];
	}

	public static BlueprintCraftingRecipe[] getRecipes(ItemStack blueprint)
	{
		List<String> categories = BlueprintCraftingRecipe.blueprintCategories;
		int category = blueprint.getItemDamage();
		return BlueprintCraftingRecipe.findRecipes(category<categories.size()?categories.get(category): "");
	}

	/** @return what the blueprint is for, or null for one without use */
	public static String getCategoryName(ItemStack blueprint)
	{
		List<String> categories = BlueprintCraftingRecipe.blueprintCategories;
		if(blueprint.getItemDamage()>=categories.size())
			return null;
		String category = categories.get(blueprint.getItemDamage()), key = Lib.DESC_INFO+"blueprint."+category;
		return StatCollector.canTranslate(key)?StatCollector.translateToLocal(key): category;
	}

	@Override
	public String getUnlocalizedName(ItemStack stack)
	{
		return this.getUnlocalizedName();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv)
	{
		String name = getCategoryName(stack);
		if(name==null)
			return;
		list.add(EnumChatFormatting.GRAY+name);
		BlueprintCraftingRecipe[] recipes = getRecipes(stack);
		if(recipes.length==0)
			return;
		boolean detailed = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
		list.add(EnumChatFormatting.GRAY+StatCollector.translateToLocal(Lib.DESC_INFO+"blueprint.creates"+(detailed?1: 0)));
		if(detailed)
			for(BlueprintCraftingRecipe recipe : recipes)
				list.add(" "+EnumChatFormatting.DARK_GRAY+recipe.output.getDisplayName());
	}

	@Override
	public WeightedRandomChestContent getChestGenBase(ChestGenHooks chest, Random random, WeightedRandomChestContent original)
	{
		original.theItemId.setTagCompound(null);
		if(random.nextFloat()<.125f)
		{
			original.theItemId.setStackDisplayName("Super Special BluPrintz");
			ItemNBTHelper.setLore(original.theItemId, "Congratulations!","You have found an easter egg!");
		}
		return original;
	}
}
