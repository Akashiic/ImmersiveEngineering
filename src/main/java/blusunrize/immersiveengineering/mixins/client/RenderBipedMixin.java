package blusunrize.immersiveengineering.mixins.client;

import blusunrize.immersiveengineering.client.render.WornItemRenderer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLiving;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shows what monsters wear besides armour */
@Mixin(RenderBiped.class)
public class RenderBipedMixin
{
	@Shadow
	public ModelBiped modelBipedMain;

	@Inject(method = "renderEquippedItems(Lnet/minecraft/entity/EntityLiving;F)V", at = @At("TAIL"))
	private void ie$renderWorn(EntityLiving living, float partialTicks, CallbackInfo info)
	{
		WornItemRenderer.render(living, modelBipedMain, partialTicks);
	}
}
