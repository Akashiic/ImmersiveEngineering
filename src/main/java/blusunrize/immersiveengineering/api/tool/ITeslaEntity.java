package blusunrize.immersiveengineering.api.tool;

import net.minecraft.tileentity.TileEntity;

/** An entity that does something when a tesla coil runs near it */
public interface ITeslaEntity
{
	void onHit(TileEntity teslaCoil, boolean lowPower);
}
