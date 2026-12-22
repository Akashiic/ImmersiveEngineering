package blusunrize.immersiveengineering.common.blocks.stone;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBlastFurnacePreheater;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;

/** Can be fed and emptied by pipes and conveyors, and gets faster with preheaters */
public class TileEntityBlastFurnaceAdvanced extends TileEntityBlastFurnace
{
	private static final Cell[] HEATERS = {new Cell(-1, 0, 1), new Cell(3, 0, 1)};

	private final ItemPort input = ItemPort.Slots.input(inventory, 0, 2);
	private final ItemPort output = ItemPort.Slots.output(inventory, 2, 1);
	private final ItemPort slag = ItemPort.Slots.output(inventory, 3, 1);
	private final boolean[] heated = new boolean[2];

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.ADVANCED_BLAST_FURNACE;
	}
	@Override
	protected void tickServer()
	{
		super.tickServer();
		if((worldObj.getTotalWorldTime()+xCoord+zCoord)%8!=0)
			return;
		push(2, new Cell(1, 0, -1), Face.BACK);
		push(3, new Cell(1, 0, 3), Face.FRONT);
	}
	private void push(int slot, Cell target, Face sideOfTarget)
	{
		ItemStack stack = inventory.stacks[slot];
		if(stack==null)
			return;
		ItemStack rest = insertInto(stack, target, sideOfTarget);
		if(rest==null||rest.stackSize!=stack.stackSize)
			inventory.setInventorySlotContents(slot, rest);
	}
	@Override
	protected void tickClient()
	{
		if(!looksActive())
			return;
		Vec3 place = toWorld(1.5, 3.9, 1.5);
		ImmersiveEngineering.proxy.spawnChimneySmoke(worldObj, place.xCoord, place.yCoord, place.zCoord, (worldObj.rand.nextDouble()-.5)*.0125, .05, (worldObj.rand.nextDouble()-.5)*.0125);
	}

	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		if(cell.is(1, 3, 1)&&side==Face.UP)
			return input;
		if(cell.is(1, 0, 0)&&side==Face.FRONT)
			return output;
		return cell.is(1, 0, 2)&&side==Face.BACK?slag: null;
	}

	private TileEntityBlastFurnacePreheater getHeater(int index)
	{
		TileEntity tile = getTile(HEATERS[index]);
		return tile instanceof TileEntityBlastFurnacePreheater?(TileEntityBlastFurnacePreheater)tile: null;
	}
	@Override
	public int getProcessSpeed()
	{
		int speed = 1;
		for(int i=0; i<2; i++)
			if(getHeater(i)!=null)
				speed += getHeater(i).doSpeedup();
		return speed;
	}
	@Override
	public void turnOff()
	{
		for(int i=0; i<2; i++)
			if(getHeater(i)!=null)
				getHeater(i).turnOff();
	}
	@Override
	public boolean isHeated(int index)
	{
		return heated[index];
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		super.writeGui(nbt);
		for(int i=0; i<2; i++)
			nbt.setBoolean("heated"+i, getHeater(i)!=null&&getHeater(i).active);
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		super.readGui(nbt);
		for(int i=0; i<2; i++)
			heated[i] = nbt.getBoolean("heated"+i);
	}
}
