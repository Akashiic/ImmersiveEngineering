package blusunrize.immersiveengineering.mixins;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The item a player holds up, which vanilla only hands out on the client */
@Mixin(EntityPlayer.class)
public interface EntityPlayerAccessor
{
	@Accessor("itemInUse")
	ItemStack getUsedItem();

	@Accessor("itemInUseCount")
	int getUseTicksLeft();
}
