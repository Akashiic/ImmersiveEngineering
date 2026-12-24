package blusunrize.immersiveengineering.common.blocks.wooden;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.tool.LogicCircuitHandler.LogicCircuitInstruction;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityInventoryDevice;
import blusunrize.immersiveengineering.common.gui.ContainerCircuitTable;

/** Writes instructions on logic circuits. Its energy comes in at the back of the second part. */
public class TileEntityCircuitTable extends TileEntityInventoryDevice implements IEnergyReceiver
{
	public static final String[] SLOT_TYPES = {"backplane", "logic", "solder"};
	/** For a circuit that gets another instruction */
	public static final int EDIT_SLOT = SLOT_TYPES.length;
	public static final int ASSEMBLY_ENERGY = 5000;
	private static final int[] NO_SLOTS = {};

	public final EnergyStorage energy = new EnergyStorage(32000);

	public TileEntityCircuitTable()
	{
		super(EDIT_SLOT+1);
	}
	@Override
	public boolean canUpdate()
	{
		return false;
	}
	public static int getIngredientAmount(LogicCircuitInstruction instruction, int slot)
	{
		int complexity = instruction.getOperator().getComplexity();
		switch(slot)
		{
			case 0:
				return 1;
			case 1:
				return complexity;
			default:
				return (complexity+instruction.getInputs().length+2)/2;
		}
	}
	/** Pipes can not reach anything */
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		return NO_SLOTS;
	}
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return false;
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return openGui(player);
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerCircuitTable(player, this);
	}
	/** What is written belongs to the player, not to the table */
	@Override
	public void receiveMessageFromClient(EntityPlayer player, NBTTagCompound message)
	{
		if(player!=null && player.openContainer instanceof ContainerCircuitTable && ((ContainerCircuitTable)player.openContainer).machine==this)
			((ContainerCircuitTable)player.openContainer).setInstruction(LogicCircuitInstruction.deserialize(message), message.getString("itemName"));
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		nbt.setInteger("energy", energy.getEnergyStored());
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		energy.setEnergyStored(nbt.getInteger("energy"));
	}

	private EnergyStorage getEnergy(ForgeDirection from)
	{
		if(dummy!=1 || from!=ForgeDirection.UNKNOWN && from.ordinal()!=getFacing())
			return null;
		TileEntityCircuitTable first = getPart(0);
		return first==null?null: first.energy;
	}
	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return dummy==1 && from.ordinal()==getFacing();
	}
	@Override
	public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		EnergyStorage storage = getEnergy(from);
		int received = storage==null?0: storage.receiveEnergy(amount, simulate);
		if(received>0 && !simulate)
			getPart(0).markDirty();
		return received;
	}
	@Override
	public int getEnergyStored(ForgeDirection from)
	{
		EnergyStorage storage = getEnergy(from);
		return storage==null?0: storage.getEnergyStored();
	}
	@Override
	public int getMaxEnergyStored(ForgeDirection from)
	{
		EnergyStorage storage = getEnergy(from);
		return storage==null?0: storage.getMaxEnergyStored();
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		energy.readFromNBT(nbt);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		energy.writeToNBT(nbt);
		if(descPacket)
			nbt.removeTag("inventory");
	}
}
