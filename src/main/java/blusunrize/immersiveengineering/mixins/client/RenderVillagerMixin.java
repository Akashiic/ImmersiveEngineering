package blusunrize.immersiveengineering.mixins.client;

import blusunrize.immersiveengineering.client.models.ModelVillagerClothes;
import blusunrize.immersiveengineering.common.villagers.IEProfession;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderVillager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.passive.EntityVillager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Draws the clothes of the engineers over the common villager */
@Mixin(RenderVillager.class)
public abstract class RenderVillagerMixin extends RenderLiving
{
	@Unique
	private ModelVillagerClothes ie$clothes;

	private RenderVillagerMixin(ModelBase model, float shadow)
	{
		super(model, shadow);
	}

	@Inject(method = "shouldRenderPass(Lnet/minecraft/entity/passive/EntityVillager;IF)I", at = @At("HEAD"), cancellable = true)
	private void ie$dress(EntityVillager villager, int pass, float partialTicks, CallbackInfoReturnable<Integer> info)
	{
		IEProfession profession = pass==0&&!villager.isChild()?IEProfession.get(villager): null;
		if(profession==null)
			return;
		if(ie$clothes==null)
			ie$clothes = new ModelVillagerClothes();
		bindTexture(profession.texture);
		setRenderPassModel(ie$clothes);
		info.setReturnValue(1);
	}
}
