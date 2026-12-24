package blusunrize.immersiveengineering.mixins.client;

import blusunrize.immersiveengineering.client.ItemOverlays;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shows how long an item can't be used yet */
@Mixin(RenderItem.class)
public class RenderItemMixin
{
	@Inject(method = "renderItemOverlayIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
	private void ie$drawCooldown(FontRenderer font, TextureManager textures, ItemStack stack, int x, int y, String text, CallbackInfo info)
	{
		if(stack!=null)
			ItemOverlays.drawCooldown(stack, x, y);
	}
}
