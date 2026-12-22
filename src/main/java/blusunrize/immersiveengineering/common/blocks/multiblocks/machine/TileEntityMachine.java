package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.IMachineInterfaceConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import cofh.api.energy.IEnergyReceiver;
import cofh.api.energy.IEnergyStorage;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.ISoundTile;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMultiblockPart;
import blusunrize.immersiveengineering.common.gui.IGuiState;
import blusunrize.immersiveengineering.common.util.Utils;

/**
 * One block of a machine that is made from a {@link MultiblockTemplate}. The master block holds everything that the machine has and does;
 * all methods with a {@link Cell} are only called there. The others hand on what comes to them.
 */
public abstract class TileEntityMachine extends TileEntityMultiblockPart implements IGuiState, IEnergyReceiver, IFluidHandler, ISidedInventory, ItemPort.Holder, ISoundTile, IMachineInterfaceConnection
{
	/** The index of the block that is about to be placed */
	static int nextIndex = -1;

	private static final int[] NO_SLOTS = {};
	private static final Cell[] NO_CELLS = {};
	private static final FluidTankInfo[] NO_TANKS = {};

	/** The side that the front points to, from 2 to 5 */
	public int facing = 2;
	private Cell cell;
	private Orientation orientation;
	private TileEntityMachine master;
	private int redstoneInput = -1;
	boolean beingDisassembled;
	private ItemStack[] memory;
	private int[] comparatorValues = NO_SLOTS;
	/** The distinct ports of this block, and for each side the first slot that belongs to it */
	private List<ItemPort> ports;
	private int[][] slotsOfSide;

	protected TileEntityMachine()
	{
		if(nextIndex>=0)
		{
			pos = nextIndex;
			formed = true;
		}
	}

	public abstract MultiblockTemplate getTemplate();

	//What a machine may do; only for the master

	protected void tickServer()
	{
	}
	@SideOnly(Side.CLIENT)
	protected void tickClient()
	{
	}
	/** @param side null if it is unknown */
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return null;
	}
	/** @param side null if it is unknown */
	protected FluidPort getFluidPort(Cell cell, Face side)
	{
		return null;
	}
	/** Has to return the same port every time */
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		return null;
	}
	protected RedstoneControl getRedstoneControl()
	{
		return null;
	}
	/** What a machine interface at the redstone control can find out */
	protected MachineCheck<?>[] getChecks()
	{
		return null;
	}
	@Override
	public MachineCheck<?>[] getAvailableChecks()
	{
		TileEntityMachine master = master();
		if(master==null||master.getRedstoneControl()==null||!getCell().isAnyOf(master.getRedstoneControl().cells))
			return null;
		return master.getChecks();
	}
	/** Where comparators can read something */
	protected Cell[] getComparatorCells()
	{
		return NO_CELLS;
	}
	protected int getComparatorValue(Cell cell)
	{
		return 0;
	}
	/** @return whether the click is used up */
	protected boolean onClick(EntityPlayer player, Cell cell, Face side, float hitX, float hitY, float hitZ)
	{
		return false;
	}
	/** The GUI that opens at every block, or -1 */
	protected int getGuiId()
	{
		return -1;
	}
	/** What the GUI has on the side of the server */
	public Container createContainer(InventoryPlayer player)
	{
		return null;
	}
	/** @param clicked the block that opened the GUI */
	protected Container createContainer(InventoryPlayer player, Cell clicked)
	{
		return createContainer(player);
	}
	/** To be called at the block that opened the GUI */
	public final Container openContainer(InventoryPlayer player)
	{
		TileEntityMachine master = master();
		return master==null?null: master.createContainer(player, getCell());
	}
	/** @return the names of the parts of the model that show at a block, with a comma in between, or null for all */
	@SideOnly(Side.CLIENT)
	protected String getVisibleParts(Cell cell, int renderPass)
	{
		return null;
	}
	protected void onEntityInside(Cell cell, Entity entity)
	{
	}
	protected void addDrops(List<ItemStack> drops)
	{
	}
	protected abstract void save(NBTTagCompound nbt);
	protected abstract void load(NBTTagCompound nbt);
	/** What the client has to know without an open GUI */
	protected void writeSync(NBTTagCompound nbt)
	{
	}
	protected void readSync(NBTTagCompound nbt)
	{
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
	}

	//Places

	public Cell getCell()
	{
		if(cell==null)
			cell = getTemplate().cellAt(Math.max(0, pos));
		return cell;
	}
	public Orientation getOrientation()
	{
		if(orientation==null)
			orientation = Orientation.of(facing, mirrored);
		return orientation;
	}
	public boolean isMaster()
	{
		return pos>=0&&getCell().equals(getTemplate().master);
	}
	/** @return null if it is not there or not loaded */
	@Override
	public TileEntityMachine master()
	{
		if(pos<0||worldObj==null)
			return null;
		if(isMaster())
			return this;
		if(master==null||master.isInvalid())
		{
			Cell way = getOrientation().toWorld(getTemplate().master.minus(getCell()));
			TileEntity tile = null;
			if(worldObj.blockExists(xCoord+way.x, yCoord+way.y, zCoord+way.z))
				tile = worldObj.getTileEntity(xCoord+way.x, yCoord+way.y, zCoord+way.z);
			master = tile!=null&&tile.getClass()==getClass()&&((TileEntityMachine)tile).isMaster()?(TileEntityMachine)tile: null;
		}
		return master;
	}
	/** The place of a block of this machine, or next to it, in the world */
	public Cell toWorld(Cell cell)
	{
		return new Cell(xCoord, yCoord, zCoord).plus(getOrientation().toWorld(cell.minus(getCell())));
	}
	/** A point, counted from the low corner of the first block of the machine */
	public Vec3 toWorld(double x, double y, double z)
	{
		Cell origin = toWorld(new Cell(0, 0, 0));
		return getOrientation().toWorld(x, y, z).addVector(origin.x, origin.y, origin.z);
	}
	public AxisAlignedBB toWorld(AxisAlignedBB box)
	{
		Cell origin = toWorld(new Cell(0, 0, 0));
		return getOrientation().toWorld(box).offset(origin.x, origin.y, origin.z);
	}
	protected TileEntity getTile(Cell cell)
	{
		Cell place = toWorld(cell);
		return worldObj.blockExists(place.x, place.y, place.z)?worldObj.getTileEntity(place.x, place.y, place.z): null;
	}
	/** The block next to this one that belongs to the machine */
	Shape getShape(boolean selection)
	{
		return getTemplate().getShape(getCell(), getOrientation(), selection);
	}

	//The life of the machine

	@Override
	public boolean canUpdate()
	{
		//The client does not know it yet when the block appears
		return pos<0||isMaster();
	}
	@Override
	public final void updateEntity()
	{
		if(!isMaster()||isInvalid())
			return;
		if(worldObj.isRemote)
			tickClient();
		else
		{
			tickServer();
			updateComparators();
		}
	}
	private void updateComparators()
	{
		Cell[] cells = getComparatorCells();
		if(comparatorValues.length!=cells.length)
			comparatorValues = new int[cells.length];
		for(int i=0; i<cells.length; i++)
		{
			int value = getComparatorValue(cells[i]);
			if(value!=comparatorValues[i])
			{
				comparatorValues[i] = value;
				Cell place = toWorld(cells[i]);
				worldObj.func_147453_f(place.x, place.y, place.z, getTemplate().getBlock());
			}
		}
	}
	int getComparatorValue()
	{
		TileEntityMachine master = master();
		if(master==null)
			return 0;
		Cell[] cells = master.getComparatorCells();
		for(int i=0; i<cells.length; i++)
			if(cells[i].equals(getCell()))
				return i<master.comparatorValues.length?master.comparatorValues[i]: 0;
		return 0;
	}

	/** Tells the clients nearby about the state of the machine */
	/** Is true once in the given time, but not for all machines at once */
	protected boolean isTurn(int interval)
	{
		return (worldObj.getTotalWorldTime()+((xCoord*31+yCoord)*31+zCoord&0xffff))%interval==0;
	}
	protected void sync()
	{
		if(worldObj!=null&&!worldObj.isRemote)
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}
	/** Only for one that does not repeat; to be called on the client */
	protected void playSound(String sound, Cell cell, float volume, float pitch)
	{
		Cell place = toWorld(cell);
		worldObj.playSound(place.x+.5, place.y+.5, place.z+.5, ImmersiveEngineering.MODID.toLowerCase(Locale.ENGLISH)+":"+sound, volume, pitch, false);
	}
	/** Whether the blocks look active */
	public boolean looksActive()
	{
		return (getBlockMetadata()&8)!=0;
	}
	/** Changes how all blocks look */
	protected void setActiveLook(boolean active)
	{
		if(looksActive()==active)
			return;
		for(int i=0; i<getTemplate().getBlockCount(); i++)
		{
			Cell place = toWorld(getTemplate().cellAt(i));
			if(worldObj.getBlock(place.x, place.y, place.z)==getTemplate().getBlock())
				worldObj.setBlockMetadataWithNotify(place.x, place.y, place.z, BlockMachine.getMeta(getOrientation(), active), 3);
		}
	}
	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z)
	{
		return oldBlock!=newBlock;
	}

	void setMemory(ItemStack[] memory)
	{
		this.memory = memory;
	}
	@Override
	public ItemStack getOriginalBlock()
	{
		ExpectedBlock expected = pos<0?null: getTemplate().getExpected(pos);
		if(expected==null)
			return null;
		TileEntityMachine master = master();
		if(master!=null&&master.memory!=null&&pos<master.memory.length&&master.memory[pos]!=null)
			return master.memory[pos].copy();
		return expected.getStack();
	}
	void addAllDrops(List<ItemStack> drops)
	{
		ItemStack original = getOriginalBlock();
		if(original!=null&&!getTemplate().getExpected(pos).isUpperPart())
			drops.add(original);
		TileEntityMachine master = master();
		if(master!=null)
			master.addDrops(drops);
	}
	/** To be called when the block is gone */
	void disassemble()
	{
		if(beingDisassembled||pos<0||worldObj.isRemote)
			return;
		beingDisassembled = true;
		TileEntityMachine master = master();
		if(master!=null)
			master.onDisassembly();
		getTemplate().disassemble(worldObj, toWorld(new Cell(0, 0, 0)), getOrientation(), master==null?null: master.memory, getCell());
	}
	protected void onDisassembly()
	{
	}
	@Override
	public void invalidate()
	{
		super.invalidate();
		if(worldObj!=null&&worldObj.isRemote&&isMaster())
			ImmersiveEngineering.proxy.stopMachineSounds(this);
	}
	@Override
	public void onChunkUnload()
	{
		super.onChunkUnload();
		if(worldObj!=null&&worldObj.isRemote&&isMaster())
			ImmersiveEngineering.proxy.stopMachineSounds(this);
	}

	//Redstone

	/** The strongest signal at a block of the machine */
	public int getRedstoneInput(Cell cell)
	{
		TileEntity tile = getTile(cell);
		if(!(tile instanceof TileEntityMachine))
			return 0;
		TileEntityMachine part = (TileEntityMachine)tile;
		if(part.redstoneInput<0)
			part.redstoneInput = worldObj.getStrongestIndirectPower(tile.xCoord, tile.yCoord, tile.zCoord);
		return part.redstoneInput;
	}
	void onNeighborChange()
	{
		redstoneInput = -1;
	}

	//Players

	boolean onActivated(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		TileEntityMachine master = master();
		if(master==null)
			return false;
		if(Utils.isScrewdriver(player.getCurrentEquippedItem())&&master.getRedstoneControl()!=null&&master.getRedstoneControl().invert(getCell(), player))
			return true;
		if(master.onClick(player, getCell(), getOrientation().faceAt(side), hitX, hitY, hitZ))
			return true;
		if(master.getGuiId()<0||player.isSneaking())
			return false;
		if(!worldObj.isRemote)
			player.openGui(ImmersiveEngineering.instance, master.getGuiId(), worldObj, master.xCoord, master.yCoord, master.zCoord);
		return true;
	}
	@Override
	public boolean canBeUsedBy(EntityPlayer player)
	{
		if(isInvalid()||worldObj==null||worldObj.getTileEntity(xCoord, yCoord, zCoord)!=this)
			return false;
		AxisAlignedBB box = getBox();
		double x = Math.max(0, Math.max(box.minX-player.posX, player.posX-box.maxX));
		double y = Math.max(0, Math.max(box.minY-player.posY, player.posY-box.maxY));
		double z = Math.max(0, Math.max(box.minZ-player.posZ, player.posZ-box.maxZ));
		return x*x+y*y+z*z<64;
	}
	@Override
	public void receiveMessageFromClient(EntityPlayer player, NBTTagCompound message)
	{
		if(player!=null&&canBeUsedBy(player))
			receiveMessageFromClient(message);
	}
	/** The whole machine */
	public AxisAlignedBB getBox()
	{
		Cell size = getTemplate().size;
		return toWorld(AxisAlignedBB.getBoundingBox(0, 0, 0, size.x, size.y, size.z));
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox()
	{
		return isMaster()?getBox(): super.getRenderBoundingBox();
	}

	/** Hands something to an inventory outside the machine, or drops it there */
	protected void output(ItemStack stack, Cell target, Face sideOfTarget)
	{
		stack = insertInto(stack, target, sideOfTarget);
		if(stack!=null)
			drop(stack, target, sideOfTarget.opposite());
	}
	/** @return what does not fit, or null */
	/** Fills a container of the inventory, then what is next to the machine */
	protected boolean output(FluidTank tank, Cell target, Face sideOfTarget, SlotInventory inventory, int slotIn, int slotOut)
	{
		if(tank.getFluidAmount()<=0)
			return false;
		boolean changed = MachineFluids.fillContainer(tank, inventory, slotIn, slotOut);
		TileEntity tile = tank.getFluidAmount()<=0?null: getTile(target);
		if(!(tile instanceof IFluidHandler))
			return changed;
		FluidStack out = tank.getFluid().copy();
		out.amount = Math.min(out.amount, 1000);
		int accepted = ((IFluidHandler)tile).fill(ForgeDirection.getOrientation(getOrientation().toWorld(sideOfTarget)), out, true);
		if(accepted>0)
			tank.drain(accepted, true);
		return changed||accepted>0;
	}
	protected ItemStack insertInto(ItemStack stack, Cell target, Face sideOfTarget)
	{
		TileEntity tile = getTile(target);
		if(tile instanceof IInventory)
			return Utils.insertStackIntoInventory((IInventory)tile, stack.copy(), getOrientation().toWorld(sideOfTarget));
		return stack;
	}
	protected void drop(ItemStack stack, Cell place, Face direction)
	{
		Cell here = toWorld(place);
		EntityItem item = new EntityItem(worldObj, here.x+.5, here.y+.5, here.z+.5, stack.copy());
		Cell way = getOrientation().toWorld(direction.step);
		item.motionX = .075*way.x;
		item.motionY = .025;
		item.motionZ = .075*way.z;
		worldObj.spawnEntityInWorld(item);
	}

	//Saving

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		boolean changed = pos!=nbt.getInteger("pos")||facing!=nbt.getInteger("facing")||mirrored!=nbt.getBoolean("mirrored");
		super.readCustomNBT(nbt, descPacket);
		facing = Math.max(2, Math.min(5, nbt.getInteger("facing")));
		cell = null;
		orientation = null;
		if(pos>=getTemplate().getBlockCount())
			pos = -1;
		if(isMaster())
			if(descPacket)
				readSync(nbt.getCompoundTag("state"));
			else
			{
				load(nbt.getCompoundTag("state"));
				if(nbt.hasKey("memory"))
				{
					memory = new ItemStack[getTemplate().getBlockCount()];
					NBTTagList list = nbt.getTagList("memory", 10);
					for(int i=0; i<list.tagCount(); i++)
					{
						NBTTagCompound entry = list.getCompoundTagAt(i);
						if(entry.getInteger("pos")<memory.length)
							memory[entry.getInteger("pos")] = ItemStack.loadItemStackFromNBT(entry);
					}
				}
			}
		if(descPacket&&changed&&worldObj!=null)
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setInteger("facing", facing);
		if(!isMaster())
			return;
		NBTTagCompound state = new NBTTagCompound();
		if(descPacket)
			writeSync(state);
		else
			save(state);
		nbt.setTag("state", state);
		if(!descPacket&&memory!=null)
		{
			NBTTagList list = new NBTTagList();
			for(int i=0; i<memory.length; i++)
				if(memory[i]!=null&&memory[i].getItem()!=null)
				{
					NBTTagCompound entry = memory[i].writeToNBT(new NBTTagCompound());
					entry.setInteger("pos", i);
					list.appendTag(entry);
				}
			nbt.setTag("memory", list);
		}
	}
	/** To be called right after the block was placed */
	void setPlace(int meta)
	{
		facing = (meta&3)+2;
		mirrored = (meta&4)!=0;
		orientation = null;
		if(pos>=0)
		{
			Cell way = getOrientation().toWorld(getCell().minus(getTemplate().master));
			offset = new int[]{way.x, way.y, way.z};
		}
	}

	//Energy

	private IEnergyStorage energyPort(ForgeDirection side)
	{
		TileEntityMachine master = master();
		return master==null?null: master.getEnergyPort(getCell(), getOrientation().faceAt(side.ordinal()));
	}
	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return energyPort(from)!=null;
	}
	@Override
	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate)
	{
		IEnergyStorage port = energyPort(from);
		return port==null?0: port.receiveEnergy(maxReceive, simulate);
	}
	@Override
	public int getEnergyStored(ForgeDirection from)
	{
		IEnergyStorage port = energyPort(from);
		return port==null?0: port.getEnergyStored();
	}
	@Override
	public int getMaxEnergyStored(ForgeDirection from)
	{
		IEnergyStorage port = energyPort(from);
		return port==null?0: port.getMaxEnergyStored();
	}

	//Fluids

	private FluidPort fluidPort(ForgeDirection side)
	{
		TileEntityMachine master = master();
		return master==null?null: master.getFluidPort(getCell(), getOrientation().faceAt(side.ordinal()));
	}
	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
	{
		FluidPort port = fluidPort(from);
		return port==null?0: port.fill(resource, doFill);
	}
	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
	{
		FluidPort port = fluidPort(from);
		return port==null?null: port.drain(resource, doDrain);
	}
	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
	{
		FluidPort port = fluidPort(from);
		return port==null?null: port.drain(maxDrain, doDrain);
	}
	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid)
	{
		FluidPort port = fluidPort(from);
		return port!=null&&port.canFill(fluid);
	}
	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid)
	{
		FluidPort port = fluidPort(from);
		return port!=null&&port.canDrain();
	}
	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from)
	{
		FluidPort port = fluidPort(from);
		return port==null?NO_TANKS: port.getInfo();
	}

	//Items: the slots of all ports of the block, one after the other

	@Override
	public ItemPort getItemPort(int side)
	{
		TileEntityMachine master = master();
		return master==null?null: master.getItemPort(getCell(), getOrientation().faceAt(side));
	}
	private List<ItemPort> getPorts()
	{
		if(ports==null&&master()!=null)
		{
			List<ItemPort> found = new ArrayList<ItemPort>();
			slotsOfSide = new int[6][];
			for(int side=0; side<6; side++)
			{
				ItemPort port = getItemPort(side);
				slotsOfSide[side] = NO_SLOTS;
				if(port==null)
					continue;
				if(!found.contains(port))
					found.add(port);
				int first = 0;
				for(int i=0; i<found.indexOf(port); i++)
					first += found.get(i).size();
				slotsOfSide[side] = new int[port.size()];
				for(int i=0; i<port.size(); i++)
					slotsOfSide[side][i] = first+i;
			}
			ports = found;
		}
		return ports==null||master()==null?new ArrayList<ItemPort>(): ports;
	}
	private interface PortAction<T>
	{
		T run(ItemPort port, int slot);
	}
	private <T> T atSlot(int slot, T otherwise, PortAction<T> action)
	{
		if(slot>=0)
			for(ItemPort port : getPorts())
			{
				if(slot<port.size())
					return action.run(port, slot);
				slot -= port.size();
			}
		return otherwise;
	}

	@Override
	public int getSizeInventory()
	{
		int size = 0;
		for(ItemPort port : getPorts())
			size += port.size();
		return size;
	}
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		getPorts();
		return slotsOfSide==null||side<0||side>5?NO_SLOTS: Arrays.copyOf(slotsOfSide[side], slotsOfSide[side].length);
	}
	@Override
	public ItemStack getStackInSlot(int slot)
	{
		return atSlot(slot, null, (port, i) -> port.get(i));
	}
	@Override
	public ItemStack decrStackSize(int slot, int amount)
	{
		return atSlot(slot, null, (port, i) -> port.extract(i, amount, false));
	}
	@Override
	public ItemStack getStackInSlotOnClosing(int slot)
	{
		return null;
	}
	@Override
	public void setInventorySlotContents(int slot, ItemStack stack)
	{
		atSlot(slot, null, (port, i) -> {
			port.set(i, stack);
			return null;
		});
	}
	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack)
	{
		return stack!=null&&atSlot(slot, false, (port, i) -> {
			ItemStack rest = port.insert(i, stack, true);
			return rest==null||rest.stackSize<stack.stackSize;
		});
	}
	@Override
	public boolean canInsertItem(int slot, ItemStack stack, int side)
	{
		return isItemValidForSlot(slot, stack);
	}
	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side)
	{
		return atSlot(slot, false, (port, i) -> port.extract(i, 1, true)!=null);
	}
	@Override
	public int getInventoryStackLimit()
	{
		return 64;
	}
	@Override
	public String getInventoryName()
	{
		return getTemplate().getUniqueName();
	}
	@Override
	public boolean hasCustomInventoryName()
	{
		return false;
	}
	@Override
	public boolean isUseableByPlayer(EntityPlayer player)
	{
		TileEntityMachine master = master();
		return master!=null&&master.canBeUsedBy(player);
	}
	@Override
	public void openInventory()
	{
	}
	@Override
	public void closeInventory()
	{
	}

	@Override
	public float[] getBlockBounds()
	{
		return new float[]{0, 0, 0, 1, 1, 1};
	}
}
