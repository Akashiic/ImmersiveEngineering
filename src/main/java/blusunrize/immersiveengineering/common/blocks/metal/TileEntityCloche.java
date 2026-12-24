package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.crafting.ClocheFertilizer;
import blusunrize.immersiveengineering.api.crafting.ClocheRecipe;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityInventoryDevice;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.gui.ContainerCloche;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.inventory.Inventories;
import blusunrize.immersiveengineering.common.util.network.MessageTileUpdate;

/** Grows plants below a lamp, with a fluid, energy and fertilizer */
public class TileEntityCloche extends TileEntityInventoryDevice implements IFluidHandler, IEnergyReceiver
{
	public static final int SOIL = 0;
	public static final int SEED = 1;
	public static final int FERTILIZER = 2;
	public static final int OUTPUT = 3;
	public static final int SLOTS = 7;
	private static final int[] NONE = {};
	private static final int[] INPUTS = {FERTILIZER};
	private static final int[] OUTPUTS = {3, 4, 5, 6};

	public final FluidTank tank = new FluidTank(4000);
	public final EnergyStorage energyStorage = new EnergyStorage(16000, Math.max(256, Config.getInt("cloche_consumption")));
	/** In ticks */
	public int fertilizerAmount = 0;
	public float fertilizerMod = 1;
	private float growth = 0;
	/** What the client knows about the growth */
	private float shownGrowth = 0;
	/** Whether it is growing something, for the client */
	private boolean working = false;
	/** Whether the client has got anything from the server yet */
	private boolean known = false;
	private float guiProgress = 0;
	private ClocheRecipe recipe;

	public TileEntityCloche()
	{
		super(SLOTS);
		inventory.filter(FERTILIZER, FERTILIZER, ClocheFertilizer::isValid);
	}

	public ClocheRecipe getRecipe()
	{
		return recipe = ClocheRecipe.findRecipe(inventory.stacks[SEED], inventory.stacks[SOIL], tank.getFluid(), recipe);
	}
	private int getTime(ClocheRecipe recipe)
	{
		return recipe.getTime(inventory.stacks[SEED], inventory.stacks[SOIL]);
	}
	/** @return from 0 to 1 */
	public float getShownGrowth(ClocheRecipe recipe)
	{
		return Math.max(0, Math.min(1, shownGrowth/getTime(recipe)));
	}
	private float getGrowthPerTick()
	{
		return (float)Config.getDouble("cloche_growth_mod")*fertilizerMod;
	}
	@Override
	public void updateEntity()
	{
		if(dummy!=0 || isPowered())
			return;
		if(worldObj.isRemote)
		{
			updateClient();
			return;
		}
		if(inventory.stacks[SEED]!=null)
			grow();
		else
			growth = 0;
		if(worldObj.getTotalWorldTime()%8==0)
			output();
	}
	private void updateClient()
	{
		ClocheRecipe recipe = working?getRecipe(): null;
		if(recipe==null || fertilizerAmount<=0)
			return;
		if(shownGrowth<getTime(recipe)+getGrowthPerTick())
			shownGrowth += getGrowthPerTick();
		else
			shownGrowth = 0;
		if(worldObj.rand.nextInt(8)==0)
			ImmersiveEngineering.proxy.spawnRedstoneFX(worldObj, xCoord+.5, yCoord+2.6875, zCoord+.5, .25, .25, .25, 1, .55f, .1f, .1f);
	}
	private void grow()
	{
		ClocheRecipe recipe = getRecipe();
		int consumption = Config.getInt("cloche_consumption");
		if(recipe!=null && fertilizerAmount>0 && energyStorage.extractEnergy(consumption, true)==consumption)
		{
			boolean consume = true;
			if(growth<getTime(recipe))
			{
				growth += getGrowthPerTick();
				if(isTurnOf(32))
					sendGrowth();
			}
			else if(harvest(recipe))
				growth = 0;
			else
				consume = false;
			if(consume)
			{
				energyStorage.extractEnergy(consumption, false);
				fertilizerAmount--;
				setWorking(true);
				super.markDirty();
			}
		}
		else
		{
			growth = 0;
			setWorking(false);
		}
		int fluid = Config.getInt("cloche_fluid");
		if(fertilizerAmount>0 || tank.getFluidAmount()<fluid)
			return;
		tank.drain(fluid, true);
		fertilizerMod = 1;
		float modifier = ClocheFertilizer.getGrowthModifier(inventory.stacks[FERTILIZER]);
		if(modifier>0)
		{
			fertilizerMod = modifier;
			if(--inventory.stacks[FERTILIZER].stackSize<=0)
				inventory.stacks[FERTILIZER] = null;
		}
		fertilizerAmount = Config.getInt("cloche_fertilizer");
		markDirty();
	}
	private void setWorking(boolean working)
	{
		if(this.working==working)
			return;
		this.working = working;
		sendGrowth();
	}
	private void sendGrowth()
	{
		NBTTagCompound message = new NBTTagCompound();
		message.setFloat("growth", growth);
		message.setBoolean("working", working);
		MessageTileUpdate.send(this, message);
	}
	@Override
	public void receiveMessageFromServer(NBTTagCompound message)
	{
		shownGrowth = message.getFloat("growth");
		working = message.getBoolean("working");
	}
	/** @return whether everything fitted into the slots */
	private boolean harvest(ClocheRecipe recipe)
	{
		ItemStack[] slots = new ItemStack[OUTPUTS.length];
		for(int i=0; i<slots.length; i++)
			slots[i] = ItemStack.copyItemStack(inventory.stacks[OUTPUT+i]);
		for(ItemStack output : recipe.getOutputs(inventory.stacks[SEED], inventory.stacks[SOIL]))
		{
			boolean fits = false;
			for(int i=0; i<slots.length && !fits; i++)
				if(slots[i]==null)
				{
					slots[i] = output.copy();
					fits = true;
				}
				else if(ItemPort.areSame(slots[i], output) && slots[i].stackSize+output.stackSize<=output.getMaxStackSize())
				{
					slots[i].stackSize += output.stackSize;
					fits = true;
				}
			if(!fits)
				return false;
		}
		System.arraycopy(slots, 0, inventory.stacks, OUTPUT, slots.length);
		markDirty();
		return true;
	}
	private void output()
	{
		ForgeDirection back = getDirection().getOpposite();
		IInventory target = Inventories.at(worldObj, xCoord+back.offsetX, yCoord+1, zCoord+back.offsetZ);
		if(target==null)
			return;
		for(int slot : OUTPUTS)
		{
			ItemStack stack = inventory.stacks[slot];
			if(stack==null)
				continue;
			int amount = Math.min(stack.stackSize, 16);
			ItemStack rest = Inventories.insert(target, Utils.copyStackWithAmount(stack, amount), getFacing(), false);
			int moved = amount-(rest==null?0: rest.stackSize);
			if(moved<=0)
				continue;
			stack.stackSize -= moved;
			if(stack.stackSize<=0)
				inventory.stacks[slot] = null;
			super.markDirty();
		}
	}
	/**
	 * Only the soil is part of the block, so nothing else needs the chunk to be drawn again. The first packet always does:
	 * renderers that work on a copy of the chunk can not draw a tile that was not there yet.
	 */
	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet)
	{
		String look = getLook("");
		int tint = getTint("farmland");
		readCustomNBT(packet.func_148857_g(), true);
		boolean first = !known;
		known = true;
		if(first || !look.equals(getLook("")) || tint!=getTint("farmland"))
			worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord+1, zCoord);
	}
	/** Soil and seed can be seen */
	@Override
	protected void onInventoryChanged()
	{
		sendUpdate();
	}

	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return openGui(player);
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerCloche(player, this);
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		energyStorage.writeToNBT(nbt);
		nbt.setInteger("fertilizer", fertilizerAmount);
		nbt.setFloat("modifier", fertilizerMod);
		ClocheRecipe recipe = getRecipe();
		nbt.setFloat("progress", recipe==null?0: Math.min(1, growth/getTime(recipe)));
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		MachineFluids.load(tank, nbt.getCompoundTag("tank"));
		energyStorage.readFromNBT(nbt);
		fertilizerAmount = nbt.getInteger("fertilizer");
		fertilizerMod = nbt.getFloat("modifier");
		guiProgress = nbt.getFloat("progress");
	}
	/** Only for the GUI */
	public float getGuiProgress()
	{
		return guiProgress;
	}

	@Override
	public String getLook(String canonId)
	{
		TileEntityCloche first = getPart(0);
		ItemStack soil = first==null?null: first.inventory.stacks[SOIL];
		String texture = soil==null?null: ClocheRecipe.getSoilTexture(soil);
		FluidStack fluid = soil==null||texture!=null?null: Utils.getFluidFromItemStack(soil);
		return canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]+"]{glass,base,farmland"+(texture!=null?"=top:"+texture: fluid!=null?"=fluid:"+fluid.getFluid().getName(): "")
				+"}@0,"+dummy+",0";
	}
	@Override
	public int getTint(String part)
	{
		if(!"farmland".equals(part))
			return 0xffffff;
		TileEntityCloche first = getPart(0);
		ItemStack soil = first==null?null: first.inventory.stacks[SOIL];
		FluidStack fluid = soil==null||ClocheRecipe.getSoilTexture(soil)!=null?null: Utils.getFluidFromItemStack(soil);
		return fluid==null?0xffffff: fluid.getFluid().getColor(fluid);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox()
	{
		return AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord+1, yCoord+2, zCoord+1);
	}

	//Items: fertilizer from the front, back, and below, and the harvest behind the glass

	private boolean isLine(int side)
	{
		return side>=0 && side>>1!=(getFacing()>>1^3);
	}
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		return dummy==0 && isLine(side)?INPUTS: dummy==1 && side==(getFacing()^1)?OUTPUTS: NONE;
	}
	@Override
	public boolean canInsertItem(int slot, ItemStack stack, int side)
	{
		return slot==FERTILIZER && isItemValidForSlot(slot, stack);
	}
	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side)
	{
		return slot>=OUTPUT;
	}
	private TileEntityCloche getFirst()
	{
		TileEntityCloche first = getPart(0);
		return first==null?this: first;
	}
	@Override
	public ItemStack getStackInSlot(int slot)
	{
		return getFirst().inventory.getStackInSlot(slot);
	}
	@Override
	public ItemStack decrStackSize(int slot, int amount)
	{
		return getFirst().inventory.decrStackSize(slot, amount);
	}
	@Override
	public void setInventorySlotContents(int slot, ItemStack stack)
	{
		getFirst().inventory.setInventorySlotContents(slot, stack);
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
	{
		if(!canFill(from, resource==null?null: resource.getFluid()))
			return 0;
		TileEntityCloche first = getFirst();
		int filled = first.tank.fill(resource, doFill);
		if(filled>0 && doFill)
			first.markDirty();
		return filled;
	}
	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
	{
		return resource==null || !canDrain(from, resource.getFluid()) || !resource.isFluidEqual(tank.getFluid())?null: drain(from, resource.amount, doDrain);
	}
	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
	{
		if(!canDrain(from, null))
			return null;
		FluidStack drained = tank.drain(maxDrain, doDrain);
		if(drained!=null && doDrain)
			markDirty();
		return drained;
	}
	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid)
	{
		return fluid!=null && dummy==0 && isLine(from.ordinal()) && ClocheRecipe.isValidFluid(fluid);
	}
	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid)
	{
		return dummy==0 && isLine(from.ordinal());
	}
	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from)
	{
		return dummy==0 && isLine(from.ordinal())?new FluidTankInfo[]{tank.getInfo()}: new FluidTankInfo[0];
	}

	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return dummy==0 && !isLine(from.ordinal()) || dummy==2 && from==ForgeDirection.UP;
	}
	@Override
	public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		return worldObj.isRemote || !canConnectEnergy(from)?0: getFirst().energyStorage.receiveEnergy(amount, simulate);
	}
	@Override
	public int getEnergyStored(ForgeDirection from)
	{
		return getFirst().energyStorage.getEnergyStored();
	}
	@Override
	public int getMaxEnergyStored(ForgeDirection from)
	{
		return energyStorage.getMaxEnergyStored();
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		MachineFluids.load(tank, nbt.getCompoundTag("tank"));
		fertilizerAmount = nbt.getInteger("fertilizerAmount");
		fertilizerMod = nbt.getFloat("fertilizerMod");
		growth = nbt.getFloat("growth");
		if(descPacket)
		{
			shownGrowth = growth;
			working = nbt.getBoolean("working");
		}
		else
			energyStorage.readFromNBT(nbt);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		if(dummy!=0)
			return;
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setInteger("fertilizerAmount", fertilizerAmount);
		nbt.setFloat("fertilizerMod", fertilizerMod);
		nbt.setFloat("growth", growth);
		if(descPacket)
			nbt.setBoolean("working", working);
		else
			energyStorage.writeToNBT(nbt);
	}
}
