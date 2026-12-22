package blusunrize.immersiveengineering.api.tool.conveyor;

import java.util.function.Function;

import net.minecraft.tileentity.TileEntity;

/** A kind of conveyor. Register it with {@link ConveyorHandler#registerType} before the blocks are made. */
public class ConveyorType
{
	/** With a domain, such as "immersiveengineering:basic" */
	public final String id;
	/** Whether {@link IConveyorBelt#tickServer()} is needed */
	public final boolean ticking;
	public final boolean dyeable;
	public final boolean acceptsCovers;
	private final Function<TileEntity, IConveyorBelt> factory;

	public ConveyorType(String id, boolean ticking, boolean dyeable, boolean acceptsCovers, Function<TileEntity, IConveyorBelt> factory)
	{
		this.id = id;
		this.ticking = ticking;
		this.dyeable = dyeable;
		this.acceptsCovers = acceptsCovers;
		this.factory = factory;
	}
	public IConveyorBelt create(TileEntity tile)
	{
		return factory.apply(tile);
	}
	/** @return the name for a block, unique among all mods */
	public String getName()
	{
		return id.startsWith("immersiveengineering:")?id.substring(id.indexOf(':')+1): id.replace(':', '_');
	}
}
