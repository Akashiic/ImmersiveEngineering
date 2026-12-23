package blusunrize.immersiveengineering.mixins.client;

import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import blusunrize.immersiveengineering.client.TooltipPicture;

/** Tooltips of items can have a picture */
@Mixin(GuiScreen.class)
public class GuiScreenMixin
{
	@Unique
	private TooltipPicture ie$picture;

	@Inject(method = "renderToolTip", at = @At("HEAD"))
	private void ie$findPicture(ItemStack stack, int x, int y, CallbackInfo info)
	{
		ie$picture = TooltipPicture.of(stack);
	}
	@ModifyArg(method = "renderToolTip", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;drawHoveringText(Ljava/util/List;IILnet/minecraft/client/gui/FontRenderer;)V", remap = false), index = 0)
	private List<String> ie$makeSpace(List<String> lines)
	{
		if(ie$picture!=null)
			ie$picture.addSpace(lines);
		return lines;
	}
	@ModifyArg(method = "drawHoveringText", remap = false, at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I"), index = 0)
	private String ie$drawPicture(String line, int x, int y, int colour)
	{
		if(ie$picture==null||!TooltipPicture.isSpace(line))
			return line;
		ie$picture.draw(x, y);
		return "";
	}
}
