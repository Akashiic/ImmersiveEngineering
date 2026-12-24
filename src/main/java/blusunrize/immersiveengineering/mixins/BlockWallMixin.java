package blusunrize.immersiveengineering.mixins;

import net.minecraft.block.BlockWall;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import blusunrize.immersiveengineering.common.blocks.shaped.BlockWindow;

/** Walls connect to windows */
@Mixin(BlockWall.class)
public class BlockWallMixin
{
	@Inject(method = "canConnectWallTo", at = @At("HEAD"), cancellable = true)
	private void ie$connectToWindow(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Boolean> result)
	{
		if(world.getBlock(x, y, z) instanceof BlockWindow)
			result.setReturnValue(true);
	}
}
