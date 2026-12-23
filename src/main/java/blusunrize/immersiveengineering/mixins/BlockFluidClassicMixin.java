package blusunrize.immersiveengineering.mixins;

import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import blusunrize.immersiveengineering.common.blocks.wooden.BlockWatermill;

/** Like {@link BlockDynamicLiquidMixin}, for the fluids of mods */
@Mixin(value = BlockFluidClassic.class, remap = false)
public abstract class BlockFluidClassicMixin
{
	@Shadow
	protected abstract boolean canFlowInto(IBlockAccess world, int x, int y, int z);

	@Redirect(method = "getOptimalFlowDirections", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraftforge/fluids/BlockFluidClassic;canFlowInto(Lnet/minecraft/world/IBlockAccess;III)Z"))
	private boolean ie$canFlowInto(BlockFluidClassic fluid, IBlockAccess world, int toX, int toY, int toZ, World sameWorld, int x, int y, int z)
	{
		return !BlockWatermill.keepsWater(world, x, y, z, toX!=x)&&canFlowInto(world, toX, toY, toZ);
	}
	@Inject(method = "getOptimalFlowDirections", at = @At("RETURN"))
	private void ie$keepOnWheel(World world, int x, int y, int z, CallbackInfoReturnable<boolean[]> result)
	{
		BlockWatermill.keepWater(world, x, y, z, result.getReturnValue());
	}
}
