package blusunrize.immersiveengineering.mixins.client;

import blusunrize.immersiveengineering.common.blocks.stone.MapSamples;
import net.minecraft.world.storage.MapData;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Maps in frames only show the marks of frames, but core samples and mineral veins are wanted there too */
@Mixin(targets = "net.minecraft.client.gui.MapItemRenderer$Instance")
public class MapItemRendererMixin
{
	@Redirect(method = "func_148237_a", at = @At(value = "FIELD", target = "Lnet/minecraft/world/storage/MapData$MapCoord;iconSize:B", opcode = Opcodes.GETFIELD, ordinal = 0))
	private byte ie$showInFrame(MapData.MapCoord mark)
	{
		return MapSamples.isMark(mark)?1: mark.iconSize;
	}
}
