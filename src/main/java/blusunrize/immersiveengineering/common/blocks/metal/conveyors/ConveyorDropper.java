package blusunrize.immersiveengineering.common.blocks.metal.conveyors;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorHandler;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorType;
import blusunrize.immersiveengineering.api.tool.conveyor.IConveyorTile;
import blusunrize.immersiveengineering.common.util.inventory.Inventories;

/** Has a hatch that items fall through, unless there is a redstone signal */
public class ConveyorDropper extends ConveyorBase
{
	public static final ConveyorType TYPE = new ConveyorType("immersiveengineering:dropper", false, true, true, ConveyorDropper::new);

	public ConveyorDropper(TileEntity tile)
	{
		super(tile);
	}
	@Override
	public ConveyorType getType()
	{
		return TYPE;
	}
	@Override
	public void handleInsertion(EntityItem entity, double distX, double distZ)
	{
		TileEntity tile = getTile();
		World world = tile.getWorldObj();
		boolean overHatch = Math.abs(getFacing().offsetZ!=0?tile.zCoord+.5-entity.posZ: tile.xCoord+.5-entity.posX)<.2;
		if(!isPowered() && overHatch)
		{
			boolean onConveyor = world.getTileEntity(tile.xCoord, tile.yCoord-1, tile.zCoord) instanceof IConveyorTile;
			if(!onConveyor)
				ConveyorUtils.insert(world, tile.xCoord, tile.yCoord-1, tile.zCoord, ForgeDirection.UP, entity);
			if(entity.isEntityAlive() && (onConveyor || isOpenBelow(world, tile.xCoord, tile.yCoord-1, tile.zCoord)))
			{
				entity.motionX = entity.motionZ = 0;
				ConveyorUtils.move(entity, tile.xCoord+.5, tile.yCoord-.5, tile.zCoord+.5);
				if(!onConveyor)
					ConveyorHandler.revertMagnetSuppression(entity, tile);
				return;
			}
		}
		super.handleInsertion(entity, distX, distZ);
	}
	private static boolean isOpenBelow(World world, int x, int y, int z)
	{
		return Inventories.at(world, x, y, z)==null && ConveyorUtils.getCollision(world, x, y, z, AxisAlignedBB.getBoundingBox(.25, .75, .25, .75, 1, .75)).isEmpty();
	}
}
