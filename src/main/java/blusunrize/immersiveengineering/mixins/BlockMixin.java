package blusunrize.immersiveengineering.mixins;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.compat.EtFuturumWorkstations;

/** Gives the stonecutter of Et Futurum a use */
@Mixin(Block.class)
public class BlockMixin
{
	@Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
	private void ie$openStonecutter(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> result)
	{
		if(!EtFuturumWorkstations.isStonecutter((Block)(Object)this))
			return;
		if(!world.isRemote)
			player.openGui(ImmersiveEngineering.instance, Lib.GUIID_Stonecutter, world, x, y, z);
		result.setReturnValue(true);
	}
}
