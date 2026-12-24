package blusunrize.immersiveengineering.common.blocks.metal.conveyors;

import net.minecraft.tileentity.TileEntity;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorType;

public class ConveyorBasic extends ConveyorBase
{
	public static final ConveyorType TYPE = new ConveyorType("immersiveengineering:basic", false, true, true, ConveyorBasic::new);

	public ConveyorBasic(TileEntity tile)
	{
		super(tile);
	}
	@Override
	public ConveyorType getType()
	{
		return TYPE;
	}
}
