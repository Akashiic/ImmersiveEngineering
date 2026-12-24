package blusunrize.immersiveengineering.common.blocks.wooden;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.api.fluid.IFluidPipe;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.gui.ContainerFluidSorter;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Utils;

/** Hands fluid on to the sides that have it in their filters */
public class TileEntityFluidSorter extends TileEntityDevice implements IFluidHandler, IFluidPipe
{
	public static final int FILTERS = 8;
	/** The sorters that a fluid already went through, so that it doesn't go in circles */
	private static Set<ChunkCoordinates> routed = null;

	public final FluidStack[] filters = new FluidStack[6*FILTERS];
	public final boolean[] considersNBT = new boolean[6];

	public TileEntityFluidSorter()
	{
		Arrays.fill(considersNBT, true);
	}
	@Override
	public boolean canUpdate()
	{
		return false;
	}
	private int routeFluid(int from, FluidStack fluid, boolean doFill)
	{
		ChunkCoordinates here = new ChunkCoordinates(xCoord, yCoord, zCoord);
		if(fluid==null || fluid.amount<=0 || worldObj.isRemote || routed!=null && routed.contains(here))
			return 0;
		boolean first = routed==null;
		if(first)
			routed = new HashSet<ChunkCoordinates>();
		routed.add(here);
		try
		{
			FluidStack compared = Utils.copyFluidStackWithAmount(fluid, 1, true);
			List<Integer> filtered = new ArrayList<Integer>(), unfiltered = new ArrayList<Integer>();
			for(int side=0; side<6; side++)
				if(side!=from)
				{
					boolean isUnfiltered = true, matches = false;
					for(int i=side*FILTERS; i<(side+1)*FILTERS; i++)
						if(filters[i]!=null)
						{
							isUnfiltered = false;
							matches |= filters[i].getFluid()==compared.getFluid() && (!considersNBT[side] || FluidStack.areFluidStackTagsEqual(filters[i], compared));
						}
					if(matches)
						filtered.add(side);
					else if(isUnfiltered)
						unfiltered.add(side);
				}
			List<Integer> targets = filtered.isEmpty()?unfiltered: filtered;
			FluidStack rest = fluid.copy();
			while(!targets.isEmpty() && rest.amount>0)
			{
				int side = targets.remove(worldObj.rand.nextInt(targets.size()));
				TileEntity tile = getNeighbour(side);
				ForgeDirection entered = ForgeDirection.getOrientation(side^1);
				if(tile instanceof IFluidHandler && ((IFluidHandler)tile).canFill(entered, rest.getFluid()))
					rest.amount -= ((IFluidHandler)tile).fill(entered, rest.copy(), doFill);
			}
			return fluid.amount-rest.amount;
		}
		finally
		{
			if(first)
				routed = null;
		}
	}

	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return openGui(player);
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerFluidSorter(player, this);
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		int side = message.getInteger("side"), slot = message.getInteger("slot");
		if(message.hasKey("useNBT") && side>=0 && side<6)
			considersNBT[side] = message.getBoolean("useNBT");
		if(message.hasKey("slot") && slot>=0 && slot<filters.length)
			filters[slot] = Utils.copyFluidStackWithAmount(FluidStack.loadFluidStackFromNBT(message.getCompoundTag("filter")), 1, false);
		markDirty();
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		byte[] saved = new byte[6];
		for(int side=0; side<6; side++)
			saved[side] = (byte)(considersNBT[side]?1: 0);
		nbt.setByteArray("sortWithNBT", saved);
		NBTTagCompound fluids = new NBTTagCompound();
		for(int i=0; i<filters.length; i++)
			if(filters[i]!=null)
				fluids.setTag(""+i, filters[i].writeToNBT(new NBTTagCompound()));
		nbt.setTag("filters", fluids);
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		byte[] saved = nbt.getByteArray("sortWithNBT");
		for(int side=0; side<6; side++)
			considersNBT[side] = side>=saved.length || saved[side]!=0;
		NBTTagCompound fluids = nbt.getCompoundTag("filters");
		for(int i=0; i<filters.length; i++)
			filters[i] = fluids.hasKey(""+i)?FluidStack.loadFluidStackFromNBT(fluids.getCompoundTag(""+i)): null;
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		if(!descPacket)
			readGui(nbt);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		if(!descPacket)
			writeGui(nbt);
	}
	/** The settings stay in the item */
	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		ItemStack stack = new ItemStack(getBlockType());
		boolean isUsed = false;
		for(FluidStack filter : filters)
			isUsed |= filter!=null;
		for(boolean considers : considersNBT)
			isUsed |= !considers;
		if(isUsed)
			writeGui(ItemNBTHelper.getTag(stack));
		return stack;
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		if(stack.hasTagCompound())
			readGui(stack.getTagCompound());
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
	{
		return from==ForgeDirection.UNKNOWN?0: routeFluid(from.ordinal(), resource, doFill);
	}
	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
	{
		return null;
	}
	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
	{
		return null;
	}
	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid)
	{
		return true;
	}
	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid)
	{
		return false;
	}
	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from)
	{
		return new FluidTankInfo[]{new FluidTankInfo(null, 1000)};
	}
}
