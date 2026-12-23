package blusunrize.immersiveengineering.common.util.compat.computercraft;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import dan200.computercraft.api.lua.ILuaContext;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySampleDrill;
import blusunrize.immersiveengineering.common.blocks.stone.CoreSample;

public class PeripheralCoreDrill extends IEPeripheral
{
	public static final String[] cmds = {"getSampleProgress", "isSamplingFinished", "getVeinNames", "getVeinIntegrities", "getVeinWeights", "getVeinSaturations", "getEnergyStored", "getMaxEnergyStored", "reset"};
	public PeripheralCoreDrill(World w, int _x, int _y, int _z)
	{
		super(w, _x, _y, _z);
	}

	@Override
	public String getType()
	{
		return "IE:sampleDrill";
	}

	@Override
	public String[] getMethodNames()
	{
		return cmds;
	}

	@Override
	public Object[] callMethod(IComputerAccess computer, ILuaContext context, int method, Object[] arguments)
			throws LuaException, InterruptedException
	{
		TileEntitySampleDrill te = (TileEntitySampleDrill) getTileEntity(TileEntitySampleDrill.class);
		if (te==null)
			throw new LuaException("The sample drill was removed");
		switch (method)
		{
		case 0://sample progress
			return new Object[]{te.getSampleProgress()};
		case 1://is finished
			return new Object[]{te.isSamplingFinished()};
		case 2:
			return new Object[]{list(te, vein -> vein.mineral)};
		case 3:
			return new Object[]{list(te, vein -> ExcavatorHandler.mineralVeinYield-vein.depletion)};
		case 4:
			return new Object[]{list(te, vein -> vein.share)};
		case 5:
			return new Object[]{list(te, vein -> vein.saturation)};
		case 6:
			return new Object[]{te.energyStorage.getEnergyStored()};
		case 7:
			return new Object[]{te.energyStorage.getMaxEnergyStored()};
		case 8:
			te.reset();
			return null;
		}
		return null;
	}

	@Override
	public void attach(IComputerAccess computer)
	{}

	@Override
	public void detach(IComputerAccess computer)
	{}

	/** @return a table from 1 on, or null before the sample is taken */
	private static Map<Integer, Object> list(TileEntitySampleDrill drill, Function<CoreSample.Vein, Object> property)
	{
		CoreSample sample = drill.getSample();
		if(sample==null)
			return null;
		Map<Integer, Object> list = new HashMap<Integer, Object>();
		for(CoreSample.Vein vein : sample.veins)
			list.put(list.size()+1, property.apply(vein));
		return list;
	}
}
