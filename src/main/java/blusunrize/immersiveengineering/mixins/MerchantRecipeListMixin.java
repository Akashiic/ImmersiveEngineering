package blusunrize.immersiveengineering.mixins;

import java.util.ArrayList;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The game only compares the kind of item, but many of ours differ by their metadata */
@Mixin(MerchantRecipeList.class)
public abstract class MerchantRecipeListMixin extends ArrayList<MerchantRecipe>
{
	@Inject(method = "canRecipeBeUsed", at = @At("RETURN"), cancellable = true)
	private void ie$compareExactly(ItemStack first, ItemStack second, int index, CallbackInfoReturnable<MerchantRecipe> info)
	{
		MerchantRecipe found = info.getReturnValue();
		if(found==null||ie$matches(found, first, second))
			return;
		MerchantRecipe better = null;
		if(index <= 0||index >= size())
			for(MerchantRecipe recipe : this)
				if(better==null&&ie$pays(recipe.getItemToBuy(), first)&&(recipe.hasSecondItemToBuy()?ie$pays(recipe.getSecondItemToBuy(), second): second==null)
						&&ie$matches(recipe, first, second))
					better = recipe;
		info.setReturnValue(better);
	}
	@Unique
	private static boolean ie$pays(ItemStack cost, ItemStack stack)
	{
		return stack!=null&&stack.getItem()==cost.getItem()&&stack.stackSize >= cost.stackSize;
	}
	@Unique
	private static boolean ie$matches(MerchantRecipe recipe, ItemStack first, ItemStack second)
	{
		return ie$isSame(recipe.getItemToBuy(), first)&&(!recipe.hasSecondItemToBuy()||ie$isSame(recipe.getSecondItemToBuy(), second));
	}
	@Unique
	private static boolean ie$isSame(ItemStack cost, ItemStack stack)
	{
		if(!cost.getHasSubtypes())
			return true;
		String name = Item.itemRegistry.getNameForObject(cost.getItem());
		// other mods and the game itself expect that the metadata of an offer without any is ignored
		return cost.getItemDamage()==0&&(name==null||!name.startsWith("ImmersiveEngineering:"))||cost.getItemDamage()==stack.getItemDamage();
	}
}
