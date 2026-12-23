package blusunrize.immersiveengineering.mixins;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import blusunrize.immersiveengineering.common.items.ItemToolbox;

/** A right click with an item puts it into a toolbox */
@Mixin(Container.class)
public class ContainerMixin
{
	@Shadow
	public List<Slot> inventorySlots;

	@Inject(method = "slotClick", at = @At("HEAD"), cancellable = true)
	private void ie$fillToolbox(int slotId, int button, int mode, EntityPlayer player, CallbackInfoReturnable<ItemStack> result)
	{
		ItemStack carried = player.inventory.getItemStack();
		if(mode!=0||button!=1||carried==null||slotId < 0||slotId >= inventorySlots.size())
			return;
		Slot slot = inventorySlots.get(slotId);
		ItemStack toolbox = slot.getStack();
		if(toolbox==null||!(toolbox.getItem() instanceof ItemToolbox)||!slot.canTakeStack(player)||!slot.isItemValid(toolbox))
			return;
		if(((ItemToolbox)toolbox.getItem()).insert(toolbox, carried, player))
		{
			slot.onSlotChanged();
			if(carried.stackSize <= 0)
				player.inventory.setItemStack(null);
		}
		result.setReturnValue(null);
	}
}
