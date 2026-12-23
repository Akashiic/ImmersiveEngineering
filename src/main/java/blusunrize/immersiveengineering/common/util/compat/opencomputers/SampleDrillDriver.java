package blusunrize.immersiveengineering.common.util.compat.opencomputers;

import java.util.function.Function;

import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.ManagedEnvironment;
import li.cil.oc.api.prefab.DriverTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySampleDrill;
import blusunrize.immersiveengineering.common.blocks.stone.CoreSample;

public class SampleDrillDriver extends DriverTileEntity
{

	@Override
	public ManagedEnvironment createEnvironment(World w, int x, int y, int z)
	{
		TileEntity te = w.getTileEntity(x, y, z);
		if (te instanceof TileEntitySampleDrill)
		{
			TileEntitySampleDrill drill = (TileEntitySampleDrill)te;
			if (drill.dummy==0)
				return new SampleDrillEnvironment(w, drill.xCoord, drill.yCoord, drill.zCoord);
		}
		return null;
	}

	@Override
	public Class<?> getTileEntityClass()
	{
		return TileEntitySampleDrill.class;
	}


	public class SampleDrillEnvironment extends ManagedEnvironmentIE<TileEntitySampleDrill>
	{

		public SampleDrillEnvironment(World w, int x, int y, int z)
		{
			super(w, x, y, z, TileEntitySampleDrill.class);
		}

		@Override
		public String preferredName()
		{
			return "ie_sample_drill";
		}

		@Override
		public int priority()
		{
			return 1000;
		}
		@Callback
		public Object[] getSampleProgress(Context context, Arguments args)
		{
			return new Object[]{getTileEntity().getSampleProgress()};
		}
		@Callback
		public Object[] isSamplingFinished(Context context, Arguments args)
		{
			return new Object[]{getTileEntity().isSamplingFinished()};
		}
		@Callback
		public Object[] getVeinNames(Context context, Arguments args)
		{
			return list(vein -> vein.mineral);
		}
		@Callback
		public Object[] getVeinIntegrities(Context context, Arguments args)
		{
			return list(vein -> ExcavatorHandler.mineralVeinYield-vein.depletion);
		}
		@Callback
		public Object[] getVeinWeights(Context context, Arguments args)
		{
			return list(vein -> vein.share);
		}
		@Callback
		public Object[] getVeinSaturations(Context context, Arguments args)
		{
			return list(vein -> vein.saturation);
		}
		private Object[] list(Function<CoreSample.Vein, Object> property)
		{
			CoreSample sample = getTileEntity().getSample();
			return new Object[]{sample==null?null: sample.veins.stream().map(property).toArray()};
		}
		@Callback
		public Object[] reset(Context context, Arguments args)
		{
			getTileEntity().reset();
			return new Object[0];
		}
		@Callback
		public Object[] getEnergyStored(Context context, Arguments args)
		{
			return new Object[]{getTileEntity().energyStorage.getEnergyStored()};
		}
		@Callback
		public Object[] getMaxEnergyStored(Context context, Arguments args)
		{
			return new Object[]{getTileEntity().energyStorage.getMaxEnergyStored()};
		}

	}
}
