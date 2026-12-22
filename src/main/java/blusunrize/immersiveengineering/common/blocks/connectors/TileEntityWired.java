package blusunrize.immersiveengineering.common.blocks.connectors;

import net.minecraft.entity.player.EntityPlayer;
import blusunrize.immersiveengineering.common.blocks.TileEntityImmersiveConnectable;

/** What belongs to a {@link BlockConnector} */
public abstract class TileEntityWired extends TileEntityImmersiveConnectable
{
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return false;
	}
}
