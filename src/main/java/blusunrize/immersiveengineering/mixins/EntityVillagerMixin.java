package blusunrize.immersiveengineering.mixins;

import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.villagers.IEProfession;
import blusunrize.immersiveengineering.common.villagers.VillagerCareer;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Engineers have levels with their own offers instead of the random ones of this version */
@Mixin(EntityVillager.class)
public abstract class EntityVillagerMixin implements VillagerCareer.Holder
{
	@Shadow
	private MerchantRecipeList buyingList;
	@Shadow
	private EntityPlayer buyingPlayer;
	@Shadow
	private int wealth;
	@Unique
	private VillagerCareer ie$career;

	@Override
	public VillagerCareer ie$getCareer()
	{
		if(ie$career==null)
			ie$career = new VillagerCareer((EntityVillager)(Object)this);
		return ie$career;
	}
	@Override
	public void ie$setOffers(MerchantRecipeList offers)
	{
		buyingList = offers;
	}
	@Override
	public boolean ie$hasOffers()
	{
		return buyingList!=null;
	}
	@Unique
	private boolean ie$isEngineer()
	{
		return IEProfession.get((EntityVillager)(Object)this)!=null;
	}

	@Inject(method = "addDefaultEquipmentAndRecipies", at = @At("HEAD"), cancellable = true)
	private void ie$makeOffers(int amount, CallbackInfo info)
	{
		if(ie$isEngineer())
		{
			ie$getCareer().initOffers();
			info.cancel();
		}
	}
	@Inject(method = "useRecipe", at = @At("HEAD"), cancellable = true)
	private void ie$trade(MerchantRecipe recipe, CallbackInfo info)
	{
		if(!ie$isEngineer())
			return;
		EntityVillager villager = (EntityVillager)(Object)this;
		recipe.incrementToolUses();
		villager.livingSoundTime = -villager.getTalkInterval();
		villager.playSound("mob.villager.yes", 1, 1);
		if(recipe.getItemToBuy().getItem()==Items.emerald)
			wealth += recipe.getItemToBuy().stackSize;
		if(!villager.worldObj.isRemote)
		{
			ie$getCareer().onTrade(recipe, buyingList, buyingPlayer);
			if(buyingPlayer!=null)
				IEAchievements.onTraded(buyingPlayer, recipe.getItemToSell());
		}
		info.cancel();
	}
	@Inject(method = "updateAITick", at = @At("HEAD"))
	private void ie$update(CallbackInfo info)
	{
		ie$getCareer().update();
	}
	@Redirect(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityVillager;getCustomNameTag()Ljava/lang/String;"))
	private String ie$getTitle(EntityVillager villager)
	{
		return ie$isEngineer()&&!villager.hasCustomNameTag()?ie$getCareer().getTitle(): villager.getCustomNameTag();
	}

	@Inject(method = "writeEntityToNBT", at = @At("RETURN"))
	private void ie$write(NBTTagCompound nbt, CallbackInfo info)
	{
		ie$getCareer().write(nbt);
	}
	@Inject(method = "readEntityFromNBT", at = @At("RETURN"))
	private void ie$read(NBTTagCompound nbt, CallbackInfo info)
	{
		ie$getCareer().read(nbt);
	}
}
