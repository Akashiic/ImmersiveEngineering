package blusunrize.immersiveengineering.common.blocks.wooden;

import java.util.Arrays;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import blusunrize.immersiveengineering.api.tool.LogicCircuitHandler.ILogicCircuitHandler;
import blusunrize.immersiveengineering.api.tool.LogicCircuitHandler.LogicCircuitInstruction;
import blusunrize.immersiveengineering.api.tool.LogicCircuitHandler.LogicCircuitRegister;
import blusunrize.immersiveengineering.api.wires.redstone.IRedstoneBundle;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityInventoryDevice;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.gui.ContainerLogicUnit;
import blusunrize.immersiveengineering.common.items.ItemLogicCircuitBoard;
import blusunrize.immersiveengineering.common.util.DirtySides;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;

/** Applies the instructions of its circuits, in their order, to the signals of all bundled connectors on it */
public class TileEntityLogicUnit extends TileEntityInventoryDevice implements IRedstoneBundle, ILogicCircuitHandler
{
	public static final int SLOTS = 10;
	private static final int COLOURS = LogicCircuitRegister.COLOURS;
	private static final int[] NO_SLOTS = {};
	private static final String INSTRUCTIONS = "circuitInstructions";

	private final boolean[][] inputs = new boolean[6][COLOURS];
	private final boolean[] registers = new boolean[LogicCircuitRegister.values().length-COLOURS];
	private boolean[] outputs = new boolean[COLOURS];
	private final DirtySides dirty = new DirtySides();

	public TileEntityLogicUnit()
	{
		super(SLOTS);
		inventory.stackLimit(1).filter(0, SLOTS-1, stack -> stack.getItem() instanceof ItemLogicCircuitBoard);
	}
	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public String getLook(String canonId)
	{
		StringBuilder look = new StringBuilder(canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]+"]{base,tubes");
		for(int i=0; i<SLOTS; i++)
			if(inventory.stacks[i]!=null)
				look.append(",board_").append(i);
		return look.append('}').toString();
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		if(placer.isSneaking())
			setFacing(getFacing()^1);
		if(!ItemNBTHelper.hasKey(stack, INSTRUCTIONS))
			return;
		NBTTagList list = stack.getTagCompound().getTagList(INSTRUCTIONS, 10);
		for(int i=0; i<list.tagCount() && i<SLOTS; i++)
		{
			LogicCircuitInstruction instruction = LogicCircuitInstruction.deserialize(list.getCompoundTagAt(i));
			if(instruction!=null)
				inventory.stacks[i] = ItemLogicCircuitBoard.create(instruction);
		}
		onInventoryChanged();
	}
	/** The circuits stay in it */
	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		NBTTagList list = new NBTTagList();
		for(ItemStack board : inventory.stacks)
		{
			LogicCircuitInstruction instruction = ItemLogicCircuitBoard.getInstruction(board);
			if(instruction!=null)
				list.appendTag(instruction.serialize());
		}
		if(list.tagCount()==0)
			return null;
		ItemStack stack = new ItemStack(getBlockType());
		stack.setTagCompound(new NBTTagCompound());
		stack.getTagCompound().setTag(INSTRUCTIONS, list);
		return stack;
	}
	@Override
	public void onBroken()
	{
	}
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		return NO_SLOTS;
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return openGui(player);
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerLogicUnit(player, this);
	}
	@Override
	protected void onInventoryChanged()
	{
		updateOutputs();
		sendUpdate();
	}

	private void updateOutputs()
	{
		boolean[] before = outputs;
		outputs = new boolean[COLOURS];
		Arrays.fill(registers, false);
		for(ItemStack board : inventory.stacks)
		{
			LogicCircuitInstruction instruction = ItemLogicCircuitBoard.getInstruction(board);
			if(instruction!=null)
				instruction.apply(this);
		}
		if(!Arrays.equals(before, outputs))
			dirty.markAll();
	}
	@Override
	public boolean getLogicCircuitRegister(LogicCircuitRegister register)
	{
		if(!register.isColour())
			return registers[register.ordinal()-COLOURS];
		for(boolean[] side : inputs)
			if(side[register.ordinal()])
				return true;
		return false;
	}
	@Override
	public void setLogicCircuitRegister(LogicCircuitRegister register, boolean state)
	{
		if(register.isColour())
			outputs[register.ordinal()] = state;
		else
			registers[register.ordinal()-COLOURS] = state;
	}

	@Override
	public boolean canConnectBundle(int side)
	{
		return true;
	}
	@Override
	public void onBundleChange(byte[] signals, int side)
	{
		boolean changed = false;
		for(int i=0; i<COLOURS; i++)
		{
			changed |= inputs[side][i]!=signals[i]>0;
			inputs[side][i] = signals[i]>0;
		}
		if(changed)
			updateOutputs();
	}
	@Override
	public void updateBundleInput(byte[] signals, int side)
	{
		for(int i=0; i<COLOURS; i++)
			if(outputs[i])
				signals[i] = 15;
	}
	@Override
	public boolean pollBundleDirty(int side)
	{
		return dirty.poll(side);
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		updateOutputs();
	}
}
