package blusunrize.immersiveengineering.mixins;

import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import blusunrize.immersiveengineering.common.blocks.wooden.BlockWatermill;

/** Water doesn't run off the sides of a water wheel */
@Mixin(BlockDynamicLiquid.class)
public abstract class BlockDynamicLiquidMixin
{
	@Shadow(remap = false)
	private boolean func_149807_p(World world, int x, int y, int z)
	{
		return false;
	}

	@Redirect(method = "func_149808_o", remap = false, at = @At(value = "INVOKE", ordinal = 0, remap = false, target = "Lnet/minecraft/block/BlockDynamicLiquid;func_149807_p(Lnet/minecraft/world/World;III)Z"))
	private boolean ie$isBlocked(BlockDynamicLiquid liquid, World world, int toX, int toY, int toZ, World sameWorld, int x, int y, int z)
	{
		return BlockWatermill.keepsWater(world, x, y, z, toX!=x)||func_149807_p(world, toX, toY, toZ);
	}
	@Inject(method = "func_149808_o", remap = false, at = @At("RETURN"))
	private void ie$keepOnWheel(World world, int x, int y, int z, CallbackInfoReturnable<boolean[]> result)
	{
		BlockWatermill.keepWater(world, x, y, z, result.getReturnValue());
	}
}
