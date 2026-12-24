package blusunrize.immersiveengineering.common.blocks.stone;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FurnaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;

/** Burns fuel in the way of {@link FurnaceHandler} */
public abstract class TileEntityStoneFurnace<R> extends TileEntityMachine implements FurnaceHandler.Environment<R>
{
	public final SlotInventory inventory = new SlotInventory(this, 4);
	public final FurnaceHandler<R> furnace = createFurnace();

	protected abstract FurnaceHandler<R> createFurnace();

	@Override
	protected void tickServer()
	{
		setActiveLook(furnace.tick());
	}
	@Override
	public SlotInventory getInventory()
	{
		return inventory;
	}
	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		inventory.addDrops(drops);
	}
	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("inventory", inventory.save());
		nbt.setTag("furnace", furnace.save());
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		inventory.load(nbt.getTagList("inventory", 10));
		furnace.load(nbt.getCompoundTag("furnace"));
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		nbt.setTag("furnace", furnace.save());
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		furnace.load(nbt.getCompoundTag("furnace"));
	}
}
