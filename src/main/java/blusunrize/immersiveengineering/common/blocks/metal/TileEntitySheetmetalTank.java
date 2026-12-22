package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FluidPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

public class TileEntitySheetmetalTank extends TileEntityMachine implements IBlockOverlayText
{
	private static final Cell OUTPUT = new Cell(1, 0, 1);
	private static final Cell INPUT = new Cell(1, 4, 1);
	private static final int LAYERS = 4;
	private static final Cell[] COMPARATORS = LayeredComparator.getCells(LAYERS);

	public final FluidTank tank = new FluidTank(512000);
	public final RedstoneControl redstone = new RedstoneControl(this, true, true, OUTPUT);
	private final FluidPort inputPort = new Port(false);
	private final FluidPort bothPort = new Port(true);

	private class Port extends FluidPort
	{
		private Port(boolean allowDrain)
		{
			super(true, allowDrain, tank);
		}
		@Override
		protected void changed()
		{
			markDirty();
			sync();
		}
	}

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.SHEETMETAL_TANK;
	}

	@Override
	protected void tickServer()
	{
		if(tank.getFluidAmount()<=0||!redstone.isEnabled())
			return;
		for(Face face : LayeredComparator.OUTPUTS)
		{
			TileEntity tile = getTile(OUTPUT.plus(face.step));
			if(!(tile instanceof IFluidHandler)||tank.getFluidAmount()<=0)
				continue;
			FluidStack out = tank.getFluid().copy();
			out.amount = Math.min(out.amount, 1000);
			int accepted = ((IFluidHandler)tile).fill(ForgeDirection.getOrientation(getOrientation().toWorld(face.opposite())), out, true);
			if(accepted>0)
			{
				tank.drain(accepted, true);
				markDirty();
				sync();
			}
		}
	}

	@Override
	protected FluidPort getFluidPort(Cell cell, Face side)
	{
		return cell.equals(OUTPUT)?bothPort: cell.equals(INPUT)?inputPort: null;
	}
	@Override
	protected RedstoneControl getRedstoneControl()
	{
		return redstone;
	}
	@Override
	protected Cell[] getComparatorCells()
	{
		return COMPARATORS;
	}
	@Override
	protected int getComparatorValue(Cell cell)
	{
		return LayeredComparator.getValue(cell, LAYERS, tank.getFluidAmount()/(double)tank.getCapacity());
	}

	@Override
	protected boolean onClick(EntityPlayer player, Cell cell, Face side, float hitX, float hitY, float hitZ)
	{
		if(!MachineFluids.isContainer(player.getCurrentEquippedItem()))
			return false;
		if(!worldObj.isRemote)
		{
			MachineFluids.interact(player, tank);
			markDirty();
			sync();
		}
		return true;
	}
	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		TileEntityMachine master = master();
		if(!(master instanceof TileEntitySheetmetalTank)||!Utils.isFluidRelatedItemStack(player.getCurrentEquippedItem()))
			return null;
		FluidStack fluid = ((TileEntitySheetmetalTank)master).tank.getFluid();
		return new String[]{fluid==null?StatCollector.translateToLocal(Lib.GUI+"empty"): fluid.getLocalizedName()+": "+fluid.amount+"mB"};
	}
	@Override
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		readSync(nbt);
		redstone.load(nbt);
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		tank.setFluid(FluidStack.loadFluidStackFromNBT(nbt.getCompoundTag("tank")));
	}
}
