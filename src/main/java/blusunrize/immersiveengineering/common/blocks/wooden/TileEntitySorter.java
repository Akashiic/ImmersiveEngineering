package blusunrize.immersiveengineering.common.blocks.wooden;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.gui.ContainerSorter;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.inventory.IItemRouter;
import blusunrize.immersiveengineering.common.util.inventory.Inventories;
import blusunrize.immersiveengineering.common.util.inventory.ItemFilter;

/**
 * Hands items on to the sides that have them in their filters, and gives them to those who ask for them.<br>
 * For hoppers and the like every side has two slots: one that is always empty, and one with the next thing that can be taken there.
 */
public class TileEntitySorter extends TileEntityDevice implements ISidedInventory, IItemRouter
{
	public static final int FILTERS = 8;
	/** The sorters that an item already went through, so that it doesn't go in circles */
	private static Set<ChunkCoordinates> routed = null;

	public final String[] tags = new String[6*FILTERS];
	public final SlotInventory filters = new SlotInventory(this, this::getInventoryName, 6*FILTERS)
	{
		@Override
		public void setInventorySlotContents(int slot, ItemStack stack)
		{
			if(!ItemFilter.isSameItem(getStackInSlot(slot), stack))
				tags[slot] = null;
			super.setInventorySlotContents(slot, stack);
		}
	}.stackLimit(1);
	public final ItemFilter[] sides = new ItemFilter[6];

	/** How much of the last tested stack found a place */
	private int accepted = 64;
	private long acceptedTime = -1;
	private ItemStack pulled = null;
	private int pulledFrom = 0;

	public TileEntitySorter()
	{
		for(int side=0; side<6; side++)
			sides[side] = new ItemFilter();
	}
	@Override
	public boolean canUpdate()
	{
		return false;
	}

	private boolean canRoute()
	{
		return worldObj!=null && !worldObj.isRemote && (routed==null || !routed.contains(new ChunkCoordinates(xCoord, yCoord, zCoord)));
	}
	/** @return whether this is where the item came in, so it has to end the routing */
	private boolean startRouting()
	{
		boolean first = routed==null;
		if(first)
			routed = new HashSet<ChunkCoordinates>();
		routed.add(new ChunkCoordinates(xCoord, yCoord, zCoord));
		return first;
	}
	private IInventory getInventory(int side)
	{
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		return Inventories.at(worldObj, xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ);
	}
	private boolean isUnfiltered(int side)
	{
		for(int i=side*FILTERS; i<(side+1)*FILTERS; i++)
			if(filters.stacks[i]!=null)
				return false;
		return true;
	}
	private boolean matches(ItemStack stack, int slot)
	{
		return filters.stacks[slot]!=null && sides[slot/FILTERS].test(stack, filters.stacks[slot], tags[slot]);
	}
	private boolean isInFilter(ItemStack stack, int side)
	{
		for(int i=side*FILTERS; i<(side+1)*FILTERS; i++)
			if(matches(stack, i))
				return true;
		return false;
	}
	@Override
	public ItemStack routeItem(int from, ItemStack stack, boolean simulate)
	{
		if(stack==null || !canRoute())
			return stack;
		boolean first = startRouting();
		try
		{
			List<Integer> filtered = new ArrayList<Integer>(), unfiltered = new ArrayList<Integer>();
			for(int side=0; side<6; side++)
				if(side!=from)
					if(isUnfiltered(side))
						unfiltered.add(side);
					else if(isInFilter(stack, side))
						filtered.add(side);
			List<Integer> targets = filtered.isEmpty()?unfiltered: filtered;
			while(!targets.isEmpty() && stack!=null)
			{
				int side = targets.remove(worldObj.rand.nextInt(targets.size()));
				IInventory inventory = getInventory(side);
				if(inventory!=null)
					stack = Inventories.insert(inventory, stack, side^1, simulate);
			}
			return stack;
		}
		finally
		{
			if(first)
				routed = null;
		}
	}
	@Override
	public ItemStack pullItem(int to, int amount, boolean simulate)
	{
		if(!canRoute())
			return null;
		boolean first = startRouting();
		try
		{
			for(int side=0; side<6; side++)
				if(side!=to)
				{
					IInventory inventory = getInventory(side);
					if(inventory==null)
						continue;
					ItemStack stack = Inventories.extract(inventory, side^1, combineFilters(side, to), amount, simulate);
					if(stack!=null)
					{
						if(!simulate)
							pulledFrom = side;
						return stack;
					}
				}
			return null;
		}
		finally
		{
			if(first)
				routed = null;
		}
	}
	/** What goes from one side to another has to be in the filters of both */
	private Predicate<ItemStack> combineFilters(int from, int to)
	{
		if(isUnfiltered(from))
			return isUnfiltered(to)?null: stack -> isInFilter(stack, to);
		if(isUnfiltered(to))
			return stack -> isInFilter(stack, from);
		return stack -> {
			for(int i=from*FILTERS; i<(from+1)*FILTERS; i++)
				if(matches(stack, i))
					for(int j=to*FILTERS; j<(to+1)*FILTERS; j++)
						if(filters.stacks[j]!=null && matches(filters.stacks[j], i) && matches(stack, j))
							return true;
			return false;
		};
	}

	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return openGui(player);
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerSorter(player, this);
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		int side = message.getInteger("side"), slot = message.getInteger("slot");
		if(message.hasKey("config") && side>=0 && side<6)
			sides[side].load(message.getByte("config"));
		if(message.hasKey("tag") && slot>=0 && slot<tags.length && filters.stacks[slot]!=null)
		{
			String tag = message.getString("tag");
			tags[slot] = ItemFilter.hasTag(filters.stacks[slot], tag)?tag: null;
		}
		markDirty();
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		byte[] saved = new byte[6];
		for(int side=0; side<6; side++)
			saved[side] = sides[side].save();
		nbt.setByteArray("sides", saved);
		NBTTagCompound selected = new NBTTagCompound();
		for(int i=0; i<tags.length; i++)
			if(tags[i]!=null)
				selected.setString(""+i, tags[i]);
		nbt.setTag("tags", selected);
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		byte[] saved = nbt.getByteArray("sides");
		for(int side=0; side<6; side++)
			sides[side].load(side<saved.length?saved[side]: 0);
		NBTTagCompound selected = nbt.getCompoundTag("tags");
		for(int i=0; i<tags.length; i++)
			tags[i] = selected.hasKey(""+i)?selected.getString(""+i): null;
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		if(!descPacket)
			readFilters(nbt);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		if(!descPacket)
			writeFilters(nbt);
	}
	private void readFilters(NBTTagCompound nbt)
	{
		filters.load(nbt.getTagList("filters", 10));
		readGui(nbt);
	}
	private void writeFilters(NBTTagCompound nbt)
	{
		nbt.setTag("filters", filters.save());
		writeGui(nbt);
	}
	/** The settings stay in the item */
	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		ItemStack stack = new ItemStack(getBlockType());
		boolean isUsed = false;
		for(int side=0; side<6; side++)
			isUsed |= !isUnfiltered(side) || sides[side].save()!=0;
		if(isUsed)
			writeFilters(ItemNBTHelper.getTag(stack));
		return stack;
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		if(stack.hasTagCompound())
			readFilters(stack.getTagCompound());
	}

	//What hoppers see

	@Override
	public int getSizeInventory()
	{
		return 12;
	}
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		return new int[]{side, side+6};
	}
	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack)
	{
		return slot<6;
	}
	@Override
	public boolean canInsertItem(int slot, ItemStack stack, int side)
	{
		if(slot!=side || stack==null)
			return false;
		ItemStack rest = routeItem(side, stack.copy(), true);
		accepted = stack.stackSize-(rest==null?0: rest.stackSize);
		acceptedTime = worldObj.getTotalWorldTime();
		return accepted>0;
	}
	@Override
	public int getInventoryStackLimit()
	{
		return worldObj!=null && accepted>0 && acceptedTime==worldObj.getTotalWorldTime()?accepted: 64;
	}
	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side)
	{
		return slot==side+6;
	}
	@Override
	public ItemStack getStackInSlot(int slot)
	{
		pulled = null;
		return slot<6?null: pullItem(slot-6, 64, true);
	}
	@Override
	public ItemStack decrStackSize(int slot, int amount)
	{
		pulled = slot<6?null: ItemStack.copyItemStack(pullItem(slot-6, amount, false));
		return ItemStack.copyItemStack(pulled);
	}
	@Override
	public ItemStack getStackInSlotOnClosing(int slot)
	{
		return null;
	}
	@Override
	public void setInventorySlotContents(int slot, ItemStack stack)
	{
		if(worldObj.isRemote)
			return;
		if(slot<6)
		{
			acceptedTime = -1;
			dropItem(routeItem(slot, ItemStack.copyItemStack(stack), false));
		}
		else if(pulled!=null)
		{
			//A hopper had no space for it after all
			IInventory source = getInventory(pulledFrom);
			dropItem(source==null?pulled: Inventories.insert(source, pulled, pulledFrom^1, false));
			pulled = null;
		}
		else
		{
			ItemStack here = pullItem(slot-6, 64, true);
			int taken = here==null?0: here.stackSize-(stack==null?0: stack.stackSize);
			if(taken>0)
				pullItem(slot-6, taken, false);
		}
	}
	@Override
	public String getInventoryName()
	{
		return getBlockType().getUnlocalizedName()+".name";
	}
	@Override
	public boolean hasCustomInventoryName()
	{
		return false;
	}
	@Override
	public boolean isUseableByPlayer(EntityPlayer player)
	{
		return canBeUsedBy(player);
	}
	@Override
	public void openInventory()
	{
	}
	@Override
	public void closeInventory()
	{
	}
}
