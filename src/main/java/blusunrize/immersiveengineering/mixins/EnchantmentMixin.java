package blusunrize.immersiveengineering.mixins;

import blusunrize.immersiveengineering.common.items.IEnchantFilter;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Enchantments look at the class of an item. Tools of this mod decide for themselves */
@Mixin(Enchantment.class)
public class EnchantmentMixin
{
	@Inject(method = "canApply(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
	private void ie$askItem(ItemStack stack, CallbackInfoReturnable<Boolean> result)
	{
		if(stack!=null&&stack.getItem() instanceof IEnchantFilter)
			result.setReturnValue(((IEnchantFilter)stack.getItem()).canEnchant(stack, (Enchantment)(Object)this));
	}
	@Inject(method = "canApplyAtEnchantingTable(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true, remap = false)
	private void ie$askItemAtTable(ItemStack stack, CallbackInfoReturnable<Boolean> result)
	{
		ie$askItem(stack, result);
	}
}
