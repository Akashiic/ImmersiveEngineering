package blusunrize.immersiveengineering.common.blocks.wooden;

import java.util.List;
import java.util.stream.IntStream;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityInventoryDevice;
import blusunrize.immersiveengineering.common.gui.ContainerCraftingTable;

/** Keeps what is in its grid, and has some space for other things */
public class TileEntityCraftingTable extends TileEntityInventoryDevice
{
	public static final int STORAGE = 18;
	public static final int GRID = 9;
	private static final int[] STORAGE_SLOTS = IntStream.range(0, STORAGE).toArray();

	public TileEntityCraftingTable()
	{
		super(STORAGE+GRID);
	}
	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		return STORAGE_SLOTS;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(box(0, .8125, 0, 1, 1, 1));
		boxes.add(box(.0625, 0, .0625, .9375, .8125, .9375));
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return openGui(player);
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerCraftingTable(player, this);
	}
	/** For the description that clients get */
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		if(descPacket)
			nbt.removeTag("inventory");
	}
}
