package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.util.Utils;

public class TileEntitySilo extends TileEntityMachine
{
	public static final int CAPACITY = 41472;
	private static final Cell OUTPUT = new Cell(1, 0, 1);
	private static final Cell INPUT = new Cell(1, 6, 1);
	private static final int LAYERS = 6;
	private static final Cell[] COMPARATORS = LayeredComparator.getCells(LAYERS);

	/** One of what is stored, or null */
	public ItemStack identStack;
	public int storageAmount;
	public final RedstoneControl redstone = new RedstoneControl(this, true, true, OUTPUT);
	private final ItemPort port = new Port();

	/** The first slot takes everything, the second one gives it back */
	private class Port extends ItemPort
	{
		@Override
		public int size()
		{
			return 2;
		}
		@Override
		public ItemStack get(int slot)
		{
			return slot==0||identStack==null?null: Utils.copyStackWithAmount(identStack, storageAmount);
		}
		@Override
		public ItemStack insert(int slot, ItemStack stack, boolean simulate)
		{
			int accepted = stack==null?0: Math.min(CAPACITY-storageAmount, stack.stackSize);
			if(slot!=0||accepted<=0||identStack!=null&&!areSame(identStack, stack))
				return stack;
			if(!simulate)
				change(stack, storageAmount+accepted);
			return accepted==stack.stackSize?null: Utils.copyStackWithAmount(stack, stack.stackSize-accepted);
		}
		@Override
		public ItemStack extract(int slot, int amount, boolean simulate)
		{
			if(slot!=1||identStack==null||amount<=0)
				return null;
			ItemStack out = Utils.copyStackWithAmount(identStack, Math.min(Math.min(storageAmount, amount), identStack.getMaxStackSize()));
			if(!simulate)
				change(identStack, storageAmount-out.stackSize);
			return out;
		}
		@Override
		public void set(int slot, ItemStack stack)
		{
			//Some pipes don't ask how much fits, better too much than lost
			if(slot==0&&stack!=null&&(identStack==null||areSame(identStack, stack)))
				change(stack, storageAmount+stack.stackSize);
			else if(slot==1)
				change(stack==null?identStack: stack, stack==null?0: stack.stackSize);
		}
	}
	private void change(ItemStack stack, int amount)
	{
		identStack = amount<=0?null: Utils.copyStackWithAmount(stack, 1);
		storageAmount = Math.max(0, amount);
		markDirty();
		sync();
	}

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.SILO;
	}

	@Override
	protected void tickServer()
	{
		if(identStack==null||!isTurn(8)||!redstone.isEnabled())
			return;
		for(Face face : LayeredComparator.OUTPUTS)
			if(identStack!=null&&insertInto(identStack, OUTPUT.plus(face.step), face.opposite())==null)
				change(identStack, storageAmount-1);
	}

	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		return cell.equals(OUTPUT)||cell.equals(INPUT)?port: null;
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
		return LayeredComparator.getValue(cell, LAYERS, storageAmount/(double)CAPACITY);
	}
	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		if(identStack!=null)
			for(int left = storageAmount; left>0; left -= identStack.getMaxStackSize())
				drops.add(Utils.copyStackWithAmount(identStack, Math.min(left, identStack.getMaxStackSize())));
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		writeSync(nbt);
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
		if(identStack!=null)
			nbt.setTag("identStack", identStack.writeToNBT(new NBTTagCompound()));
		nbt.setInteger("count", storageAmount);
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		identStack = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("identStack"));
		storageAmount = identStack==null?0: nbt.getInteger("count");
	}
}
