package blusunrize.immersiveengineering.common.util.compat.computercraft;

import blusunrize.immersiveengineering.common.EventHandler;
import blusunrize.immersiveengineering.common.util.compat.computers.ComputerDevice;
import dan200.computercraft.api.lua.ILuaContext;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.tileentity.TileEntity;

/** One of our blocks next to a computer. Programs run on their own thread, so all calls go to the server's. */
public class IEPeripheral implements IPeripheral
{
	private static final int MILLISECONDS_PER_TICK = 50;

	private final ComputerDevice<?> device;
	private final TileEntity tile;
	private final String[] methods;

	public IEPeripheral(ComputerDevice<?> device, TileEntity tile)
	{
		this.device = device;
		this.tile = tile;
		this.methods = device.getMethodNames();
	}

	@Override
	public String getType()
	{
		return device.name;
	}
	@Override
	public String[] getMethodNames()
	{
		return methods;
	}
	@Override
	public Object[] callMethod(IComputerAccess computer, ILuaContext context, int method, Object[] arguments) throws LuaException, InterruptedException
	{
		Object[] result = context.executeMainThreadTask(() -> {
			try
			{
				return new Object[]{device.call(tile, methods[method], arguments)};
			} catch(IllegalArgumentException | IllegalStateException x)
			{
				throw new LuaException(x.getMessage());
			}
		});
		String event = device.getEvent(methods[method]);
		if(event==null)
			return result;
		long time = ((Number)result[0]).longValue()*MILLISECONDS_PER_TICK;
		new Thread(() -> {
			try
			{
				Thread.sleep(time);
			} catch(InterruptedException x)
			{
				Thread.currentThread().interrupt();
			}
			computer.queueEvent(event, new Object[0]);
		}, "Immersive Engineering computer timer").start();
		context.pullEvent(event);
		return new Object[0];
	}

	@Override
	public void attach(IComputerAccess computer)
	{
		EventHandler.SERVER_TASKS.add(() -> device.setAttached(tile, true));
	}
	@Override
	public void detach(IComputerAccess computer)
	{
		EventHandler.SERVER_TASKS.add(() -> device.setAttached(tile, false));
	}
	@Override
	public boolean equals(IPeripheral other)
	{
		return other instanceof IEPeripheral&&((IEPeripheral)other).device==device&&((IEPeripheral)other).tile==tile;
	}
}
