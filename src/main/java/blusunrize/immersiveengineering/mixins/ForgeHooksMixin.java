package blusunrize.immersiveengineering.mixins;

import blusunrize.immersiveengineering.common.items.ItemDieselTool;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** What can be harvested depends on more than the class of a tool: the blade of a buzzsaw, or whether a drill is under water */
@Mixin(value = ForgeHooks.class, remap = false)
public class ForgeHooksMixin
{
	@Inject(method = "canHarvestBlock", at = @At("HEAD"), cancellable = true)
	private static void ie$askTool(Block block, EntityPlayer player, int meta, CallbackInfoReturnable<Boolean> result)
	{
		ItemStack held = player.inventory==null?null: player.inventory.getCurrentItem();
		if(held!=null&&held.getItem() instanceof ItemDieselTool&&!block.getMaterial().isToolNotRequired())
			result.setReturnValue(((ItemDieselTool)held.getItem()).canHarvest(held, block, meta, player));
	}
}
