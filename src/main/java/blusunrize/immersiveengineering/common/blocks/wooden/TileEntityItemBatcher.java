package blusunrize.immersiveengineering.common.blocks.wooden;

import java.util.stream.IntStream;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.wires.redstone.IRedstoneBundle;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityInventoryDevice;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.gui.ContainerItemBatcher;
import blusunrize.immersiveengineering.common.util.DirtySides;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.inventory.Inventories;

/** Collects items from behind until it has as many as its filters show, and then hands them on */
public class TileEntityItemBatcher extends TileEntityInventoryDevice implements IRedstoneBundle
{
	public static final int SLOTS = 9;
	private static final int[] NO_SLOTS = {};
	private static final int[] ALL_SLOTS = IntStream.range(0, SLOTS).toArray();

	/** How many of what goes out at once; what waits for that is in the inventory */
	public final SlotInventory filters = new SlotInventory(this, this::getInventoryName, SLOTS);
	/** Whether everything has to be there before anything goes out */
	public boolean waitsForAll = true;
	public int[] colours = new int[SLOTS];
	private final DirtySides dirty = new DirtySides();

	public TileEntityItemBatcher()
	{
		super(SLOTS);
	}
	private static boolean isSame(ItemStack a, ItemStack b)
	{
		return a!=null && b!=null && a.getItem()==b.getItem() && (a.isItemStackDamageable() || a.getItemDamage()==b.getItemDamage());
	}
	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote || worldObj.getTotalWorldTime()%8!=0 || isPowered())
			return;
		ForgeDirection dir = getDirection();
		IInventory target = Inventories.at(worldObj, xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ);
		if(target==null)
			return;
		if(waitsForAll)
			for(int i=0; i<SLOTS; i++)
				if(filters.stacks[i]!=null && !isMatched(i))
					return;
		boolean sent = false;
		for(int i=0; i<SLOTS; i++)
			if(filters.stacks[i]!=null && isMatched(i))
			{
				int amount = filters.stacks[i].stackSize;
				ItemStack rest = Inventories.insert(target, Utils.copyStackWithAmount(inventory.stacks[i], amount), getFacing()^1, false);
				inventory.stacks[i].stackSize -= amount-(rest==null?0: rest.stackSize);
				if(inventory.stacks[i].stackSize<=0)
					inventory.stacks[i] = null;
				sent = true;
			}
		if(sent)
			markDirty();
	}
	private boolean isMatched(int slot)
	{
		return isSame(filters.stacks[slot], inventory.stacks[slot]) && inventory.stacks[slot].stackSize>=filters.stacks[slot].stackSize;
	}
	@Override
	protected void onInventoryChanged()
	{
		dirty.markAll();
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack)
	{
		return isSame(filters.stacks[slot], stack);
	}
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		return side==(getFacing()^1)?ALL_SLOTS: NO_SLOTS;
	}
	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side)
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
		return new ContainerItemBatcher(player, this);
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(message.hasKey("waitsForAll"))
			waitsForAll = message.getBoolean("waitsForAll");
		int slot = message.getInteger("slot");
		if(message.hasKey("colour") && slot>=0 && slot<SLOTS)
			colours[slot] = message.getInteger("colour")&15;
		markDirty();
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		nbt.setBoolean("waitsForAll", waitsForAll);
		nbt.setIntArray("colours", colours.clone());
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		waitsForAll = nbt.getBoolean("waitsForAll");
		int[] saved = nbt.getIntArray("colours");
		colours = saved.length==SLOTS?saved.clone(): new int[SLOTS];
	}

	@Override
	public boolean canConnectBundle(int side)
	{
		return true;
	}
	@Override
	public void onBundleChange(byte[] signals, int side)
	{
	}
	/** A colour is on when all filters with it are satisfied */
	@Override
	public void updateBundleInput(byte[] signals, int side)
	{
		int used = 0, missing = 0;
		for(int i=0; i<SLOTS; i++)
			if(filters.stacks[i]!=null)
			{
				used |= 1<<colours[i];
				if(!isMatched(i))
					missing |= 1<<colours[i];
			}
		for(int i=0; i<16; i++)
			if(((used&~missing)>>i&1)!=0)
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
		if(descPacket)
			return;
		filters.load(nbt.getTagList("filters", 10));
		readGui(nbt);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		if(descPacket)
		{
			nbt.removeTag("inventory");
			return;
		}
		nbt.setTag("filters", filters.save());
		writeGui(nbt);
	}
}
