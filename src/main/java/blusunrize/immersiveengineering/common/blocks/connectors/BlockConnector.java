package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.function.Supplier;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.common.blocks.devices.BlockDevice;
import blusunrize.immersiveengineering.common.blocks.devices.Placement;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;

/** The devices at which wires end */
public class BlockConnector extends BlockDevice
{
	public BlockConnector(String name, String canonId, Supplier<? extends TileEntityWired> tile, Placement placement)
	{
		this(name, canonId, Material.iron, soundTypeMetal, 3, 15, tile, placement);
	}
	protected BlockConnector(String name, String canonId, Material material, SoundType sound, float hardness, float resistance, Supplier<? extends TileEntityWired> tile, Placement placement)
	{
		super(name, canonId, material, sound, hardness, resistance, tile, placement);
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player)
	{
		TileEntityDevice tile = getTile(world, x, y, z);
		if(tile instanceof TileEntityWired && player.isSneaking())
		{
			ItemStack coil = getCoil((TileEntityWired)tile, target, x, y, z);
			if(coil!=null)
				return coil;
		}
		return super.getPickBlock(target, world, x, y, z, player);
	}
	/** The coil of a wire at the point that is looked at */
	private static ItemStack getCoil(TileEntityWired tile, MovingObjectPosition target, int x, int y, int z)
	{
		TargetingInfo info = new TargetingInfo(target.sideHit, (float)(target.hitVec.xCoord-x), (float)(target.hitVec.yCoord-y), (float)(target.hitVec.zCoord-z));
		TileEntityWired master = tile.getPart(tile.getConnectionMaster(null, info).posY-y+tile.dummy);
		ConnectionPoint point = master==null?null: master.getTargetedPoint(info, new ChunkCoordinates(0, y-master.yCoord, 0));
		if(point!=null)
			for(Connection connection : master.getNet().getLocalNet(point).getConnections(point))
				if(!connection.isInternal())
				{
					ItemStack coil = connection.type.getWireCoil(connection);
					if(coil!=null)
						coil.stackSize = 1;
					return coil;
				}
		return null;
	}
}
